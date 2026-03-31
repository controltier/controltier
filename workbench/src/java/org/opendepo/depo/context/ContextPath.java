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
// $Id: ContextPath.java 9673 2010-01-10 18:09:08Z ahonor $
//

package org.opendepo.depo.context;

import org.opendepo.depo.*;

/**
  * ContextPath describes a managed entity target within an ontology with optional constraints placed upon this target.
  * This object can then get passed from client facilities such as ViewerFacility, ExpandFacility to mediator 
  * facilities such as ContextFacility, TemplateFacility. 
  *
  * @author        Chuck Scott
  * @version       %I%, %G%
  @ @since         JDK1.3
  */
public class ContextPath 
{

   // the knowledge based path and PathToken
   private String kbPathString;
   private PathToken kbPathToken;

   // the target path and PathToken 
   private String targetPathString;
   private PathToken targetPathToken;

   // the constraint path and PathTokenCollection
   private String constraintPathString;
   private PathTokenCollection constraintPathTokenCollection;

   // maprefUri to the instance in the map
   private String maprefUri = null;
   public String getMaprefUri() {return this.maprefUri;}
   public void setMaprefUri(String uriString) {this.maprefUri = uriString;}

   // direction constraint
   private String directionConstraint = DepoConstants.INTERNAL;
   public String getDirectionConstraint() {return this.directionConstraint;}
   public void setDirectionConstraint(String direction) {this.directionConstraint = direction;}

   
   // proximity constraint
   private int proximityConstraint = 1;
   public int getProximityConstraint() {return this.proximityConstraint;}
   public void setProximityConstraint(int direction) {this.proximityConstraint = direction;}
   
   
   /**
     * constructor. 
     *
     * @param kbPathString             a String describing the the ontology knowledge base, 
     *                                 currently keyed by the domain name.
     * @param targetPathString         a String describing the target
     * @param constraintPathString     a String describing the constraints applied
     * @see                            String
     * @since                          JDK1.3
     * <p>
     *    <b>kbPathString</b> is of form /domain=<code>domainName</code><br>
     *    <b>targetPathString</b> is of form <code>/orderName=className</code><br>
     *    <b>constraintPathString</b> is of form [<code>/orderName1=className1/orderName2=className2/.../</code>]instance=<code>instanceName</code><br>
     */
   public ContextPath(String kbPathString, String targetPathString, String constraintPathString)
      throws DepoException {

      this.setKBPathString(kbPathString);
      this.setKBPathToken();

      // targetPathString, check for validity, set, then build Collection
      this.setTargetPathString(targetPathString);
      this.setTargetPathToken();

      // constraintPathString, check for validity, set, then build Collection
      this.setConstraintPathString(constraintPathString);
      this.setConstraintPathTokenCollection();
   }

   /**
     * constructor. 
     *
     * @param kbPathString             a String describing the the ontology knowledge base, 
     *                                 currently keyed by the domain name.
     * @param targetPathString         a String describing the target
     * @see                            String
     * @since                          JDK1.3
     * <p>
     *    <b>kbPathString</b> is of form /domain=<code>domainName</code><br>
     *    <b>targetPathString</b> is of form <code>/orderName=className</code><br>
     */
   public ContextPath(String kbPathString, String targetPathString)
      throws DepoException {

      this.setKBPathString(kbPathString);
      this.setKBPathToken();

      // targetPathString, check for validity, set, then build Collection
      this.setTargetPathString(targetPathString);
      this.setTargetPathToken();

      this.setConstraintPathString((String)null);
      this.setConstraintPathTokenCollection();
   }


   /**
     * Setter for kbPathString datamember 
     */
   private void setKBPathString(String kbPathString) {

      this.kbPathString = kbPathString;
   }

   /**
     * Setter for kbPathToken datamember
     * From kbPathString create a PathToken 
     * and sets the kbPathToken datamember, if more than 1 token exists, exception thrown
     * @throws DepoException. Sets code DepoErrorCodes.INVALID_RESOURCE_PATH invalid token.
     */
   private void setKBPathToken() throws DepoException {

      PathStringTokenizer pathStringTokens = new PathStringTokenizer(this.kbPathString);
      PathTokenCollection pathTokenCollection = pathStringTokens.getPathTokenCollection();

      PathToken pathToken = null;
      if (pathTokenCollection.countTokens() > 1) {
         throw new DepoException(DepoErrorCodes.INVALID_RESOURCE_PATH, 0,
                                 "kbPathString " + this.kbPathString + 
                             " can contain only  one key/value pair");
      }
      this.kbPathToken = pathTokenCollection.nextToken();
   }

   /**
     * Setter for targetPathString datamember 
     */
   private void setTargetPathString(String targetPathString)  {

      this.targetPathString = targetPathString;
   }

   /**
     * Setter for targetPathToken datamember
     * From targetPathString create a PathToken
     * and set the targetPathToken datamember, if more than one token exists, throw exception
     * @throws DepoException. Sets DepoErrorCodes.INVALID_RESOURCE_PATH if token invalid
     */
   private void setTargetPathToken() throws DepoException {

      PathStringTokenizer pathStringTokens = new PathStringTokenizer(this.targetPathString);

      PathTokenCollection pathTokenCollection = pathStringTokens.getPathTokenCollection();

      PathToken targetPathToken = null;

      if (pathTokenCollection.countTokens() > 1) {
         throw new DepoException(DepoErrorCodes.INVALID_RESOURCE_PATH, 0,
                                 "targetPathString " + this.targetPathString + 
                             " can contain only  one key/value pair");
      }
      this.targetPathToken = pathTokenCollection.nextToken();
   }

