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

package org.opendepo.services.property;

import org.opendepo.depo.*;
import org.opendepo.services.AbstractFacility;
import org.opendepo.utils.DepoPath;


import org.apache.log4j.*;

/**
  * A static container for a single instance of the DepoProperyManager
  */
final public class PropertyFacility extends AbstractFacility {

   static Logger logger = Logger.getLogger(PropertyFacility.class.getName());

   // data members set at application startup such as thru struts plugin
   static private String depoHome = null;
   static private String documentRoot = null;
   
   // reference to a possibly alternate factory.
   static private PropertyMgrFactoryFunctor _factory = null;

   // reference to the current instance
   static private DepoPropertyMgr _instance = null;

   // default factory method when an object is needed for creation.
   static private DepoPropertyMgr makeInstance()  {

      return new DepoPropertyMgr();
   }

   static public synchronized void setDepoHome(String depoHome) {
      PropertyFacility.depoHome = DepoPath.trimEndSlash(depoHome);

   }
   static public synchronized String getDepoHome() {
      return PropertyFacility.depoHome; 
   }

   static public synchronized void setDocumentRoot(String documentRoot) {
       PropertyFacility.documentRoot = documentRoot;
   }
   static public synchronized String getDocumentRoot() {
       logger.debug("documentRoot: '"+PropertyFacility.documentRoot+"'");
       return PropertyFacility.documentRoot;
   }
   
   // accessor for the DepoPropertyMgr
   static public synchronized DepoPropertyMgr instance() {

      if (null == _instance) {
          logger.debug("Creating new DepoPropertyMgr instance");
         _instance = (null == _factory) ? makeInstance() : _factory.makeInstance();
      }
      return _instance;
   }


   // sets factory methoed use for create new instances, when factory==null, specifies default method
   static public synchronized void setFactory(PropertyMgrFactoryFunctor factory) {
      _factory = factory;
   }

   // sets current DepoPropertyMgr instance to override default singelton behaviour
   static public synchronized void setInstance(DepoPropertyMgr instance) {
      _instance = instance;
   }
}
