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
 * BackendFactory.java
 *
 * Created on January 29, 2004, 11:21 AM
 * $Id: BackendFactory.java 8009 2008-03-31 21:19:40Z gschueler $
 */

package org.opendepo.depo.map;

import org.opendepo.depo.DepoConstants;
import java.util.HashMap;
import java.util.Properties;
import java.io.IOException;
import java.io.InputStream;

import org.apache.log4j.Logger;

/**
 * BackendFactory creates JenaBackend instances based on the settings in a 
 * configuration file.  The configuration file is a properties file
 * (see {@link #org.opendepo.dep.DepoConstants#DEPO_BOOTSTRAP}).
 * The "backend type" property in this file determines the type of JenaBackend
 * that will be returned.  See {@link #BACKEND_TYPE}.
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8009 $
 * @see {@link JenaBackend}
 */
public class BackendFactory {
    private static Logger logger = Logger.getLogger(BackendFactory.class);
    private static Properties loadedBootstrapProperties;
    private static HashMap registeredBackends=new HashMap();
    private static String[] defaultBackendClasses = new String[]{"org.opendepo.depo.map.FSBackend",
        "org.opendepo.depo.map.RDBBackend"};
    /** Properties key for the backend type. Key: {@value}
     */
    public static final String BACKEND_TYPE ="ngps.workbench.backend.type";
    
    private BackendFactory() {
    }

    public static void initialize(String path){
        if(null!=loadedBootstrapProperties){
            return ;
        }
        loadedBootstrapProperties = new Properties();
        try {
            InputStream in = BackendFactory.class.getClassLoader().getResourceAsStream(path);
            if (null == in) {
                throw new RuntimeException("Unable to load bootstrap properties file: " + path);
            }

            loadedBootstrapProperties.load(in);
        } catch (IOException exc) {
            logger.error("Unable to load bootstrap properties file: " + path, exc);
            throw new RuntimeException("Unable to load bootstrap properties file: " + path + " :"
                                       + exc.getMessage());
        }
    }

    static Properties getBootstrapProperties(){
        if(null != loadedBootstrapProperties)
            return loadedBootstrapProperties;

        initialize(DepoConstants.DEPO_BOOTSTRAP);

        return loadedBootstrapProperties;
    }
    
    /**
     * Register a JenaBackend for a certain type.
     */
    static void registerBackend(String type, JenaBackend backend){
        registeredBackends.put(type,backend);
    }
    
    /** Get a JenaBackend instance.
     */
    public static JenaBackend getBackend(){
        //load default backends
        for(int i=0;i<defaultBackendClasses.length;i++){
            try{
               Class.forName(defaultBackendClasses[i]);
            }catch (ClassNotFoundException exc){
                logger.warn("Backend class not found: "+exc);
            }
        }
        Properties props = getBootstrapProperties();
        String type = props.getProperty(BACKEND_TYPE);
        if(null == type)
            throw new RuntimeException("Bootstrap properties file doesn't contain "+BACKEND_TYPE+" property");
        if(null != registeredBackends.get(type)){
            return (JenaBackend) registeredBackends.get(type);
        }else{
            throw new RuntimeException("No appropriate KnowledgeMapCreator is registered for type: "+type);
        }
    }
    
    
}
