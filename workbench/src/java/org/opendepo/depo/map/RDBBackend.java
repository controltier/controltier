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
 * RDBBackend.java
 *
 * Created on January 29, 2004, 11:35 AM
 * $Id: RDBBackend.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.db.DBConnection;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.ModelMaker;
import com.hp.hpl.jena.shared.ReificationStyle;

import java.util.Properties;


/**
 * Singleton backend which creates a Jean ModelRDBMaker from the configuration of the bootstrap properties. <br> This
 * backend type is "rdb". (see {@link BackendFactory#BACKEND_TYPE}.)
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 * @see {@link BackendFactory}
 */
public class RDBBackend implements JenaBackend {
    /**
     * Properties key for the "dbUser" configuration of a RDB based jena model store.  Key: {@value}
     */
    public static final String DB_USER_KEY = "ngps.workbench.backend.rdb.user";
    /**
     * Properties key for the "dbPass" configuration of a RDB based jena model store.  Key: {@value}
     */
    public static final String DB_PASS_KEY = "ngps.workbench.backend.rdb.pass";
    /**
     * Properties key for the "dbType" configuration of a RDB based jena model store.  Key: {@value}
     */
    public static final String DB_TYPE_KEY = "ngps.workbench.backend.rdb.type";
    /**
     * Properties key for the "dbUrl" configuration of a RDB based jena model store.  Key: {@value}
     */
    public static final String DB_URL_KEY = "ngps.workbench.backend.rdb.url";
    /**
     * Properties key for the "dbClass" configuration of a RDB based jena model store.  Key: {@value}
     */
    public static final String DB_CLAS_KEY = "ngps.workbench.backend.rdb.class";

    private static final RDBBackend singleton = new RDBBackend();

    /**
     * Creates a new instance of RDBKnowledgeMapCreator
     */
    private RDBBackend() {
        BackendFactory.registerBackend("rdb", this);
    }

    private ModelMaker inst = null;

    /**
     * return a ModelMaker for a RDB based backend.
     *
     * @throws RuntimeException if any required key is not found in the configuration properties
     * @see ModelFactory
     */
    public synchronized ModelMaker getBackendModelMaker() {
        if (null != inst) {
            return inst;
        }
        Properties props = BackendFactory.getBootstrapProperties();
        String dbUser = props.getProperty(DB_USER_KEY);
        String dbPass = props.getProperty(DB_PASS_KEY);
        String dbType = props.getProperty(DB_TYPE_KEY);
        String dbUrl = props.getProperty(DB_URL_KEY);
        String dbClass = props.getProperty(DB_CLAS_KEY);

        if (null == dbUser) {
            throw new RuntimeException("DB User key not found in bootstrap properties: " + DB_USER_KEY);
        }
        if (null == dbPass) {
            throw new RuntimeException("DB Pass key not found in bootstrap properties: " + DB_PASS_KEY);
        }
        if (null == dbType) {
            throw new RuntimeException("DB Type key not found in bootstrap properties: " + DB_TYPE_KEY);
        }
        if (null == dbUrl) {
            throw new RuntimeException("DB URL key not found in bootstrap properties: " + DB_URL_KEY);
        }
        if (null == dbClass) {
            throw new RuntimeException("DB Class key not found in bootstrap properties: " + DB_CLAS_KEY);
        }

        try {
            Class.forName(dbClass);
        } catch (ClassNotFoundException exc) {
            throw new RuntimeException("Unable to load DB driver class: " + dbClass + " : " + exc);
        }
        DBConnection con = new DBConnection(dbUrl, dbUser, dbPass, dbType);
        inst = ModelFactory.createModelRDBMaker(con, ReificationStyle.Convenient);
        return inst;
    }

    public LockingStrategy getLockingStrategyInstance() {
        return new NormalLockingStrategyImpl();
    }
}
