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
// $Id: Store.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;


import com.networkgps.itnav.instances.ClassEntity;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;

import java.util.ArrayList;


/**
 * Insert or update a Entity Class
 *
 * @author Alex Honor
 */
public class Store extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Store.class.getName());

    /*
     * execute
    */
    public Object go() throws Exception {


        ClassEntity ce = getClassEntity();

        String project = getFrameworkProject();
        if (null == project) {
            throw new ParameterException("Project not specified.");
        }
        String resourceType = ce.getResourceType();
        if (null == resourceType) {
            throw new ParameterException("Type name not specified.");
        }
        String resourceSupertype = ce.getResourceSupertype();
        if (null == resourceSupertype) {
            throw new ParameterException("Supertype not specified.");
        }
        // don't allow any circular relations
        if (resourceType.equals(resourceSupertype)) {
            throw new ParameterException("Can't have type that has itself as its Supertype.");
        }
        // An array list to hold the process results
        ArrayList classes = new ArrayList();

        
        // strip white space off name
        ce.setResourceType(removeWhitespace(resourceType));

        // Determine if this store action is for a simple edit or a re-naming of the class
        String origName = getOrigName();
        boolean rename = false;
        String checkName = (origName == null ? resourceType : origName);
        boolean exists = Access.existsCls(project, checkName);
        if (exists && isTypeCreate()){
            throw new ResourceException("Cannot create type: A type with name '" + checkName + "' already exists.");
        }else if (!exists && !isTypeCreate()){
            throw new ResourceException("Cannot modify type: Type '" + checkName + "' does not exist.");
        }
        if (exists
	    && com.networkgps.itnav.version.Access.isTypeVersionHistoryLocked(project,
									   checkName)) {
            logger.debug("Cannot modify class: version history is locked");
            throw new ResourceException("Cannot modify type " + checkName,
                                        new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                                          "Version History is locked for Type: "
							  + checkName));
        } else if (isTypeCreate()) {
            Access.createCls(this, getContext().getUserName(), ce.getComment());
        } else {
            if (null != origName && !"".equals(origName)) {
                if (!origName.equals(ce.getResourceType())) {
                    rename = true;
                }
            }
            if (rename) {
                throw new ResourceException("Renaming Types is not currently supported.");
            } else {
                Access.storeCls(this, getContext().getUserName(), ce.getComment());
            }
        }

        //if the user just modified the type in the context, we need to
        // tell the context to refresh the metadata
        getContext().refreshType();
        
        //if a new subtype was created, or class was renamed, then the type
        // in the context should be changed.
        //  (if the type was only modified, this will do nothing)
        getContext().updateContext(getFrameworkProject(), ce.getResourceType());
        
        // Lookup class from map to return info as a bean.
        //Bean bean = Access.getCls(this);
        ProcessResult result = new ProcessResultBase(this);
        result.setData(this);
        result.setName("clsForm");
        result.setScope("request");
        result.setSingleForm(true);
        classes.add(result);


        // Package it for the web tier
        ProcessResult results = new ProcessResultBase(classes);
        results.setAggregate(true);
        return (Object) results;
    }

} 

