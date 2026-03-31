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
 * Template.java
 *
 * Created on December 22, 2003, 2:55 PM
 * $Id: Template.java 7796 2008-02-12 22:15:33Z ahonor $
 */

package com.controltier.commander.types;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.CtlException;

import java.io.File;

import com.controltier.ctl.CtlException;

/**
 * @author greg
 */
public class Template {
    
    /** Holds value of property file. */
    private String file;
    
    /** Holds value of property dir. */
    private String dir;
    
    /** Holds value of property type. */
    private String type;
    
    /** Holds value of property bootstrapfile. */
    private java.io.File bootstrapfile;
    
    /** Creates a new instance of Template */
    public Template() {
    }
    
    /** Getter for property file.
     * @return Value of property file.
     *
     */
    public String getFile() {
        return this.file;
    }
    
    /** Setter for property file.
     * @param file New value of property file.
     *
     */
    public void setFile(String file) {
        this.file = file;
    }
    
    /** Getter for property dir.
     * @return Value of property dir.
     *
     */
    public String getDir() {
        return this.dir;
    }
    
    /** Setter for property dir.
     * @param dir New value of property dir.
     *
     */
    public void setDir(String dir) {
        this.dir = dir;
    }
    
    /** Getter for property type.
     * @return Value of property type.
     *
     */
    public String getType() {
        return this.type;
    }
    
    /** Setter for property type.
     * @param type New value of property type.
     *
     */
    public void setType(String type) {
        this.type = type;
    }
    
    /** Getter for property bootstrapfile.
     * @return Value of property bootstrapfile.
     *
     */
    public java.io.File getBootstrapfile() {
        return this.bootstrapfile;
    }
    
    /** Setter for property bootstrapfile.
     * @param bootstrapfile New value of property bootstrapfile.
     *
     */
    public void setBootstrapfile(java.io.File bootstrapfile) {
        this.bootstrapfile = bootstrapfile;
    }
    
    public void validAttributes() throws CtlException{
        if(this.getDir()==null)
            throw new CtlException("dir required");
        if(this.getFile()==null)
            throw new CtlException("file required");
        if(this.getType()==null)
            throw new CtlException("type required");
        
    }
    
}
