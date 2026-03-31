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
 * $Id: TransformRemove.java 9668 2010-01-10 17:19:12Z ahonor $
 *
 */
package com.controltier.commander.tasks.document;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Document;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.types.Context;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * TransformRemove removes a Transform definition in Workbench.
 * <p/>
 * Usage:
 * <pre>
 * &lt;transform-delete
 *      project="${resource.project}"
 * resultproperty="rs"
 * comment="something re this update"&gt;
 * &lt;context maprefuri="${resource.mapref-uri}"/&gt;
 * &lt;document file="haha.txt" dir="/${resource.project}/publish" /&gt;
 * &lt;/transform-delete&gt;
 * </pre>
 *
 * To remove all transforms for a certain object, use the removeall attribute, and leave out the document:
 * <pre>
 * &lt;transform-delete
 *      project="${resource.project}"
 *   resultproperty="rs"
 *   comment="something re this update"
 *   removeall="true"
 * &gt;
 *     &lt;context maprefuri="${resource.mapref-uri}"/&gt;
 * &lt;/transform-delete&gt;
 * </pre>
 *
 * @ant.task name="transform-delete"
 */
public class TransformRemove extends CommanderTaskBase {

    static Logger logger = Logger.getLogger(TransformRemove.class.getName());

    /** Server action path for remote action */
    public static final String ITNAV_ACTION_PATH = "/do/autodoc/RemoveDone";

    private Document document;
    private Context context;
    private boolean removeall=false;

    /**
     * Create a Document sub element
     *
     * @return created document
     *
     * @throws com.controltier.ctl.CtlException
     *          if more than one document was added
     */
    public Document createDocument() throws CtlException {
        if (null != this.document) {
            logger.error("only one document allowed");
            throw new CtlException("only one document allowed");
        }
        this.document = new Document();
        return this.document;
    }

    /**
     * Create a Template instance for Ant.
     *
     * @return created Context
     *
     * @throws CtlException if more than one context was added
     */
    public Context createContext() throws CtlException {
        if (null != this.context) {
            logger.error("only one context allowed");
            throw new CtlException("only one context allowed");
        }
        this.context = new Context();
        return this.context;
    }

    /**
     * validate the attributes of this task
     *
     * @throws CtlException if an attribute was not validated
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if(null==document){
            throw new CtlException("transform-delete requires 'document' element, or a true value for 'removeall' attribute.");
        }
        if (null == document.getFile() || "".equals(document.getFile().trim())) {
            throw new CtlException("Document requires 'file' attribute");
        }
        if (null == document.getDir() || "".equals(document.getDir().trim())) {
            throw new CtlException("Document requires 'dir' attribute");
        }

        if (null == context) {
            throw new CtlException("transform-delete requires 'context' element.");
        }
        if (null == context.getMaprefUri() || "".equals(context.getMaprefUri().trim())) {
            throw new CtlException("Context requires 'maprefUri' attribute");
        }
    }

    /**
     * Execute the task 
     */
    public void executeTask() throws CtlException {
        if (isRemoveall()) {
            //configure document to have * for file/dir
            Document doc = new Document();
            doc.setDir("*");
            doc.setFile("*");
            this.document = doc;
        }
        this.validateAttributes();

        //create params to send in request

        final Map queryParams = new HashMap();
        queryParams.put("description", getComment());
        queryParams.put("name", document.getFile());
        queryParams.put("outputFileDir", document.getDir());
        queryParams.put("project", getFrameworkProject());
        queryParams.put("maprefUri", context.getMaprefUri());

        //make request and get result
        final Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, queryParams, null);

        //expect single boolean value in a Wrapper object
        if (result != null && result instanceof Wrapper) {
            final Wrapper data = (Wrapper) result;
            if (data.booleanType() && data.booleanValue()) {
                setResponse(RESULT_SUCCESS_CODE);
                if (null != getResponseMessage()) {
                    logger.info(getResponseMessage());
                } else {
                    logger.info("Transform successfully removed.");
                }
            } else if (data.booleanType() && !data.booleanValue()) {
                setResponse(RESULT_FAILURE_CODE);
                logger.debug("got bean result: " + result.getClass() + ":\n" + result.toString());
            } else {
                throw new CtlException(
                        "Server response was incorrect type: " + result.getClass() + ", result: " + result);
            }
        } else if (result != null && !(result instanceof Wrapper)) {
            throw new CtlException(
                    "Server response was incorrect type: " + result.getClass() + ", result: " + result);

        } else {
            throw new CtlException("Server response was empty");
        }
    }


    public boolean isRemoveall() {
        return removeall;
    }

    public void setRemoveall(boolean removeall) {
        this.removeall = removeall;
    }
}