   /**
     * Setter for constraintPathString datamember 
     */
   private void setConstraintPathString(String constraintPathString) {

         this.constraintPathString = constraintPathString;
   }

   /**
     * Setter for constraintPathTokenCollection datamember
     * From constraintPathString create a PathTokenCollection of path constraints
     * and set the constraintPathTokenCollection datamember
     */
   private void setConstraintPathTokenCollection() throws DepoException {

      if (this.constraintPathString == null) {
         this.constraintPathTokenCollection = (PathTokenCollection)null;
      } else {
         // create tokenizer for the constraintPathString
         PathStringTokenizer pathStringTokens = new PathStringTokenizer(this.getConstraintPathString());
         // create a collection from the tokenizer
         // set datamember
         this.constraintPathTokenCollection = pathStringTokens.getPathTokenCollection();
      }
   }

   /**
     * Returns the kbPathToken constructed from the kbPathString
     *
     * @return                        PathToken
     * @see                           PathToken
     * @since                         JDK1.3
     */
   public PathToken getKBPathToken() {
      return this.kbPathToken;
   }

   /**
     * Returns the TargetPathToken constructed from the targetPathString
     *
     * @return                        PathToken
     * @see                           PathToken
     * @since                         JDK1.3
     */
   public PathToken getTargetPathToken() {
      return this.targetPathToken;
   }

   /**
     * Returns the ConstraintPathTokenCollection constructed from the constraintPathString 
     *
     * @return                        PathTokenCollection
     * @see                           PathTokenCollection
     * @since                         JDK1.3
     */
   public PathTokenCollection getConstraintPathTokenCollection() {
      return this.constraintPathTokenCollection;
   }

   /**
     * Returns the kbPathString 
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String getKBPathString() {
      return this.kbPathString;
   }

   /**
     * Returns the targetPathString 
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String getTargetPathString() {
      return this.targetPathString;
   }

   /**
     * Returns the constraintPathString 
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String getConstraintPathString() {
      return this.constraintPathString;
   }

   /**
     * Return the knowledge base key from the kbPathString
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupKBKey() {
      return this.kbPathToken.getClassName();
   }

   /**
     * Return the orderName in the targetPathString
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupTargetOrderName() {
      return this.targetPathToken.getOrderName();
   }

   /**
     * Return the className in the targetPathString
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupTargetClassName() {
      return this.targetPathToken.getClassName();
   }

   /**
     * Attempt to find an instance=* key/value pair in constraintPathString and return value for 
     * instance.
     *
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupConstraintInstanceName() {

      if (this.constraintPathTokenCollection == null) {
         return null;
      }

      PathTokenCollection cptCol = this.constraintPathTokenCollection;

      PathToken pathToken = cptCol.getTokenByOrder("Instance");

      if (pathToken == null) {
         return null;
      }

      return pathToken.getClassName();
   }

   /**
     * Looks up and returns a PathToken from the constaintPathString matching supplied orderName 
     *
     * @param  orderName              a String matching a PathToken's order 
     * @return                        PathToken
     * @see                           PathToken
     * @since                         JDK1.3
     */
   public PathToken lookupConstraintPathTokenByOrder(String orderName) {

      if (this.constraintPathTokenCollection == null) {
         return null;
      }

      PathTokenCollection cptCol = this.constraintPathTokenCollection;

      return cptCol.getTokenByOrder(orderName);
   }

   /**
     * Looks up and returns a PathToken from the constaintPathString matching supplied className
     *
     * @param  className              a String matching a PathToken's class
     * @return                        PathToken
     * @see                           PathToken
     * @since                         JDK1.3
     */
   public PathToken lookupConstraintPathTokenByClass(String className) {

      if (this.constraintPathTokenCollection == null) {
         return null;
      }

      PathTokenCollection cptCol = this.constraintPathTokenCollection;

      return cptCol.getTokenByClass(className);
   }

   /**
     * Looks up and returns the className from the constaintPathString matching supplied orderName
     *
     * @param  orderName              a String matching a PathToken's class
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupConstraintPathClassByOrder(String orderName) {

      if (this.constraintPathTokenCollection == null) {
         return null;
      }

      PathTokenCollection cptCol = this.constraintPathTokenCollection;

      PathToken cpt = cptCol.getTokenByOrder(orderName);
      return cpt.getClassName();
   }

   /**
     * Looks up and returns the orderName from the constaintPathString matching supplied className 
     *
     * @param  className              a String matching a PathToken's class
     * @return                        String
     * @see                           String
     * @since                         JDK1.3
     */
   public String lookupConstraintPathOrderByClass(String className) {

      if (this.constraintPathTokenCollection == null) {
         return null;
      }

      PathTokenCollection cptCol = this.constraintPathTokenCollection;

      PathToken cpt = cptCol.getTokenByClass(className);
      return cpt.getOrderName();
   }

   /**
    * Returns a string representation of the ContextPath
    * @return 		String
    */
   public String toString() {
       return getKBPathString()+", "+getTargetPathString()+", "+getConstraintPathString();
   }

}
