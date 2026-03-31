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

package org.opendepo.depo.storedresource;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;

import org.apache.log4j.*;
import java.net.URL;
import java.net.MalformedURLException;
 

public class DAVCollection extends StoredCollection {

   static Logger logger = Logger.getLogger(DAVCollection.class.getName());


   public DAVCollection(String colUri) throws DepoException {
      super("DAVResource");
      this.validateUri(colUri);
      this.setName(colUri);
   }

   public DAVCollection() {
      super("DAVResource");
   }

   private void validateUri(String uri) throws DepoException {
      try {
         URL url = new URL(uri);
      } catch (MalformedURLException e) {
         throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
      }
   }


}

