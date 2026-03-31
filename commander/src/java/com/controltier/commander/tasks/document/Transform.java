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
 * $Id: Transform.java 9668 2010-01-10 17:19:12Z ahonor $
 *
 */
package com.controltier.commander.tasks.document;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Template;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.DocumentDefImpl;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.types.Context;
import org.apache.log4j.Category;
import org.apache.tools.ant.Project;

import java.io.File;

/**
 * Transform dynamically performs a transformation of some entity in the
 * workbench using a template and context constraints specified.
 * <br>
 * The Transform element may contain a {@link com.controltier.commander.types.Template} element
 * to have the document dynamically generated via that template.  Otherwise, if
 * no Template element is present, the generated document will be the XML view
 * representation for the specified {@link com.controltier.ctl.types.Context} element.
 * <br>
 * The "destdir" and "destfile" attributes specify where the downloaded content
 * should be written to.
 *
 * @ant.task name="transform"
 */
public class Transform extends CommanderTaskBase {

    static Category logger = Category.getInstance(Transform.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/autodoc/Autogen";

    private Template template;
    private Context context;

    /**
     * Holds value of property destdir.
     */
    private String destdir;

    /**
     * Holds value of property destfile.
     */
    private String destfile;


    /**
     * Create a Template instance for Ant.
     */
    public Template createTemplate() throws CtlException {
        if (null != this.template) {
            throw new CtlException("only one template allowed");
        }
        this.template = new Template();
        return this.template;
    }

    /**
     * Create a Context instance for Ant.
     */
    public Context createContext() throws CtlException {
        if (null != this.context) {
            throw new CtlException("only one context allowed");
        }
        this.context = new Context();
        return this.context;
    }

    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if (this.template != null)
            this.template.validAttributes();
        this.context.validAttributes();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        log(toString(), Project.MSG_DEBUG);
        this.validateAttributes();
        
        //create bean to send in request
        
        DocumentDefImpl ddi = new DocumentDefImpl();
        ddi.setAuthor(getLogin());
        ddi.setFrameworkProject(getFrameworkProject());
        if (context.getMaprefUri() != null)
            ddi.setMaprefUri(context.getMaprefUri());
        else {
            ddi.setResourceType(context.getResourceType());
            ddi.setResourceName(context.getResourceName());
        }
        //ddi.setName(document.getFile());
        //ddi.setOutputDir(document.getDir());
        //ddi.setOutputFileType(document.getType());
        ddi.setDirectionConstraint(context.getDirection().getValue());
        ddi.setProximityConstraint(context.getProximity().intValue());
        if (template != null) {
            ddi.setTemplateFileDir(template.getDir());
            ddi.setTemplateFileName(template.getFile());
            ddi.setTemplateFileType(template.getType());
        }

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, ddi);
        if (result != null) {
            log("got bean result: " + result.getClass() + ":\n" + result.toString(), Project.MSG_DEBUG);
            if (result instanceof DocumentDefImpl) {
                DocumentDefImpl gen = (DocumentDefImpl) result;
                if (gen.getContent() != null) {
                    File f = new File(getDestdir(), getDestfile());
                    try {
                        writeFile(f, gen.getContent());
                        setResponse(RESULT_SUCCESS_CODE);
                        log("Transform written to " + f.getAbsolutePath() + ": " + gen.getContent().length + " bytes");
                    } catch (java.io.IOException e) {
                        throw new CtlException("Error writing to file " + f.getAbsolutePath() + ": " + e.getMessage());
                    }
                } else {
                    throw new CtlException("No file content was received. "
                            + getResponseMessage());
                }
            } else
                throw new CtlException("Unexpected result type received from server: " + result.getClass());
        } else {
            throw new CtlException("Server response was empty");
        }
    }

    /**
     * Getter for property destdir.
     *
     * @return Value of property destdir.
     */
    public String getDestdir() {
        return this.destdir;
    }

    /**
     * Setter for property destdir.
     *
     * @param destdir New value of property destdir.
     */
    public void setDestdir(String destdir) {
        this.destdir = destdir;
    }

    /**
     * Getter for property destfile.
     *
     * @return Value of property destfile.
     */
    public String getDestfile() {
        return this.destfile;
    }

    /**
     * Setter for property destfile.
     *
     * @param destfile New value of property destfile.
     */
    public void setDestfile(String destfile) {
        this.destfile = destfile;
    }

    public String toString() {
        final String ctxt = context != null ? context.toString() : "";
        final String tmpl = template != null ? template.toString() : "";
        return "Transform{" +
                "destdir=" + destdir +
                ", destfile=" + destfile +
                ", context=" + ctxt +
                ", template=" + tmpl +
                "}";
    }
}
