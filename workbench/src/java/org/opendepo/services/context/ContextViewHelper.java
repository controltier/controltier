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
// $Id: ContextViewHelper.java 9673 2010-01-10 18:09:08Z ahonor $
//

package org.opendepo.services.context;


import org.apache.log4j.Logger;
import org.dom4j.Element;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.document.DocumentFacility;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.version.VersionFacility;
import org.opendepo.utils.Stopwatch;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * ContextViewHelper provides methods for adding info about a 
 * ContextView to a DOM tree.
 * {@link #writeRepresentation(Element,String,ContextView) writeRepresentation}
 * provides a way of adding the data view representation to a DOM tree. <br>
 * {@link #writeConstraints(Element,ContextView) writeConstraints} 
 * adds the constraint parameters to a DOM tree at a certain point.
 *
 *
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 * @since         JDK1.4
 */
public class ContextViewHelper {

    static Logger logger = Logger.getLogger(ContextViewHelper.class);

    private static class EntityNode extends DocumentNode {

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

        private String project = null;

        private String getFrameworkProject() { return this.project; }

        private void setFrameworkProject(String project) {this.project = project; }


        /**
         * visitedEntities contains a list of maprefUris of entities that have a 'entity' node in the data view.
         */
        private ArrayList visitedEntities = new ArrayList();

        /*
         * Constructor
         */
        public EntityNode(Map map, Instance instance, Element element,
                          String role, String direction, int proximity, String project)
                throws DepoException {
            super(instance, element);
            setMap(map);
            setRole(role);
            setDirectionConstraint(direction);
            setProximityConstraint(proximity);
            setFrameworkProject(project);
        }

        /*
         * writeToElement
         */
        public void writeToElement(Element entitiesElement) throws DepoException {
            writeEntityElements(entitiesElement, getInstance(), 1, getRole());
        }


        /*
         * writeEntityElements
	 * Uses the visitedEntities array to track which entities have had
	 * entity nodes created to avoid duplicates.
         */
        protected void writeEntityElements(Element entities, Instance entityInstance, int depth, String role)
                throws DepoException {
            if (!this.visitedEntities.contains(entityInstance.getMaprefUri())) {
                Element entity = entities.addElement("entity")
                        .addAttribute("class", entityInstance.getType().getMaprefUri())
                        .addAttribute("mapref-uri", entityInstance.getMaprefUri())
                        .addAttribute("name", entityInstance.getName())
                        .addAttribute("role", role)
                        .addAttribute("revision", getRevisionString())
                        .addAttribute("order", entityInstance.getOrder().getName())
                        .addAttribute("superclass", entityInstance.getType().getSuperclass().getName());

                entity.addElement("doc").addText(entityInstance.getDocumentation());
                Cls order = entityInstance.getOrder();
                
                if (order.getMaprefUri().equals(Types.Setting.getURI())) {
                    SettingNode.addTargetInstanceProperties(entity,entityInstance);
                } else if (order.getMaprefUri().equals(Types.Command.getURI())) {
                    CommandNode.addTargetInstanceProperties(entity,entityInstance);
                } else if (order.getMaprefUri().equals(Types.Statistic.getURI())) {
                    StatisticNode.addTargetInstanceProperties(entity,entityInstance);
                } else if (order.getMaprefUri().equals(Types.Node.getURI())) {
                    NodeNode.addTargetInstanceProperties(entity,entityInstance);
                } else if (order.getMaprefUri().equals(Types.Package.getURI())) {
                    PackageNode.addTargetInstanceProperties(entity,entityInstance);
                } else if (order.getMaprefUri().equals(Types.Deployment.getURI())){
                    DeploymentNode.addTargetInstanceProperties(entity, entityInstance);
                }else if ( order.getMaprefUri().equals(Types.Mediator.getURI())){
                    DeploymentNode.addTargetInstanceProperties(entity, entityInstance);
                }else if(  order.getMaprefUri().equals(Types.Service.getURI())) {
                    DeploymentNode.addTargetInstanceProperties(entity, entityInstance);
                } else if (order.getMaprefUri().equals(Types.Assembly.getURI())) {
                } else {
                    logger.warn("No specialized order recognized for instance: " + order.getName());
                }
                
                Stopwatch T = new Stopwatch(logger);
                
                T.start();
                writeRefererElements(entity, entityInstance, depth);
                    T.mark(depth+" writeRefererElements");
                writeResourceElements(entity, entityInstance, depth);
                    T.mark(depth+" writeResourceElements");
                writeTransforms(entity, entityInstance, depth);
                    T.mark(depth+" writeTransforms");

                this.visitedEntities.add(entityInstance.getMaprefUri());
            }
        }

        protected void writeTransforms(Element entity, Instance entityInstance, int depth) throws DepoException {

            Collection resSet = DocumentFacility.instance().getXforms(getFrameworkProject(), entityInstance.getMaprefUri());
            Element docs = entity.addElement("documents");
            if (null != resSet) {
                Iterator iter = resSet.iterator();
                while (iter.hasNext()) {
                    Xform x = (Xform) iter.next();
                    new TransformNode(entityInstance, x, docs);
                }
            }
        }

        /*
         * writeResourceElements
         */
        protected void writeResourceElements(Element entity, Instance entityInstance, int depth)
                throws DepoException {
            ExtMap map = entityInstance.getKnowledgeMap();

            Collection resources = map.getResources(entityInstance);
            //logger.debug("Found " + resources.size() + " resources");
            Element resourcesElement = entity.addElement("resources")
                    .addAttribute("target-proximity", Integer.toString(depth));
            Stopwatch T = new Stopwatch(logger);
            for (Iterator iter = resources.iterator(); iter.hasNext();) {
                Instance instance = (Instance) iter.next();
        		Cls order = instance.getOrder();
		
                if (order.getMaprefUri().equals(Types.Setting.getURI())) {
                    T.start();
                    new SettingNode(instance, resourcesElement);
                    if(depth == 1){
                        T.mark("created SettingNode");
                    }
                
                } else if (order.getMaprefUri().equals(Types.Command.getURI())) {
                    T.start();
                    new CommandNode(instance, resourcesElement);
                    if(depth == 1){
                        T.mark("created CommandNode");
                    }
                } else if (order.getMaprefUri().equals(Types.Statistic.getURI())) {
                    T.start();
                    new StatisticNode(instance, resourcesElement);
                    if(depth == 1){
                        T.mark("created StatisticNode");
                    }
                } else if (order.getMaprefUri().equals(Types.Node.getURI())) {
                    T.start();
                    new NodeNode(instance, resourcesElement);
                    if(depth == 1){
                        T.mark("created NodeNode");
                    }
                    if ( depth < getProximityConstraint()  ) {
                        // recursive call to traverse one level out
                        int newDepth = depth + 1;
          //              logger.debug("Recurisng out to new depth: " + newDepth);
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth, "resource");
                        if(depth == 1){
                            T.mark("NodeNode writeEntityElements");
                        }
                    }
                } else if (order.getMaprefUri().equals(Types.Package.getURI())) {
                    T.start();
                    new PackageNode(instance, resourcesElement);
                    if(depth == 1){
                        T.mark("created PackageNode");
                    }
                    if (depth < getProximityConstraint()) {
                        // recursive call to traverse one level out
                        int newDepth = depth + 1;
            //            logger.debug("Recurisng out to new depth: " + newDepth);
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth, "resource");
                        if(depth == 1){
                            T.mark("packagenode writeEntityElements");
                        }
                    }
                } else if (order.getMaprefUri().equals(Types.Deployment.getURI())) {
                    T.start();
                    new DeploymentNode( instance, resourcesElement );
                    if(depth == 1){
                        T.mark("created DeploymentNode");
                    }
                    if ( depth < getProximityConstraint()  ) {
                        // recursive call to traverse one level out
                        int newDepth = depth+1;
                        //logger.debug("Recurisng out to new depth: " + newDepth);
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth , "resource");
                        if(depth == 1){
                            T.mark("DeploymentNode writeEntityElements");
                        }
                    }
                } else if (order.getMaprefUri().equals(Types.Service.getURI())) {
                    T.start();
                    new DeploymentNode(instance, resourcesElement, "Service");
                    if (depth == 1) {
                        T.mark("created DeploymentNode");
                    }
                    if (depth < getProximityConstraint()) {
                        // recursive call to traverse one level out
                        int newDepth = depth + 1;
                        //logger.debug("Recurisng out to new depth: " + newDepth);
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth, "resource");
                        if (depth == 1) {
                            T.mark("DeploymentNode writeEntityElements");
                        }
                    }
                } else if (order.getMaprefUri().equals(Types.Mediator.getURI())) {
                    T.start();
                    new DeploymentNode(instance, resourcesElement, "Mediator");
                    if (depth == 1) {
                        T.mark("created DeploymentNode");
                    }
                    if (depth < getProximityConstraint()) {
                        // recursive call to traverse one level out
                        int newDepth = depth + 1;
                        //logger.debug("Recurisng out to new depth: " + newDepth);
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth, "resource");
                        if (depth == 1) {
                            T.mark("DeploymentNode writeEntityElements");
                        }
                    }
                } else if (order.getMaprefUri().equals(Types.Assembly.getURI())) {
                    T.start();
                    new AssemblyNode( instance, resourcesElement );
                    if(depth == 1){
                        T.mark("created AssemblyNode");
                    }
                    if ( depth < getProximityConstraint()  ) {
                        // recursive call to traverse one level out
                        int newDepth = depth+1;
                        T.start();
                        writeEntityElements(getElement(), instance, newDepth , "resource");
                        if(depth == 1){
                            T.mark("AssemblyNode writeEntityElements");
                        }
                    }
                } else {
                    logger.warn("No order found for instance's type: " + entityInstance.getResourceType()
                                + " Using default document node");
                    new ResourceNode(instance, resourcesElement);
                }
            }

        }

        /*
         * writeRefererElements
         */
        protected void writeRefererElements(Element entity, Instance entityInstance, int depth)
                throws DepoException {

            Element referersElement = entity.addElement("referers");
            /*
             * Query the map for instances which share a dependency with this instance
             */
            Collection referers = map.getReferers(entityInstance);
            for (Iterator iter = referers.iterator(); iter.hasNext();) {
                Instance refererInstance = (Instance) iter.next();
                new RefererNode(refererInstance, referersElement);

                /*
                 * Recursive call only if instance is the target
                 */
                String direction = getDirectionConstraint();
                if ((direction.equals(DepoConstants.BIDIRECTIONAL) || direction.equals(DepoConstants.EXTERNAL))
                        && (entityInstance.getMaprefUri()).equals(getInstance().getMaprefUri())) {
                    Element entitiesElement = entity.getParent();
                    writeEntityElements(entitiesElement, refererInstance, getProximityConstraint(), "referer");
                }
            }

        }

    }

    /**
     * Write the data view XML nodes to an element
     */
    public static void writeRepresentation(Element entitiesElement, String role, ContextView view)
            throws DepoException {

        ExtMap map = MetadataFacility.instance().getProject(view.getFrameworkProject());
        Instance inst = map.getInstance(Utility.instanceRef(view.getMaprefUri()));
        EntityNode en = new EntityNode(map,
                                       inst,
                                       entitiesElement,
                                       role,
                                       view.getDirectionConstraint(),
                                       view.getProximityConstraint(),
                                       view.getFrameworkProject());
        en.writeToElement(entitiesElement);
    }

    /**
     * Append nodes for the context view constraints to an element
     *
     * @param parent the parent Element for the new elements
     * @param view   the ContextView
     *
     * @return the new Constraints element
     */
    public static Element writeConstraints(Element parent, ContextView view) {
        Element constraintsElement = parent.addElement("constraints");

        Element proxEl = constraintsElement.addElement("proximity-constraint");
        if (view.getProximityConstraint() > 0) {
            proxEl.addText(Integer.toString(view.getProximityConstraint()));
        }
        if (null != view.getDirectionConstraint()) {
            constraintsElement.addElement("direction-constraint").addText(view.getDirectionConstraint());
        }
        return constraintsElement;
    }

    /* ----------------------------------------------------------------------------
     * Private inner classes
     * ----------------------------------------------------------------------------
     */

    /*
     * TransformNode
     */
    private static class TransformNode extends DocumentNode {
        Xform autodoc;

        public TransformNode(Instance instance, Xform autodoc, Element element) throws DepoException {
            super(instance, element);
            this.autodoc = autodoc;
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            ExtMap map = autodoc.getKnowledgeMap();
            String outputUri = DepoConstants.DAV_URI + autodoc.getOutputDoc().getPath() + "/" + autodoc.getOutputDoc()
                    .getName();
	    /*
            DAVResource output = null;
            if (DAVFacility.instance().hasStoredResource(outputUri)) {
                output = DAVFacility.instance().getStoredResource(outputUri, "TEXT");

            }
	    */
            Element document = element.addElement("document")
		.addAttribute("path", autodoc.getOutputDoc().getPath())
		.addAttribute("name", autodoc.getOutputDoc().getName())
		.addAttribute("type", autodoc.getOutputType());
	    //.addAttribute("exists", null==output? "false" : "true");
            Element desc = document.addElement("description")
                    .addText(autodoc.getDescription());

            org.opendepo.depo.map.Doc template = null;

            if (map.docExists(Utility.fullpathFromDoc(autodoc.getTemplateDoc()))) {
                template = autodoc.getTemplate();
            }
            Element tpl = document.addElement("template")
		.addAttribute("path", autodoc.getTemplateDoc().getPath())
		.addAttribute("name", autodoc.getTemplateDoc().getName())
		.addAttribute("type", autodoc.getTemplateType());
            writeConstraints(document, DocumentFacility.instance().contextView(autodoc));
        }
    }

    /*
     * ResourceNode
     */
    private static class ResourceNode extends DocumentNode {
        public ResourceNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            Element resource = element.addElement("resource")
                    .addAttribute("class", getInstance().getType().getMaprefUri())
                    .addAttribute("mapref-uri", getInstance().getMaprefUri())
                    .addAttribute("revision", getRevisionString());

            resource.addElement("name").addText(getInstance().getName());

        }
    }

    /*
     * RefererNode
     */
    private static class RefererNode extends DocumentNode {
        public RefererNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            element.addElement("referer")
                    .addAttribute("name", getInstance().getName())
                    .addAttribute("class", getInstance().getType().getMaprefUri())
                    .addAttribute("mapref-uri", getInstance().getMaprefUri());
        }
    }


    /*
     * AssemblyNode
     */
    private static class AssemblyNode extends DocumentNode {
        public AssemblyNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            Element settingElement = element.addElement("assembly")
                    .addAttribute("mapref-uri", getInstance().getMaprefUri())
                    .addAttribute("type", getInstance().getType().getMaprefUri())
                    .addAttribute("revision", getRevisionString());
            settingElement.addElement("name").addText(getInstance().getName());
            settingElement.addElement("doc").addText(getInstance().getDocumentation());
        }
    }

    /*
     * SettingNode
     */
    private static class SettingNode extends DocumentNode {
        public SettingNode(Instance instance, Element element)
                throws DepoException {
            super(instance, element);
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            System.out.println("Writing to element: " + element.getPath());
            Element settingElement = element.addElement("setting")
                    .addAttribute("mapref-uri", getInstance().getMaprefUri())
                    .addAttribute("type", getInstance().getType().getMaprefUri())
                    .addAttribute("revision", getRevisionString());
            settingElement.addElement("name").addText(getInstance().getName());
            settingElement.addElement("doc").addText(getInstance().getDocumentation());
            addInstanceProperties(settingElement, getInstance());
        }
        public static void addInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.settingValue.getURI()) ;
            element.addElement( "value" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.settingType.getURI()) ;
            element.addElement( "type" ).addText(null==val?"":val );
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.settingValue.getURI()) ;
            element.addElement( "setting-value" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.settingType.getURI()) ;
            element.addElement( "setting-type" ).addText(null==val?"":val );
        }
    }


    /*
     * CommandNode
     */
    private static class CommandNode extends DocumentNode {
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
            commandElement.addElement("doc").addText(getInstance().getDocumentation());
            addInstanceProperties(commandElement, getInstance());
        }
        public static void addInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.controller.getURI()) ;
            element.addElement( "controller" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.executionString.getURI()) ;
            element.addElement( "execution-string" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.argumentString.getURI()) ;
            element.addElement( "argument-string" ).addText(null==val?"":val );
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.controller.getURI()) ;
            element.addElement( "controller" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.executionString.getURI()) ;
            element.addElement( "execution-string" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.argumentString.getURI()) ;
            element.addElement( "argument-string" ).addText(null==val?"":val );
        }
    }


    /*
     * StatisticNode
     */
    private static class StatisticNode extends DocumentNode {
        public StatisticNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }

        public void writeToElement(Element element) throws DepoException {
            Element statisticElement = element.addElement("statistic")
                    .addAttribute("type", getInstance().getType().getMaprefUri())
                    .addAttribute("mapref-uri", getInstance().getMaprefUri())
                    .addAttribute("revision", getRevisionString());
            statisticElement.addElement("name").addText(getInstance().getName());
            statisticElement.addElement("doc").addText(getInstance().getDocumentation());
            addInstanceProperties(statisticElement, getInstance());
        }
        public static void addInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.metricName.getURI()) ;
            element.addElement( "metric-name" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.metricType.getURI()) ;
            element.addElement( "metric-type" ).addText(null==val?"":val );
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.metricName.getURI()) ;
            element.addElement( "metric-name" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.metricType.getURI()) ;
            element.addElement( "metric-type" ).addText(null==val?"":val );
        }
    }


    /*
     * NodeNode
     */
    private static class NodeNode extends DocumentNode {
        public NodeNode(Instance instance, Element element) throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element nodeElement = element.addElement( "assembly" )
		.addAttribute( "type", getInstance().getType().getMaprefUri() )
		.addAttribute( "mapref-uri", getInstance().getMaprefUri() )
		.addAttribute("order", "Node")
		.addAttribute( "revision", getRevisionString() );

            nodeElement.addElement( "name" ).addText( getInstance().getName() );
            nodeElement.addElement( "doc" ).addText( getInstance().getDocumentation() );
            //logger.debug("added view doc element for node instance: "+getInstance().getMaprefUri());
            addInstanceProperties(nodeElement, getInstance());
        }
        public static void addInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.ctl_base.getURI());
            element.addElement("ctl-base").addText(null == val ? "" : val);
            val = instance.getStringProperty(Types.ctl_home.getURI());
            element.addElement("ctl-home").addText(null == val ? "" : val);
            val = instance.getStringProperty(Types.ctl_username.getURI());
            element.addElement("ctl-username").addText(null == val ? "" : val);
            boolean haspass = null!=instance.getStringProperty(Types.ctl_password.getURI());
            element.addElement("ctl-password-set").addText(Boolean.toString(haspass));
            val = instance.getStringProperty(Types.os_family.getURI()) ;
            element.addElement( "os-family" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_name.getURI()) ;
            element.addElement( "os-name" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_arch.getURI()) ;
            element.addElement( "os-arch" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_version.getURI()) ;
            element.addElement( "os-version" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.hostname.getURI()) ;
            element.addElement( "hostname" ).addText(null==val?"":val );
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            
            String val;
            val = instance.getStringProperty(Types.ctl_base.getURI());
            element.addElement("ctl-base").addText(null == val ? "" : val);
            val = instance.getStringProperty(Types.ctl_home.getURI());
            element.addElement("ctl-home").addText(null == val ? "" : val);
            val = instance.getStringProperty(Types.ctl_username.getURI());
            element.addElement("ctl-username").addText(null == val ? "" : val);
            boolean haspass = null != instance.getStringProperty(Types.ctl_password.getURI());
            element.addElement("ctl-password-set").addText(Boolean.toString(haspass));
            val = instance.getStringProperty(Types.os_family.getURI()) ;
            element.addElement( "os-family" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_name.getURI()) ;
            element.addElement( "os-name" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_arch.getURI()) ;
            element.addElement( "os-arch" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.os_version.getURI()) ;
            element.addElement( "os-version" ).addText(null==val?"":val );
            val = instance.getStringProperty(Types.hostname.getURI()) ;
            element.addElement( "hostname" ).addText(null==val?"":val );
        }
    }


   /*
     * PackageNode
     */
    private static class PackageNode extends DocumentNode {
        public PackageNode(Instance instance, Element element)  throws DepoException {
            super(instance, element);
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element pkgElement = element.addElement( "package" )
            .addAttribute( "type", getInstance().getType().getMaprefUri() )
            .addAttribute( "mapref-uri", getInstance().getMaprefUri() )
            .addAttribute("order", "Package")
            .addAttribute( "revision", getRevisionString() )
            ;
            Stopwatch T = new Stopwatch(logger);
            pkgElement.addElement( "name" ).addText( getInstance().getName() );
            pkgElement.addElement("doc").addText(getInstance().getDocumentation());
            //logger.debug("added view doc element for package instance: "+getInstance().getMaprefUri());

            T.start();
            addInstanceProperties(pkgElement, getInstance());
            T.mark("finish packagenode writeToElement");
            
            
        }
        public static void addInstanceProperties(Element element, Instance instance){
            String val;
            val = instance.getStringProperty(Types.package_filename.getURI()) ;
            element.addElement( "package-filename" ).addText(null==val?"":val );
            val=instance.getStringProperty(Types.package_base.getURI()) ;
            element.addElement( "package-base" ).addText( null==val?"":val);
            val =instance.getStringProperty(Types.package_version.getURI());
            
            element.addElement( "package-version" ).addText( null==val?"":val );
            val = instance.getStringProperty(Types.package_release.getURI());
            
            element.addElement( "package-release" ).addText(null==val?"":val );
            val=instance.getStringProperty(Types.package_arch.getURI()) ;
            
            element.addElement( "package-arch" ).addText( null==val?"":val);
            val = instance.getStringProperty(Types.package_buildtime.getURI());
            
            element.addElement( "package-buildtime" ).addText(null==val?"":val  );
            val =  instance.getStringProperty(Types.package_vendor.getURI()) ;
            
            element.addElement( "package-vendor" ).addText(null==val?"":val);
            val = instance.getStringProperty(Types.package_repo_url.getURI());

            element.addElement("package-repo-url").addText(null == val ? "" : val);
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            String val;
            val = instance.getStringProperty(Types.package_filename.getURI()) ;
            element.addElement( "package-filename" ).addText(null==val?"":val );
            val=instance.getStringProperty(Types.package_base.getURI()) ;
            element.addElement( "package-base" ).addText( null==val?"":val);
            val =instance.getStringProperty(Types.package_version.getURI());
            
            element.addElement( "package-version" ).addText( null==val?"":val );
            val = instance.getStringProperty(Types.package_release.getURI());
            
            element.addElement( "package-release" ).addText(null==val?"":val );
            val=instance.getStringProperty(Types.package_arch.getURI()) ;
            
            element.addElement( "package-arch" ).addText( null==val?"":val);
            val = instance.getStringProperty(Types.package_buildtime.getURI());
            
            element.addElement( "package-buildtime" ).addText(null==val?"":val  );
            val =  instance.getStringProperty(Types.package_vendor.getURI()) ;
            
            element.addElement( "package-vendor" ).addText(null==val?"":val);
            val = instance.getStringProperty(Types.package_repo_url.getURI());

            element.addElement("package-repo-url").addText(null == val ? "" : val);
        }
    }

  /*
     * DeploymentNode
     */
    private static class DeploymentNode extends DocumentNode {
        private String orderName = "Deployment";
        public DeploymentNode(Instance instance, Element element)  throws DepoException {
            this(instance, element, null);
        }

        public DeploymentNode(Instance instance, Element element, String orderName) throws DepoException {
            super(instance, element);
            if(null!=orderName)
                this.orderName = orderName;
            writeToElement(element);
        }
        public void writeToElement(Element element) throws DepoException {
            Element depElement = element.addElement( "assembly" )
		.addAttribute( "type", getInstance().getType().getMaprefUri() )
		.addAttribute( "mapref-uri", getInstance().getMaprefUri() )
		.addAttribute("order", orderName)
		.addAttribute( "revision", getRevisionString() );

            depElement.addElement( "name" ).addText( getInstance().getName() );
            depElement.addElement( "doc" ).addText( getInstance().getDocumentation() );
            //logger.debug("added view doc element for deployment instance: "+getInstance().getMaprefUri());

            addInstanceProperties(depElement, getInstance());
        }
        public static void addInstanceProperties(Element element, Instance instance){
            String val;
            val = instance.getStringProperty(Types.deployment_basedir.getURI()) ;
            element.addElement( "basedir" ).addText(null==val?"":val );
        }
        public static void addTargetInstanceProperties(Element element, Instance instance){
            String val;
            val = instance.getStringProperty(Types.deployment_basedir.getURI()) ;
            element.addElement( "deployment-basedir" ).addText(null==val?"":val );
        }
    }


    public static abstract class DocumentNode {
        // instance
        private Instance instance = null;

        public Instance getInstance() {return this.instance;}

        public void setInstance(Instance instance) {this.instance = instance;}

        // element
        private Element element = null;

        public Element getElement() {return this.element;}

        public void setElement(Element element) {this.element = element;}

        // revision
        public String getRevisionString() throws DepoException {
            // default version number
            Integer version = new Integer(0);
            // get project name
            String project = getInstance().getKnowledgeMap().getProject().getName();
            // lookup last revision for this instance
            Collection versions = VersionFacility.instance().getLastObjectRevisions(project,
                                                                                    getInstance().getMaprefUri(),
                                                                                    1);
            // check if any versions exist
            if (versions.size() > 0) {
                Iterator iter = versions.iterator();
                Revis rv = (Revis) iter.next();
                // set it
                version = new Integer(rv.getRevisionNumber().toInt());
            }
            return version.toString();

        }


        /*
         * writeToElement
         */
        public abstract void writeToElement(Element element) throws DepoException;


        /*
         * default constructor
         */
        public DocumentNode(Instance instance, Element element) throws DepoException {
            setInstance(instance);
            setElement(element);
            //System.out.println("Created new DocumentNode instance for :" + instance.getName());
        }

    }

}
