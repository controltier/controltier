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

package org.opendepo.services.expansion;

import java.util.Vector;

import org.apache.log4j.Logger;


/**
  * This is a collection of tokens from a parsed text file which preserves order of that file
  */

public class ExpansionTokenCollection {

   static Logger logger = Logger.getLogger(ExpansionTokenCollection.class.getName());



   /**
     * expansionTokenVector datamember containing a list of ExpansionTokens
     */
   private Vector expansionTokenVector;


   /**
     * Constructor just initiates a vector
     */
   public ExpansionTokenCollection() {

      this.expansionTokenVector = new Vector();
   }

   /**
     * add an ExpansionToken to end of this collection
     */
   public void add(ExpansionToken expansionToken) {

      logger.debug("ExpansionTokenCollection.add(), adding expansionToken");
      this.expansionTokenVector.add(this.expansionTokenVector.size(), 
                                   expansionToken);
      logger.debug("ExpansionTokenCollection.add(), adding expansionToken DONE");
   }

   /**
     * inserts a ExpansionToken to specified index of this collection.
     */
   public void insert(int index, ExpansionToken expansionToken) {
      logger.debug("ExpansionTokenCollection.insert(), inserting expansionToken into index " + index);
      this.expansionTokenVector.add(index, expansionToken);
   }

   /**
     * return number of tokens this collection has
     */
   public int countTokens() 
   { 
      return this.expansionTokenVector.size();
   }

   /**
     * boolean to inquire if any tokens left to process
     */
   public boolean hasMoreTokens() 
   {
       return !this.expansionTokenVector.isEmpty();
   }

   /**
     * get the next ExpansionToken
     */
   public ExpansionToken nextToken() 
   { 

      // if empty, return null
      if (this.expansionTokenVector.isEmpty()) {
         return null;
      }
      // create a temporary ExpansionToken object storing 1st token in vector
      // then remove, then return
      ExpansionToken saveToken = (ExpansionToken)this.expansionTokenVector.firstElement();
      this.expansionTokenVector.remove(0);
      return saveToken;
   }

   public String getContentsAsString() {
      StringBuffer sb = new StringBuffer();
      while (this.hasMoreTokens()) {
         ExpansionToken expTok = this.nextToken();
         String tokenString = expTok.getTokenString();
         sb.append(tokenString);
      }

      return sb.toString();
   }
}
