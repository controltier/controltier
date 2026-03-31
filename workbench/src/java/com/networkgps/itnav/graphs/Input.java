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

/*
 * Created on Sep 11, 2003
 * by greg
 * $Id: Input.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.graphs;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;


/**
 * Input for graph view.
 * 
 * @see {@link }
 * @author greg
 */
public class Input extends Bean{

    // the log4j logging object
    static Logger logger = Logger.getLogger(Input.class.getName());

    /**
     * create the form input bean
     */
    public Object go() throws Exception {
        logger.debug("graphs: project:"+getFrameworkProject());
        logger.debug("graphs: mapref:"+getMaprefUri());
        logger.debug("graphs: isInternal:"+isInternalView());
        logger.debug("graphs: isimage:"+isImageRequest());
        logger.debug("graphs: proximity:"+getProximity());
        logger.debug("graphs: scope:"+getScope());
        logger.debug("graphs: format:"+getFormat());
        if(getFrameworkProject()==null)
            throw new ParameterException("FrameworkProject is not set");
        if(getScope()==null)
            setScope("any");
        if(getMaprefUri()!=null && ("none".equals(getMaprefUri()) || "".equals(getMaprefUri())))
            setMaprefUri(null);
        if(getModuleUri()!=null && "".equals(getModuleUri().trim())){
            setModuleUri(null);
        }
        if(getMaprefUri()!=null){
            //get resourceType name
            getContext().updateContext(getFrameworkProject(),getResourceType(),getMaprefUri());
        }else{
            getContext().updateContext(getFrameworkProject(),getResourceType());
        }
        ProcessResult b = new ProcessResultBase(this);
        b.setName("graphForm");
        b.setScope("request");
//        
//        
//        
//        ArrayList l = new ArrayList();
//        l.add(b);
//        
//        ProcessResult p = new ProcessResult(l);
//        p.setAggregate(true);
//        p.setData(l);
        
        return b;
    }
}
