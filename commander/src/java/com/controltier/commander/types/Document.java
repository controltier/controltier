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
 * Document.java
 *
 * Created on January 6, 2004, 5:14 PM
 * $Id: Document.java 7796 2008-02-12 22:15:33Z ahonor $
 */

package com.controltier.commander.types;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.CtlException;
/**
 * @author greg
 */
public class Document {
    
    /** Holds value of property file. */
    private String file;
    
    /** Holds value of property dir. */
    private String dir;
    
    /** Holds value of property type. */
    private String type;
    
    /** Creates a new instance of Document */
    public Document() {
    }
    
    /** Getter for property name.
     * @return Value of property name.
     *
     */
    public String getFile() {
        return this.file;
    }
    
    /** Setter for property name.
     * @param name New value of property name.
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
    
    public void validDir() throws CtlException{
        if(null==getDir())
            throw new CtlException("Document requires 'dir' attribute");
    }
    
    public void validFile() throws CtlException{
        if(null==getFile())
            throw new CtlException("Document requires 'file' attribute");
    }
    
    public void validType() throws CtlException{
        if(null==getType())
            throw new CtlException("Document requires 'dir' attribute");
    }
    
    public void validAttributes() throws CtlException{
        validDir();
        validFile();
        validType();
    }
}
