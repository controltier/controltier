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
 * IMapExport.java
 *
 * Created on December 22, 2003, 1:41 PM
 * $Id: IMapExport.java 9656 2010-01-09 23:05:58Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;

import com.networkgps.itnav.colony.Marshallable;
/**
 *
 * @author  greg
 */
public interface IMapExport extends Marshallable{
    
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
    
    /** Getter for property exportFormat.
     * @return Value of property exportFormat.
     *
     */
    public String getExportFormat();
    
    /** Setter for property exportFormat.
     * @param exportFormat New value of property exportFormat.
     *
     */
    public void setExportFormat(String exportFormat);
    
    /** Getter for property mapContent.
     * @return Value of property mapContent.
     *
     */
    public String getMapContent();
    
    /** Setter for property mapContent.
     * @param mapContent New value of property mapContent.
     *
     */
    public void setMapContent(String mapContent);
    
 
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
    

}
