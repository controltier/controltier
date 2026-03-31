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
 * FSBackend.java
 *
 * Created on January 29, 2004, 11:47 AM
 * $Id: FSBackend.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.ModelMaker;
import com.hp.hpl.jena.shared.ReificationStyle;

import java.util.Properties;


/**
 * Singleton backend which creates a Jean FileModelMaker from the configuration of the bootstrap properties. The
 * properties key for the "filebase" configuration is here: {@link #FILEBASE_KEY}. <br> This backend type is "fs". (see
 * {@link BackendFactory#BACKEND_TYPE}.)
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 * @see {@link BackendFactory}
 */
public class FSBackend implements JenaBackend {
    /**
     * Properties key for the "filebase" configuration of a file system based jena model store.  Key: {@value}
     */
    public static final String FILEBASE_KEY = "ngps.workbench.backend.fs.base";
    private static final FSBackend singleton = new FSBackend();

    /**
     * Creates a new instance of FSKnowledgeMapCreator
     */
    private FSBackend() {
        BackendFactory.registerBackend("fs", this);
    }

    private ModelMaker inst = null;

    /**
     * return a ModelMaker for a file system based backend.
     *
     * @throws RuntimeException if the key is not found in the configuration properties
     * @see ModelFactory
     */
    public synchronized ModelMaker getBackendModelMaker() {
        if (null != inst) {
            return inst;
        }
        Properties props = BackendFactory.getBootstrapProperties();
        String fileBase = props.getProperty(FILEBASE_KEY);
        if (null == fileBase) {
            throw new RuntimeException("Filebase key not found in bootstrap properties: " + FILEBASE_KEY);
        }
        
        //create the modelspec model
        /*
        Model model = ModelFactory.createDefaultModel();
        Resource p = model.createResource();
        Resource r = model.createResource();
        
        model.add(p,JMS.maker,r);
        model.add(r,JMS.reificationMode,JMS.rsStandard);
        model.add(r,JMS.fileBase,fileBase);
        */
        
        return ModelFactory.createFileModelMaker(fileBase, ReificationStyle.Convenient);
    }

    public LockingStrategy getLockingStrategyInstance() {
        return new SingleTransactionLockingStrategyImpl();
    }


}
