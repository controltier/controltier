/*
 * Copyright 2003-2006 ControlTier Software, Inc. (http://www.controltier.com)
 * All Rights Reserved.
 *
 * Licensed under the Open Software License, Version 2.1 (the "License"); you may
 * not use this file except in compliance with the License. You may obtain
 * a copy of the License at:
 *
 * http://www.controltier.com/OSL21.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES, either express or implied.
 * See the License for the specific language governing
 * permissions and limitations under the License.
 *
 * More information on this software can be found at: http://open.controltier.com
 *
 */

//
// $Id: EntityNode.java 8007 2008-03-29 01:06:19Z gschueler $
//

package org.opendepo.services.context;

import java.util.HashMap;
import java.util.Collection;
import java.util.Iterator;

import org.apache.log4j.Logger;

import org.dom4j.Node;
import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.DocumentException;

import com.hp.hpl.jena.vocabulary.RDFS;

import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.Cls;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.map.Map;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;

/**
* EntityNode ...
 *
 *
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 @ @since         JDK1.4
 */
public class EntityNode extends DocumentNode {

    private static String ONTOLOGY = DepoConstants.DEPONT_URI;
    static Logger logger = Logger.getLogger(EntityNode.class.getName());

    private Map map = null;
    private Map getMap() {return this.map;}
    private void setMap(Map map) {this.map = map;}

    private String role = null;
    private String getRole() {return this.role;}
    private void setRole(String role) {this.role = role;}

    private String directionConstraint = null;
    private String getDirectionConstraint() {return this.directionConstraint;}
    private void setDirectionConstraint(String direction) {this.directionConstraint = direction;}

    private int proximityConstraint = 1;
    private int getProximityConstraint() {return this.proximityConstraint;}
    private void setProximityConstraint(int depth) {this.proximityConstraint = depth;}

    /*
     * Constructor
     */
    public EntityNode(Map map, Instance instance, Element element, String role, String direction, int proximity)
        throws DepoException {
            super(instance, element);
            setMap(map);
            setRole(role);
            setDirectionConstraint(direction);
            setProximityConstraint(proximity);
        }

    /*
     * writeToElement
     */
    public void writeToElement(Element entitiesElement) throws DepoException {
        writeEntityElements(entitiesElement, getInstance(), 1, getRole());
    }


    /*
     * writeEntityElements
     */
    protected void writeEntityElements(Element entities, Instance entityInstance, int depth, String role)
        throws DepoException {
            Element entity = entities.addElement( "entity" )
               .addAttribute( "class",  entityInstance.getType().getMaprefUri() )
               .addAttribute( "mapref-uri", entityInstance.getMaprefUri() )
               .addAttribute( "name", entityInstance.getName() )
               .addAttribute( "role", role )
               .addAttribute( "revision", getRevisionString() );

            entity.addElement( "doc" ).addText( entityInstance.getDocumentation() );

            writeRefererElements( entity, entityInstance, depth);
            writeResourceElements(entity, entityInstance, depth);
        }

    /*
     * writeResourceElements
     */
    protected void writeResourceElements(Element entity, Instance entityInstance, int depth)
        throws DepoException {
            Map map = getMap();
            Cls settingCls = map.getCls( ONTOLOGY + "Setting" );
            Cls commandCls = map.getCls( ONTOLOGY + "Command" );
            Cls statisticCls = map.getCls( ONTOLOGY + "Statistic" );
            Cls assemblyCls = map.getCls( ONTOLOGY + "Assembly" );

            Collection resources = map.getResources( entityInstance );
            logger.debug("Found " + resources.size()+ " resources");
            Element resourcesElement = entity.addElement( "resources" )
                .addAttribute( "target-proximity", Integer.toString(depth));

            for (Iterator iter = resources.iterator(); iter.hasNext(); ) {
                Instance instance = (Instance) iter.next();
                Cls type = instance.getType();
                logger.debug("Processing resource instance: "+instance.getName()
                                   + " has type: "+type.getName() );
                if ( map.hasSuperclass(type, settingCls ) ) {
                    new SettingNode( instance, resourcesElement );
                } else if ( map.hasSuperclass( type, commandCls ) ) {
                    new CommandNode( instance, resourcesElement );
                } else if ( map.hasSuperclass( type, statisticCls ) ) {
                    new StatisticNode( instance, resourcesElement );
                } else if ( map.hasSuperclass( type, assemblyCls ) ) {
                    new AssemblyNode( instance, resourcesElement );
                    if ( depth < getProximityConstraint()  ) {
                        // recursive call to traverse one level out
                        int newDepth = depth+1;
                        logger.debug("Recurisng out to new depth: " + newDepth);
                        writeEntityElements(getElement(), instance, newDepth , "resource");
                    }
                } else {
                    logger.warn("No order found for type: "+type.getName()
                                +" Using default document node");
                    new ResourceNode( instance, resourcesElement );
                }
            }
            
        }

