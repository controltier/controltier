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
 * DocumentDefImpl.java
 *
 * Created on December 22, 2003, 1:48 PM
 * $Id: DocumentDefImpl.java 9667 2010-01-10 17:14:29Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;

/**
 * @author greg
 */
public class DocumentDefImpl implements IDocumentDef {
    
    /** Holds value of property name. */
    private String name;
    
    /** Holds value of property author. */
    private String author;
    
    /** Holds value of property content. */
    private byte[] content;
    
    /** Holds value of property createDate. */
    private String createDate;
    
    /** Holds value of property project. */
    private String project;
    
    /** Holds value of property directionConstraint. */
    private String directionConstraint;
    
    /** Holds value of property resourceVersion. */
    private int resourceVersion;
    
    /** Holds value of property isUptodate. */
    private boolean uptodate;
    
    /** Holds value of property maprefUri. */
    private String maprefUri;
    
    /** Holds value of property modifyDate. */
    private String modifyDate;
    
    /** Holds value of property outputDir. */
    private String outputDir;
    
    /** Holds value of property outputFileSize. */
    private int outputFileSize;
    
    /** Holds value of property outputFileType. */
    private String outputFileType;
    
    /** Holds value of property proximityConstraint. */
    private int proximityConstraint;
    
    /** Holds value of property templateFileDir. */
    private String templateFileDir;
    
    /** Holds value of property templateFileName. */
    private String templateFileName;
    
    /** Holds value of property templateFileSize. */
    private int templateFileSize;
    
    /** Holds value of property templateFileType. */
    private String templateFileType;
    
    /** Holds value of property newContent. */
    private byte[] newContent;
    
    /** Holds value of property comment. */
    private String comment;
    
    /** Holds value of property resourceName. */
    private String resourceName;
    
    /** Holds value of property resourceType. */
    private String resourceType;
    
    /** Creates a new instance of DocumentDefImpl */
    public DocumentDefImpl() {
    }
    
    /** Getter for property name.
     * @return Value of property name.
     *
     */
    public String getName() {
        return this.name;
    }
    
    /** Setter for property name.
     * @param name New value of property name.
     *
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /** Getter for property author.
     * @return Value of property author.
     *
     */
    public String getAuthor() {
        return this.author;
    }
    
    /** Setter for property author.
     * @param author New value of property author.
     *
     */
    public void setAuthor(String author) {
        this.author = author;
    }
    
    /** Getter for property content.
     * @return Value of property content.
     *
     */
    public byte[] getContent() {
        return this.content;
    }
    
    /** Setter for property content.
     * @param content New value of property content.
     *
     */
    public void setContent(byte[] content) {
        this.content = content;
    }
    
    /** Getter for property createDate.
     * @return Value of property createDate.
     *
     */
    public String getCreateDate() {
        return this.createDate;
    }
    
