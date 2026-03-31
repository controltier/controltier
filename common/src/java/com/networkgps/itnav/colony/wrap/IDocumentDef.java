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
 * IDocumentDef.java
 *
 * Created on December 22, 2003, 1:41 PM
 * $Id: IDocumentDef.java 9667 2010-01-10 17:14:29Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;

import com.networkgps.itnav.colony.Marshallable;
/**
 *
 * @author  greg
 */
public interface IDocumentDef extends Marshallable{
    
    /** Getter for property project.
     * @return Value of property project.
     *
     */
    public String getFrameworkProject();
    
    /** Setter for property project.
     * @param project New value of property project.
     *
     */
    public void setFrameworkProject(String project);
    
    /** Getter for property maprefUri.
     * @return Value of property maprefUri.
     *
     */
    public String getMaprefUri();
    
    /** Setter for property maprefUri.
     * @param maprefUri New value of property maprefUri.
     *
     */
    public void setMaprefUri(String maprefUri);
    
    /** Getter for property name.
     * @return Value of property name.
     *
     */
    public String getName();
    
    /** Setter for property name.
     * @param name New value of property name.
     *
     */
    public void setName(String name);
    
    /** Getter for property outputDir.
     * @return Value of property outputDir.
     *
     */
    public String getOutputDir();
    
    /** Setter for property outputDir.
     * @param outputDir New value of property outputDir.
     *
     */
    public void setOutputDir(String outputDir);
    
    /** Getter for property proximityConstraint.
     * @return Value of property proximityConstraint.
     *
     */
    public int getProximityConstraint();
    
    /** Setter for property proximityConstraint.
     * @param proximityConstraint New value of property proximityConstraint.
     *
     */
    public void setProximityConstraint(int proximityConstraint);
    
    /** Getter for property directionConstraint.
     * @return Value of property directionConstraint.
     *
     */
    public String getDirectionConstraint();
    
    /** Setter for property directionConstraint.
     * @param directionConstraint New value of property directionConstraint.
     *
     */
    public void setDirectionConstraint(String directionConstraint);
    
    /** Getter for property createDate.
     * @return Value of property createDate.
     *
     */
    public String getCreateDate();
    
    /** Setter for property createDate.
     * @param createDate New value of property createDate.
     *
     */
    public void setCreateDate(String createDate);
    
    /** Getter for property author.
     * @return Value of property author.
     *
     */
    public String getAuthor();
    
    /** Setter for property author.
     * @param author New value of property author.
     *
     */
    public void setAuthor(String author);
    
    /** Getter for property modifyDate.
     * @return Value of property modifyDate.
     *
     */
    public String getModifyDate();
    
    /** Setter for property modifyDate.
     * @param modifyDate New value of property modifyDate.
     *
     */
    public void setModifyDate(String modifyDate);
    
    /** Getter for property isUptodate.
     * @return Value of property isUptodate.
     *
     */
    public boolean isUptodate();
    
    /** Setter for property isUptodate.
     * @param isUptodate New value of property isUptodate.
     *
     */
    public void setUptodate(boolean isUptodate);
    
    /** Getter for property templateFileName.
     * @return Value of property templateFileName.
     *
     */
    public String getTemplateFileName();
    
    /** Setter for property templateFileName.
     * @param templateFileName New value of property templateFileName.
     *
     */
    public void setTemplateFileName(String templateFileName);
    
    /** Getter for property templateFileDir.
     * @return Value of property templateFileDir.
     *
     */
    public String getTemplateFileDir();
    
    /** Setter for property templateFileDir.
     * @param templateFileDir New value of property templateFileDir.
     *
     */
    public void setTemplateFileDir(String templateFileDir);
    
    /** Getter for property outputFileSize.
     * @return Value of property outputFileSize.
     *
     */
    public int getOutputFileSize();
    
    /** Setter for property outputFileSize.
     * @param outputFileSize New value of property outputFileSize.
     *
     */
    public void setOutputFileSize(int outputFileSize);
    
    /** Getter for property templateFileSize.
     * @return Value of property templateFileSize.
     *
     */
    public int getTemplateFileSize();
    
    /** Setter for property templateFileSize.
     * @param templateFileSize New value of property templateFileSize.
     *
     */
    public void setTemplateFileSize(int templateFileSize);
    
    /** Getter for property outputFileType.
     * @return Value of property outputFileType.
     *
     */
    public String getOutputFileType();
    
    /** Setter for property outputFileType.
     * @param outputFileType New value of property outputFileType.
     *
     */
    public void setOutputFileType(String outputFileType);
    
    /** Getter for property templateFileType.
     * @return Value of property templateFileType.
     *
     */
    public String getTemplateFileType();
    
    /** Setter for property templateFileType.
     * @param templateFileType New value of property templateFileType.
     *
     */
    public void setTemplateFileType(String templateFileType);
    
    /** Getter for property resourceVersion.
     * @return Value of property resourceVersion.
     *
     */
    public int getResourceVersion();
    
    /** Setter for property resourceVersion.
     * @param resourceVersion New value of property resourceVersion.
     *
     */
    public void setResourceVersion(int resourceVersion);
    
    /** Getter for property content.
     * @return Value of property content.
     *
     */
    public byte[] getContent();
    
    /** Setter for property content.
     * @param content New value of property content.
     *
     */
    public void setContent(byte[] content);
    
    /** Getter for property newContent.
     * @return Value of property newContent.
     *
     */
    public byte[] getNewContent();
    
    /** Setter for property newContent.
     * @param newContent New value of property newContent.
     *
     */
    public void setNewContent(byte[] newContent);
    
    /** Getter for property comment.
     * @return Value of property comment.
     *
     */
    public String getComment();
    
    /** Setter for property comment.
     * @param comment New value of property comment.
     *
     */
    public void setComment(String comment);
    
    /** Getter for property resourceName.
     * @return Value of property resourceName.
     *
     */
    public String getResourceName();
    
    /** Setter for property resourceName.
     * @param resourceName New value of property resourceName.
     *
     */
    public void setResourceName(String resourceName);
    
    /** Getter for property resourceType.
     * @return Value of property resourceType.
     *
     */
    public String getResourceType();
    
    /** Setter for property resourceType.
     * @param resourceType New value of property resourceType.
     *
     */
    public void setResourceType(String resourceType);
    
}
