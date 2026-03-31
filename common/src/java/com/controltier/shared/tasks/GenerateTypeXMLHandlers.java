/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* GenerateTypeXMLHandlers.java
* 
* User: greg
* Created: Feb 4, 2008 3:11:48 PM
* $Id$
*/
package com.controltier.shared.tasks;

import org.apache.tools.ant.Task;
import org.apache.tools.ant.BuildException;
import org.apache.log4j.Logger;
import org.dom4j.io.SAXReader;
import org.dom4j.Document;
import org.dom4j.DocumentException;

import java.io.File;

import com.controltier.shared.convert.TypeXMLHandlerGenerator;
import com.controltier.shared.convert.TypeXMLProcessorException;
import com.controltier.shared.convert.TypeXMLHandlerGeneratorException;


/**
 * GenerateTypeXMLHandlers is a utility task to generate the command handlers for commands found in a type.xml
 * definition file.  The handlers are placed under a "commands" directory in the same location as the type.xml file.
 * Example execution:
 * <p/>
 * &lt;generatetypexmlhandlers typeXml="${dir}/type.xml" /&gt;
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class GenerateTypeXMLHandlers extends Task {
    /**
     * logger
     */
    public static Logger logger = Logger.getLogger(GenerateTypeXMLHandlers.class.getName());
    private File typeXml;

    /**
     * Validate input
     *
     * @throws BuildException if input is invalid
     */
    public void validate() throws BuildException {
        if (null == typeXml) {
            throw new BuildException("typeXml attribute is required");
        }
        if (!typeXml.exists() || !typeXml.isFile()) {
            throw new BuildException("typeXml file does not exist or is not a file: " + typeXml);
        }
    }

    public void execute() throws BuildException {
        validate();
        final File outdir = new File(typeXml.getParentFile(), "commands");
        if (!outdir.exists()) {
            outdir.mkdirs();
        }

        try {
            final SAXReader reader = new SAXReader();
            final Document doc = reader.read(getTypeXml());
            final TypeXMLHandlerGenerator xmlUtility = new TypeXMLHandlerGenerator(outdir);
            logger.info("generating handlers for document: " + getTypeXml());
            xmlUtility.generateHandlers(doc);
        } catch (DocumentException e) {
            throw new BuildException("Unable to parse xml document. Cause: " + e.getCause().getMessage(), e);
        } catch (TypeXMLHandlerGeneratorException e) {
            throw new BuildException("Unable to generate handlers from type XML. Cause: " + e.getCause().getMessage(), e);
        }
    }

    /**
     * Getter for typeXml property
     *
     * @return typeXml file
     */
    public File getTypeXml() {
        return typeXml;
    }

    /**
     * Setter for typeXml property
     *
     * @param typeXml file to set
     */
    public void setTypeXml(final File typeXml) {
        this.typeXml = typeXml;
    }
}
