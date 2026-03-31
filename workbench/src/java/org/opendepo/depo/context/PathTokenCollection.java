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
// $Id: PathTokenCollection.java 8009 2008-03-31 21:19:40Z gschueler $
//

package org.opendepo.depo.context;


import org.opendepo.depo.context.PathToken;
import java.util.Vector;

import org.apache.log4j.*;

public class PathTokenCollection {

   static Logger logger = Logger.getLogger(PathTokenCollection.class.getName());

   private Vector pathTokenVector;
   int index;

   public PathTokenCollection()
   {
      this.pathTokenVector = new Vector();
      this.index = 0;
   }

   public void reset() {
      this.index = 0;
   }

   public int getIndex() {
      return this.index;
   }

   /** 
     * return pathToken at specific index
     */
   PathToken tokenAt(int index) {

      if (this.pathTokenVector.isEmpty()) {

         logger.debug("PathTokenCollection.tokenAt(), empty returning null");

         return null;
      }
      if (index < this.pathTokenVector.size()) {

         logger.debug("PathTokenCollection.tokenAt(), returning aPathToken");

         return (PathToken)this.pathTokenVector.elementAt(index);
      }
      logger.debug("PathTokenCollection.tokenAt(), index out of range");
      return null;
   }

   public void add(PathToken pathToken) {
      this.pathTokenVector.add(this.pathTokenVector.size(), pathToken);
   }


   public int countTokens() {
      return this.pathTokenVector.size();
   }

   public boolean hasMoreTokens() {
      if (this.pathTokenVector.isEmpty()) {
         return false;
      }
       return this.index < this.pathTokenVector.size();
   }

   public PathToken nextToken()
   {

      logger.debug("PathTokenCollection.nextToken(), index is " + this.index);

      if (this.pathTokenVector.isEmpty()) {

         logger.debug("PathTokenCollection.nextToken(), empty returning null");

         return null;
      }
      if (this.index < (this.pathTokenVector.size())) {

         logger.debug("PathTokenCollection.nextToken(), returning aPathToken");

         PathToken pt = (PathToken)this.pathTokenVector.elementAt(this.index);
         this.index++;
         return pt;
      } 

      logger.debug("PathTokenCollection.nextToken(), no more tokens");

      return null;
   }

   public PathToken getTokenByClass(String className) {

      return this.getTokenByID("class", className);
   }
   public PathToken getTokenByOrder(String orderName) {

      return this.getTokenByID("order", orderName);
   }

   private PathToken getTokenByID(String ID, String value) {

      for (int i=0; i < this.pathTokenVector.size(); i++) {
         PathToken pathToken = (PathToken)this.pathTokenVector.elementAt(i);
         if (ID.equals("order")) {
            if (pathToken.getOrderName().equals(value)) {
               return pathToken;
            }
         }
         else {
            if (pathToken.getClassName().equals(value)) {
               return pathToken;
            }
         }
      }
      return (PathToken)null;

   }

   /**
     * Determined whether two PathTokenCollection's are equal
     * This is a test between two collections on whether they are equivalent
     * in an isomorphic sense.  The size of this PathTokenCollection must be
     * the same as the cmpPathTokenCollection.  If they are the same size
     * each PathToken from this PathTokenCollection will be compared to each PathToken
     * from the cmpPathTokenCollection and if there isn't a duplicate, a false return
     * statement occurs.  If there is a duplicate for each PathToken in this PathTokenCollection
     * found in cmpPathTokenCollection, a true return statement occurs.
     */
   public boolean equals(PathTokenCollection cmpPathTokenCollection) {

      // get respective sizes for Collections
      int thisSize = this.pathTokenVector.size();
      int cmpSize = cmpPathTokenCollection.countTokens();

      // if they aren't same size, can't be equiv.
      if (thisSize != cmpSize) {
         return false;
      } 


      for (int i=0; i < thisSize; i++) {
      
         PathToken pt1 = (PathToken)this.pathTokenVector.elementAt(i);
         String pt1OrderName = pt1.getOrderName();
         String pt1ClassName = pt1.getClassName();

         // assume there isn't a match for each token in this PathTokenCollection
         boolean tokenMatch = false;

         // loop thru each Token in cmpPathTokenCollection
         for (int j=0; j < cmpSize; j++) {

            // determine if pt1 is equiv to pt2
            // respective order/class's must be identical
            PathToken pt2 = cmpPathTokenCollection.tokenAt(j);
            String pt2OrderName = pt2.getOrderName();
            String pt2ClassName = pt2.getClassName();
            if (pt1OrderName.equals(pt2OrderName) && pt1ClassName.equals(pt2ClassName)) {
               // set match to true and go to next token in this PathTokenCollection
               tokenMatch = true;
               break;
            }
         } 
         // fall thru case means there was no match, so we quit and return false
         if(! tokenMatch) {
            return false;
         }
            
      }

      // we found matches for each token, therefore they are equal
      return true;
   }
}
