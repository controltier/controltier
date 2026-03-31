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
// $Id: ResourceEntityInstance.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.entity;

import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Vector;
import java.util.Set;
import java.util.Date;
import java.text.SimpleDateFormat;

import java.net.URI;
import java.net.URISyntaxException;

import org.apache.commons.scaffold.lang.ResourceException;

import com.hp.hpl.jena.vocabulary.RDFS;

import org.opendepo.depo.map.*;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.services.version.ResourceVersion;
import org.opendepo.services.version.ResourceVersionHistory;
import org.opendepo.services.version.VersionFacility;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;

/**
* Base class for instance entity objects
 * @author Alex Honor
 * @version $Revision: 9673 $ $Date: 2010-01-10 19:09:08 +0100 (Sun, 10 Jan 2010) $
 * @todo refactor
 */
public class ResourceEntityInstance extends ResourceEntityBase implements ResourceEntity, EntityWrapper {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ResourceEntityInstance.class.getName());

    /**
    * Constructor
     */

    public ResourceEntityInstance(Instance resourceEntityInstance, String project) throws EntityException{
        super(resourceEntityInstance.getMaprefUri(),project);
        setEntityInstance(resourceEntityInstance);
        //init handled by EntityFacility
    }
    
    

    public EntityBean getEntityBean() {
        ResourceEntityBean reb = new ResourceEntityBeanBase(getMaprefUri(), getFrameworkProject());
        return initEntityBean(reb);
    }
    public EntityBean initEntityBean(EntityBean eb){
        if(!(eb instanceof ResourceEntityBean))
            throw new ClassCastException("EntityBean passed to initEntityBean is the wrong type");
        ResourceEntityBean reb = (ResourceEntityBean)eb;
        
        //basic EntityBean properties
        reb.setMaprefUri(getMaprefUri());
        reb.setFrameworkProject(getFrameworkProject());
        reb.setAuthor(getAuthor());
        reb.setDescription(getDescription());
        reb.setResourceType(getResourceType());
        reb.setResourceName(getResourceName());
        
        //ResourceEntityBean properties
        reb.setComment(getComment());
        reb.setCreator(getCreator());
        reb.setResourceOrder(getResourceOrder());
        reb.setLastModified(getLastModified());
        reb.setProperties(getProperties());
        reb.setReferers(getReferers());
        
        return reb;
    }
    
}

