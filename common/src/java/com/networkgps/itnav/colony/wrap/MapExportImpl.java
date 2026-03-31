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
 * MapExportImpl.java
 *
 * Created on December 22, 2003, 1:48 PM
 * $Id: MapExportImpl.java 9656 2010-01-09 23:05:58Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;

/**
 * @author greg
 */
public class MapExportImpl implements IMapExport {
    
    /** Holds value of property mapContent. */
    private String mapContent;
    
    /** Holds value of property exportFormat. */
    private String exportFormat;
    
    /** Holds value of property content. */
    private byte[] content;
    
    /** Holds value of property project. */
    private String project;
    
    /** Holds value of property newContent. */
    private byte[] newContent;
  
    
    /** Creates a new instance of MapExportImpl */
    public MapExportImpl() {
    }
    
    /** Getter for property mapContent.
     * @return Value of property mapContent.
     *
     */
    public String getMapContent() {
        return this.mapContent;
    }
    
    /** Setter for property mapContent.
     * @param mapContent New value of property mapContent.
     *
     */
    public void setMapContent(String mapContent) {
        this.mapContent = mapContent;
    }
    
    /** Getter for property exportFormat.
     * @return Value of property exportFormat.
     *
     */
    public String getExportFormat() {
        return this.exportFormat;
    }
    
    /** Setter for property exportFormat.
     * @param exportFormat New value of property exportFormat.
     *
     */
    public void setExportFormat(String exportFormat) {
        this.exportFormat = exportFormat;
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
        .append("exportFormat=").append(getExportFormat())
        .append(", ")
        .append("project=").append(getFrameworkProject())
        .append(", ")
        .append("]")
        ;
        
        return sb.toString();
    }
    

}