    /*
     * writeRefererElements
     */
    protected void writeRefererElements(Element entity, Instance entityInstance, int depth)
        throws DepoException {

            Element referersElement = entity.addElement( "referers" );

            /*
             * Query the map for instances which share a dependency with this instance
             */
            Collection referers = map.getReferers( entityInstance );
            for (Iterator iter = referers.iterator(); iter.hasNext(); ) {
                Instance refererInstance = (Instance) iter.next();
                new RefererNode( refererInstance, referersElement );

                /*
                 * Recursive call only if instance is the target
                 */
                String direction = getDirectionConstraint();
                if ( ( direction.equals(DepoConstants.BIDIRECTIONAL) || direction.equals(DepoConstants.EXTERNAL) )
                     && (entityInstance.getMaprefUri()).equals(getInstance().getMaprefUri()) ) {
                    Element entitiesElement = entity.getParent();
                    writeEntityElements(entitiesElement, refererInstance, getProximityConstraint(), "referer");
                }
            }

        }


    /* ----------------------------------------------------------------------------
     * Private inner classes
     * ----------------------------------------------------------------------------
     */

    /*
     * ResourceNode
     */
    private class ResourceNode extends DocumentNode {
        public ResourceNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element resource = element.addElement( "resource" )
                .addAttribute( "class", getInstance().getType().getMaprefUri() )
                .addAttribute( "mapref-uri", getInstance().getMaprefUri() )
                .addAttribute( "revision", getRevisionString() );

