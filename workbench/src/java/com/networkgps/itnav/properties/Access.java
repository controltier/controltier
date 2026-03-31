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
// $Id: Access.java 9711 2010-01-15 21:16:10Z ahonor $
//
package com.networkgps.itnav.properties;



import com.networkgps.itnav.instances.PropertyEntity;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.map.Cls;
import org.opendepo.services.metadata.MetadataFacility;


/**
 */
public final class Access {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Access.class.getName());

    /*
     * "de-serialize" an object from the map with all of its properties and resources
     */
    public static Bean getInstance(String maprefUri, String resourceType, String project, boolean isEdited)
            throws ResourceException {

        logger.debug("getInstance() retrieving maprefUri: " + maprefUri);
        Bean bean = new Bean();
        bean.setMaprefUri(maprefUri);
        bean.setFrameworkProject(project);
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Property p = map.getProp(maprefUri);
            bean.setResourceName(p.getName());
            Cls c = map.getCls(map.getTypeURI(resourceType));

            PropertyEntity pe = new PropertyEntity(maprefUri, c, project);
            pe.load(map);
            bean.setPropertyEntity(pe);

            // the following could be removed from here and called directly via the "Input" action
            if ( isEdited ) {
                if("Instance".equals(pe.getRangeDataType())){
                    pe.setAllowedClasses(map);
                    //pe.setPossibleInstanceValuesMap( map );   
                }
            }
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage());
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
        return bean;
    }

   public static Bean getInstanceWithAllowedClasses(String maprefUri, String resourceType,
						    String project)
    throws ResourceException {

        logger.debug("getInstance() retrieving maprefUri: "+maprefUri);
        Bean bean = new Bean();
        bean.setMaprefUri( maprefUri );
        bean.setFrameworkProject( project );
        try {
            ExtMap map = MetadataFacility.instance().getProject(project );
            Property p = map.getProp( maprefUri );
            bean.setResourceName( p.getName() );
            
            Cls c = map.getCls(map.getTypeURI(resourceType));

            PropertyEntity pe = new PropertyEntity(maprefUri, c, project);
            pe.setProject( project );
            pe.setDomainCls( resourceType );
            pe.load(map);
            pe.fillPossibleAllowedClasses(map);
            bean.setPropertyEntity( pe );
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage());
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
        return bean;
    }

   public static Bean getInstanceWithDefaultInstanceValues(String maprefUri, String resourceType,
						    String project)
    throws ResourceException {

        logger.debug("getInstance() retrieving maprefUri: "+maprefUri);
        Bean bean = new Bean();
        bean.setMaprefUri( maprefUri );
        bean.setFrameworkProject( project );
        try {
            ExtMap map = MetadataFacility.instance().getProject(project );
            Property p = map.getProp( maprefUri );
            bean.setResourceName( p.getName() );
            
            Cls c = map.getCls(map.getTypeURI(resourceType));

            PropertyEntity pe = new PropertyEntity(maprefUri, c, project);
            pe.setProject( project );
            pe.setDomainCls( resourceType );
            pe.load(map);
            pe.setPossibleInstanceValuesMap( map );
            bean.setPropertyEntity( pe );
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage());
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
        return bean;
    }

       public static Bean getInstanceWithAllowedParents(String maprefUri, String resourceType,
						    String project)
    throws ResourceException {

        logger.debug("getInstance() retrieving maprefUri: "+maprefUri);
        Bean bean = new Bean();
        bean.setMaprefUri( maprefUri );
        bean.setFrameworkProject( project );
        try {
            ExtMap map = MetadataFacility.instance().getProject( project );
            Property p = map.getProp( maprefUri );
            bean.setResourceName( p.getName() );
            
            Cls c = map.getCls(map.getTypeURI(resourceType));

            PropertyEntity pe = new PropertyEntity(maprefUri, c, project);
            pe.setProject( project );
            pe.setDomainCls( resourceType );
            pe.load(map);
            pe.setAllowedParents(map);
            pe.fillPossibleAllowedParents(map);
            bean.setPropertyEntity( pe );
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage());
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
        return bean;
    }

    

    public static Bean store(Bean input) throws ResourceException {
        PropertyEntity pe = input.getPropertyEntity();
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), pe.getAuthor(), pe.getComment());
            // Store it
            pe.store(map);
            input.setMaprefUri(pe.getMaprefUri());
            input.setResourceType(pe.getDomainCls());
        } catch (DepoException e) {
            logger.error("Failed storing instance: " + e.getMessage());
            throw new ResourceException("Failed storing instance: " + e.getMessage());
        }
        return input;
    }


}