    /** Setter for property createDate.
     * @param createDate New value of property createDate.
     *
     */
    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }
    
    /** Getter for property project.
     * @return Value of property project.
     *
     */
    public String getFrameworkProject() {
        return this.project;
    }
    
    /** Setter for property project.
     * @param project New value of property project.
     *
     */
    public void setFrameworkProject(String project) {
        this.project = project;
    }
    
    /** Getter for property directionConstraint.
     * @return Value of property directionConstraint.
     *
     */
    public String getDirectionConstraint() {
        return this.directionConstraint;
    }
    
    /** Setter for property directionConstraint.
     * @param directionConstraint New value of property directionConstraint.
     *
     */
    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint = directionConstraint;
    }
    
    /** Getter for property resourceVersion.
     * @return Value of property resourceVersion.
     *
     */
    public int getResourceVersion() {
        return this.resourceVersion;
    }
    
    /** Setter for property resourceVersion.
     * @param resourceVersion New value of property resourceVersion.
     *
     */
    public void setResourceVersion(int resourceVersion) {
        this.resourceVersion = resourceVersion;
    }
    
    /** Getter for property isUptodate.
     * @return Value of property isUptodate.
     *
     */
    public boolean isUptodate() {
        return this.uptodate;
    }
    
    /** Setter for property isUptodate.
     * @param isUptodate New value of property isUptodate.
     *
     */
    public void setUptodate(boolean uptodate) {
        this.uptodate = uptodate;
    }
    
    /** Getter for property maprefUri.
     * @return Value of property maprefUri.
     *
     */
    public String getMaprefUri() {
        return this.maprefUri;
    }
    
    /** Setter for property maprefUri.
     * @param maprefUri New value of property maprefUri.
     *
     */
    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }
    
    /** Getter for property modifyDate.
     * @return Value of property modifyDate.
     *
     */
    public String getModifyDate() {
        return this.modifyDate;
    }
    
    /** Setter for property modifyDate.
     * @param modifyDate New value of property modifyDate.
     *
     */
    public void setModifyDate(String modifyDate) {
        this.modifyDate = modifyDate;
    }
    
    /** Getter for property outputDir.
     * @return Value of property outputDir.
     *
     */
    public String getOutputDir() {
        return this.outputDir;
    }
    
    /** Setter for property outputDir.
     * @param outputDir New value of property outputDir.
     *
     */
    public void setOutputDir(String outputDir) {
        this.outputDir = outputDir;
    }
    
    /** Getter for property outputFileSize.
     * @return Value of property outputFileSize.
     *
     */
    public int getOutputFileSize() {
        return this.outputFileSize;
    }
    
    /** Setter for property outputFileSize.
     * @param outputFileSize New value of property outputFileSize.
     *
     */
    public void setOutputFileSize(int outputFileSize) {
        this.outputFileSize = outputFileSize;
    }
    
    /** Getter for property outputFileType.
     * @return Value of property outputFileType.
     *
     */
    public String getOutputFileType() {
        return this.outputFileType;
    }
    
    /** Setter for property outputFileType.
     * @param outputFileType New value of property outputFileType.
     *
     */
    public void setOutputFileType(String outputFileType) {
        this.outputFileType = outputFileType;
    }
    
    /** Getter for property proximityConstraint.
     * @return Value of property proximityConstraint.
     *
     */
    public int getProximityConstraint() {
        return this.proximityConstraint;
    }
    
    /** Setter for property proximityConstraint.
     * @param proximityConstraint New value of property proximityConstraint.
     *
     */
    public void setProximityConstraint(int proximityConstraint) {
        this.proximityConstraint = proximityConstraint;
    }
    
    /** Getter for property templateFileDir.
     * @return Value of property templateFileDir.
     *
     */
    public String getTemplateFileDir() {
        return this.templateFileDir;
    }
    
    /** Setter for property templateFileDir.
     * @param templateFileDir New value of property templateFileDir.
     *
     */
    public void setTemplateFileDir(String templateFileDir) {
        this.templateFileDir = templateFileDir;
    }
    
    /** Getter for property templateFileName.
     * @return Value of property templateFileName.
     *
     */
    public String getTemplateFileName() {
        return this.templateFileName;
    }
    
    /** Setter for property templateFileName.
     * @param templateFileName New value of property templateFileName.
     *
     */
    public void setTemplateFileName(String templateFileName) {
        this.templateFileName = templateFileName;
    }
    
    /** Getter for property templateFileSize.
     * @return Value of property templateFileSize.
     *
     */
    public int getTemplateFileSize() {
        return this.templateFileSize;
    }
    
    /** Setter for property templateFileSize.
     * @param templateFileSize New value of property templateFileSize.
     *
     */
    public void setTemplateFileSize(int templateFileSize) {
        this.templateFileSize = templateFileSize;
    }
    
    /** Getter for property templateFileType.
     * @return Value of property templateFileType.
     *
     */
    public String getTemplateFileType() {
        return this.templateFileType;
    }
    
    /** Setter for property templateFileType.
     * @param templateFileType New value of property templateFileType.
     *
     */
    public void setTemplateFileType(String templateFileType) {
        this.templateFileType = templateFileType;
    }
    
    /** Getter for property newContent.
     * @return Value of property newContent.
     *
     *
     */
    public byte[] getNewContent() {
        return this.newContent;
    }
    
    /** Setter for property newContent.
     * @param newContent New value of property newContent.
     *
     *
     */
    public void setNewContent(byte[] newContent) {
        this.newContent = newContent;
    }
    
    public String toString(){
        StringBuffer sb = new StringBuffer();
        sb.append(getClass().getName())
        .append("[")
        .append("author=").append(getAuthor())
        .append(", ")
        .append("createDate=").append(getCreateDate())
        .append(", ")
        .append("project=").append(getFrameworkProject())
        .append(", ")
        .append("directionConstraint=").append(getDirectionConstraint())
        .append(", ")
        .append("resourceVersion=").append(new Integer(getResourceVersion()).toString())
        .append(", ")
        .append("maprefUri=").append(getMaprefUri())
        .append(", ")
        .append("modifyDate=").append(getModifyDate())
        .append(", ")
        .append("name=").append(getName())
        .append(", ")
        .append("outputDir=").append(getOutputDir())
        .append(", ")
        .append("outputFileSize=").append(new Integer(getOutputFileSize()).toString())
        .append(", ")
        .append("outputFileType=").append(getOutputFileType())
        .append(", ")
        .append("proximityConstraint=").append(new Integer(getProximityConstraint()).toString())
        .append(", ")
        .append("templateFileDir=").append(getTemplateFileDir())
        .append(", ")
        .append("templateFileName=").append(getTemplateFileName())
        .append(", ")
        .append("templateFileSize=").append(new Integer(getTemplateFileSize()).toString())
        .append(", ")
        .append("templateFileType=").append(getTemplateFileType())
        .append("]")
        ;
        
        return sb.toString();
    }
    
    /** Getter for property comment.
     * @return Value of property comment.
     *
     */
    public String getComment() {
        return this.comment;
    }
    
    /** Setter for property comment.
     * @param comment New value of property comment.
     *
     */
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    /** Getter for property resourceName.
     * @return Value of property resourceName.
     *
     */
    public String getResourceName() {
        return this.resourceName;
    }
    
    /** Setter for property resourceName.
     * @param resourceName New value of property resourceName.
     *
     */
    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }
    
    /** Getter for property resourceType.
     * @return Value of property resourceType.
     *
     */
    public String getResourceType() {
        return this.resourceType;
    }
    
    /** Setter for property resourceType.
     * @param resourceType New value of property resourceType.
     *
     */
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
}