            resource.addElement( "name" ).addText( getInstance().getName() );

        }
    }
    
    /*
     * RefererNode
     */
    private class RefererNode extends DocumentNode {
        public RefererNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            element.addElement( "referer" )
            .addAttribute( "name", getInstance().getName() )
            .addAttribute( "class", getInstance().getType().getMaprefUri() )
            .addAttribute( "mapref-uri", getInstance().getMaprefUri() );
        }
    }


    /*
     * AssemblyNode
     */
    private class AssemblyNode extends DocumentNode {
        public AssemblyNode(Instance instance, Element element)  throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element settingElement = element.addElement( "assembly" )
                .addAttribute( "mapref-uri", getInstance().getMaprefUri() )
                .addAttribute( "type", getInstance().getType().getMaprefUri() )
                .addAttribute( "revision", getRevisionString() );
            settingElement.addElement( "name" ).addText( getInstance().getName() );
            Collection properties = getInstance().getProperties();
            for (Iterator iter = properties.iterator(); iter.hasNext(); ) {
                HashMap hashMap = (HashMap)iter.next();
                String pred = (String)hashMap.get("predicate");
                if ( pred.equals( RDFS.comment.toString() ) ) {
                    settingElement.addElement( "doc" ).addText( (String)hashMap.get( "label" ) );
                }
            }
        }
    }

    /*
     * SettingNode
     */
    private class SettingNode extends DocumentNode {
        public SettingNode(Instance instance, Element element)  
	    throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            System.out.println("Writing to element: "+element.getPath());
            Element settingElement = element.addElement( "setting" )
                .addAttribute("mapref-uri", getInstance().getMaprefUri())
                .addAttribute("type", getInstance().getType().getMaprefUri())
                .addAttribute("revision", getRevisionString());
            settingElement.addElement("name").addText(getInstance().getName());
            Collection properties = getInstance().getProperties();
            for (Iterator iter = properties.iterator(); iter.hasNext(); ) {
                HashMap hashMap = (HashMap)iter.next();
                String pred = (String)hashMap.get("predicate");
                if (pred.equals(ONTOLOGY + "settingValue")) {
                    settingElement.addElement("value").addText((String)hashMap.get("label"));
                }
                if (pred.equals(ONTOLOGY + "settingType")) {
                    settingElement.addElement("type").addText((String)hashMap.get("label"));
                }
                if (pred.equals(RDFS.comment.toString())) {
                    settingElement.addElement("doc").addText((String)hashMap.get("label"));
                }
            }
        }
    }


    /*
     * CommandNode
     */
    private class CommandNode extends DocumentNode {
        public CommandNode(Instance instance, Element element)  
	    throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element commandElement = element.addElement("command")
               .addAttribute("type", getInstance().getType().getMaprefUri())
               .addAttribute("mapref-uri", getInstance().getMaprefUri())
               .addAttribute("revision", getRevisionString());

            commandElement.addElement("name").addText(getInstance().getName());
            Collection properties = getInstance().getProperties();
            for (Iterator iter = properties.iterator(); iter.hasNext(); ) {
                HashMap hashMap = (HashMap)iter.next();
                String pred = (String)hashMap.get("predicate");
                if (pred.equals(ONTOLOGY + "controller")) {
                    commandElement.addElement("controller").addText((String)hashMap.get("label"));
                }
                if (pred.equals(ONTOLOGY + "executionString")) {
                    commandElement.addElement("execution-string").addText( (String)hashMap.get("label"));
                }
                if (pred.equals(RDFS.comment.toString())) {
                    commandElement.addElement("doc").addText((String)hashMap.get("label"));
                }
            }
        }
    }


    /*
     * StatisticNode
     */
    private class StatisticNode extends DocumentNode {
        public StatisticNode(Instance instance, Element element)  throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element statisticElement = element.addElement( "statistic" )
            .addAttribute( "type", getInstance().getType().getMaprefUri() )
            .addAttribute( "mapref-uri", getInstance().getMaprefUri() )
            .addAttribute( "revision", getRevisionString() );

            Collection properties = getInstance().getProperties();
            for (Iterator iter = properties.iterator(); iter.hasNext(); ) {
                HashMap hashMap = (HashMap)iter.next();
                String pred = (String)hashMap.get("predicate");
                if ( pred.equals( ONTOLOGY + "metricName" ) ) {
                    statisticElement.addElement( "name" ).addText( (String)hashMap.get( "label" ) );
                }
                if ( pred.equals( ONTOLOGY + "metricType" ) ) {
                    statisticElement.addElement( "type" ).addText( (String)hashMap.get( "label" ) );
                }
                if ( pred.equals( RDFS.comment.toString() ) ) {
                    statisticElement.addElement( "doc" ).addText( (String)hashMap.get( "label" ) );
                }
            }
        }
    }


    /*
     * TaskNode
     */
    private class TaskNode extends DocumentNode {
        public TaskNode(Instance instance, Element element)  throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element taskElement = element.addElement( "task" )
            .addAttribute( "type", getInstance().getType().getMaprefUri() )
            .addAttribute( "mapref-uri", getInstance().getMaprefUri() )
            .addAttribute( "revision", getRevisionString() );

            taskElement.addElement( "name" ).addText( getInstance().getName() );
            logger.debug("added view doc element for task instance: "+getInstance().getMaprefUri());

            Collection properties = getInstance().getProperties();
            for (Iterator iter = properties.iterator(); iter.hasNext(); ) {
                HashMap hashMap = (HashMap)iter.next();
                String pred = (String)hashMap.get("predicate");
                String literal = (String)hashMap.get( "label" );

                if ( pred.equals( ONTOLOGY + "actual-startdate" ) ) {
                    taskElement.addElement( "actual-startdate" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "actual-finishdate" ) ) {
                    taskElement.addElement( "actual-finishdate" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "planned-startdate" ) ) {
                    taskElement.addElement( "planned-startdate" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "planned-finishdate" ) ) {
                    taskElement.addElement( "planned-finishdate" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "project-status" ) ) {
                    taskElement.addElement( "task-status" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "task-priority" ) ) {
                    taskElement.addElement( "task-priority" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "assignor" ) ) {
                    taskElement.addElement( "assignor" ).addText( literal );
                }
                if ( pred.equals( ONTOLOGY + "assignee" ) ) {
                    taskElement.addElement( "assignee" ).addText( literal );
                }
                if ( pred.equals( RDFS.comment.toString() ) ) {
                    taskElement.addElement( "doc" ).addText( literal );
                }

            }
        }
    }


}
