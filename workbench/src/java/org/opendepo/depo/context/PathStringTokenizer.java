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
// $Id: PathStringTokenizer.java 9673 2010-01-10 18:09:08Z ahonor $
//

package org.opendepo.depo.context;

import java.util.StringTokenizer;

import org.opendepo.depo.*;

public class PathStringTokenizer extends StringTokenizer {

   private String pathString;
   private PathTokenCollection pathtokenCollection;

   public PathStringTokenizer(String pathString) 
      throws DepoException
   {
      super(pathString, "/");
      this.pathString = pathString;
      this.setPathTokenCollection();
   }
   public PathStringTokenizer(String pathString, String pathDelim) 
      throws DepoException
   {
      super(pathString, pathDelim);
      this.pathString = pathString;
      this.setPathTokenCollection();
   }

   public String getClassByOrder(String orderName) 
   {

      PathToken pathToken = null;

      PathTokenCollection pathtokenCollection = this.getPathTokenCollection();

      while (pathtokenCollection.hasMoreTokens()) {
         pathToken = pathtokenCollection.nextToken();
         if (pathToken.getOrderName().equals(orderName)) {
            return pathToken.getClassName();
         }
      }
      return null;
   }

   public PathTokenCollection getPathTokenCollection() {
      return this.pathtokenCollection;
   }

   private void setPathTokenCollection()
      throws DepoException
   {

      String pathTokenString = null;
      String pathOrderName = null;
      String pathClassName = null;

      PathTokenCollection pathtokenCollection = new PathTokenCollection();

      while (super.hasMoreTokens()) {
          pathTokenString = super.nextToken();
          int indexOfEqual = pathTokenString.indexOf('=');

          if (indexOfEqual < 0) {
             throw new DepoException(DepoErrorCodes.INVALID_RESOURCE_PATH, 0,
                                     "PathString " + this.pathString + " unable to parse " + "missing \"=\"");
          }

          pathOrderName = pathTokenString.substring(0,indexOfEqual);
          pathClassName = pathTokenString.substring(indexOfEqual+1);

          PathToken pathToken = new PathToken(pathOrderName, pathClassName);

          pathtokenCollection.add(pathToken);
      }

      this.pathtokenCollection = pathtokenCollection;

   }
}

