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
// $Id: DepoPropertyMgr.java,v 1.1 
//

package org.opendepo.services.property;

import org.opendepo.depo.*;

import org.apache.log4j.*;


import java.util.Properties;
import java.util.StringTokenizer;
import java.io.*;


/**
  * DepoPropertyMgr is a subclass of the DepoProperty class.  It loads in specific property
  * files as required to run in a development and/or servlet environment.
  *
  * @author        Chuck Scott
  * @version       %I%, %G%
  * @since         JDK1.3
  * @see           DepoProperty
  */
public class DepoPropertyMgr extends DepoProperty {

    static Logger logger = Logger.getLogger(DepoPropertyMgr.class.getName());

    public static String fileSeparator = System.getProperty("file.separator");
    private boolean isLoaded = false;

   /**
     * sole constructor.
     * @since                          JDK1.3
     */
   public DepoPropertyMgr() {

      super();
      logger.debug("DepoPropertyMgr constructor, calling load()");
      if (! this.load()) {
         logger.error("DepoPropertyMgr constructor, unable to load properties()");
      } else {
         this.isLoaded = true;
      }
   }

   public boolean isLoaded() {
      return this.isLoaded;
   }


   /**
     * @since                          JDK1.3
     * @return                         boolean
     * @see                            String
     *
     * loads property files in one of two directories:<br>
     * <ol>
     * <li><code>${depo.home}/target/classes</code> if depo.home property is set
     * <li><code>WEB-INF/classes</code></code> if depo.home property is not set
     * </ol>
     * Returns false if any of the property files do not sucessfully load
     *
     */
   private boolean load() {

      // the directory representing DEPO_HOME environment
      String DEPO_HOME = null;
      // the directory containing runtime.properties, etc
      String propertyDir = null;

      boolean load_status = true;

      logger.debug("DepoPropertyMgr.load(),  started");

      // if DEPO_HOME is set, property dir is set relative to dev env
      // if DEPO_HOME is not set, property dir is set in assumed servlet deployment environment 
      DEPO_HOME = this.get("depo.home");
      if (DEPO_HOME != null) {
         propertyDir = DEPO_HOME + this.fileSeparator + "target" + 
                                   this.fileSeparator + "classes";

      } else {
         logger.debug("DepoPropertyMgr.load(),  depo.home is null");

         // check if facility has depoHome set, if not set, set propertyDir
         // to /WEB-INF/classes, otherwise set it to value of depoHome
         String facilityDepoHome = PropertyFacility.getDepoHome();
         if (null == facilityDepoHome) {
            logger.debug("DepoPropertyMgr.load(),  facility depoHome is null, setting propertyDir to /WEB-INF/classes");
            propertyDir = "/WEB-INF/classes";
         } else {
            propertyDir = facilityDepoHome;
         }
      }

      // set the app.documentRoot property from facility (likely set by struts
      // plugin)
      this.set("app.documentRoot", PropertyFacility.getDocumentRoot());

      logger.debug("DepoPropertyMgr.load(),  propertyDir is " + propertyDir);

      // load depo.properties, test.properties
      String runtime_properties = propertyDir + this.fileSeparator + "runtime.properties";
      logger.debug("runtime_properties:\"" + runtime_properties + "\"");
      
      // set load_status to false if any of these files do not successfully load
      load_status = super.load(runtime_properties);

      // if DEPO_HOME  is set, load test.properties, otherwise do not.
/*
 Do not include any test.properties anymore  (cs: 6/23/04)
      if (DEPO_HOME != null) {
         String test_properties = propertyDir + this.fileSeparator + "test.properties";
         load_status &= super.load(test_properties);
      }
 */

      return load_status;
   }

}
