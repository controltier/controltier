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

package org.opendepo.services.servlet.depo.strutstest.beans;


/**
 * Form class for the test page. This bean contains two properties:
 */

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import javax.servlet.ServletRequest;

public class AutodocForm extends ActionForm {

    private String kb;
    private String target;
    private String constraintPath;
    private String templateUri;
    private String templateType;

    public String getKb() {
        return this.kb;
    }
    public void setKb(String name) {
        this.kb = name;
    }

    public String getTarget() {
        return this.target;
    }
    public void setTarget(String name) {
        this.target = name;
    }

    public String getConstraintPath() {
        return this.constraintPath;
    }

    public void setConstraintPath(String name) {
        this.constraintPath = name;
    }

    public String getTemplateUri() {
       return this.templateUri;
    }
    public void setTemplateUri(String name) {
       this.templateUri = name;
    }

    public String getTemplateType() {
       return this.templateType;
    }
    public void setTemplateType(String name) {
       this.templateType = name;
    }

    public void reset(ActionMapping mapping, ServletRequest request) {
       this.kb = "";
       this.target = "";
       this.constraintPath = "";
       this.templateUri = "";
       this.templateType = "";
    }

/*
    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
    }
 */
}
