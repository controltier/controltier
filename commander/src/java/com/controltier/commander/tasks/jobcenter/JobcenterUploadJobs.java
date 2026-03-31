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
 * ImportPar.java
 * 
 * User: greg
 * Created: Aug 2, 2005 3:33:23 PM
 * $Id: JobcenterUploadJobs.java 9843 2010-03-30 02:27:29Z gschueler $
 */
package com.controltier.commander.tasks.jobcenter;


import com.controltier.commander.services.CentralDispatcherFailureResponseException;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.dispatcher.CentralDispatcherException;
import com.controltier.ctl.dispatcher.ILoadJobsRequest;
import com.controltier.ctl.dispatcher.IStoredJobLoadResult;
import com.controltier.ctl.dispatcher.StoredJobsRequestDuplicateOption;
import org.apache.log4j.Logger;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.types.EnumeratedAttribute;
import org.dom4j.Document;
import org.dom4j.Node;

import java.io.File;
import java.util.*;


/**
 * JobcenterUploadJobs uploads a jobs XML file to Jobcenter to be imported <p> The task is named
 * "jobcenter-upload-jobs". </p>
 * <p/>
 * Attributes: <ul> <li>jobsXmlFile - the path to the jobs.xml file</li> <li>dupeOption - one of "update","create", or
 * "skip" (default "update").</li> <li>resultProperty - used to set a success/failure project property</li> <li>username
 * - jobcenter username</li> <li>password - jobcenter password</li> <li>jobcenterUrl - Base URL to jobcenter, e.g.
 * "http://manager:8080/jobcenter" </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9843 $
 * @ant.task name="ctlcenter-upload-jobs"
 */
public class JobcenterUploadJobs extends JobcenterTaskBase implements ILoadJobsRequest {
    private static final String JC_ACTION_PATH = "/scheduledExecution/upload";
    private static final Logger logger = Logger.getLogger(JobcenterUploadJobs.class);

    private File jobsXmlFile;
    private String dupeOption;

    /**
     * Return dupeOption value
     *
     * @return dupeOption value
     */
    public String getDupeOption() {
        return dupeOption;
    }

    /**
     * set dupeOption attribute value
     *
     * @param dupeOption enumerated attribute value
     */
    public void setDupeOption(final DuplicateOption dupeOption) {
        this.dupeOption = dupeOption.getValue();
    }

    public StoredJobsRequestDuplicateOption getDuplicateOption() {
        if ("skip".equals(getDupeOption())) {
            return StoredJobsRequestDuplicateOption.skip;
        }
        if ("create".equals(getDupeOption())) {
            return StoredJobsRequestDuplicateOption.create;
        }
        return StoredJobsRequestDuplicateOption.update;
    }

    /**
     * enumeration of property fields
     */
    public static class DuplicateOption extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{
                "update",
                "skip",
                "create"
            };
        }
    }

    public void validateAttributes() {
        super.validateAttributes();
        if (null == getJobsXmlFile()) {
            throw new CtlException("jobsXmlFile attribute cannot be null");
        }
        if (!getJobsXmlFile().exists()) {
            throw new CtlException("jobsXmlFile attribute must point to a valid file");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        Collection<IStoredJobLoadResult> result;
        if (jobsXmlFile.length() > Integer.MAX_VALUE) {
            throw new CtlException("file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }
        try {
            result = getFramework().getCentralDispatcherMgr().loadJobs(this, jobsXmlFile);
        } catch (CentralDispatcherFailureResponseException e) {
            //failure exception indicates request succeeded, but server reported an request error
            final String msg = "Failed request to upload jobs: " + e.getMessage();
            setResponse(RESULT_FAILURE_CODE);
            return;
        } catch (CentralDispatcherException e) {
            final String msg = "Failed request to upload jobs: " + e.getMessage();
            setResponse(RESULT_FAILURE_CODE);
            throw new CtlException(msg, e);
        }
        setResponse(RESULT_SUCCESS_CODE);
        if (null == result) {
            throw new CtlException("List request returned null");
        }
        log("Total Jobs Uploaded: " + result.size() + " jobs");
        final ArrayList<IStoredJobLoadResult> failed = new ArrayList<IStoredJobLoadResult>();
        final ArrayList<IStoredJobLoadResult> skipped = new ArrayList<IStoredJobLoadResult>();
        final ArrayList<IStoredJobLoadResult> succeeded = new ArrayList<IStoredJobLoadResult>();
        for (final IStoredJobLoadResult item : result) {
            if (!item.isSuccessful()) {
                failed.add(item);
            } else if (item.isSkippedJob()) {
                skipped.add(item);
            } else {
                succeeded.add(item);
            }
        }
        //list failed jobs
        if (failed.size() > 0) {
            log("Failed to add " + failed.size() + "  Jobs:");
            for (final IStoredJobLoadResult item : failed) {
                logStoredJobItem(item);
                log("Reason: " + item.getMessage());
            }
        }
        //list skipped jobs
        if (skipped.size() > 0) {
            log("Skipped " + skipped.size() + "  Jobs:");
            for (final IStoredJobLoadResult item : skipped) {
                logStoredJobItem(item);
            }
        }
        //list successful jobs
        if (succeeded.size() > 0) {
            log("Succeeded creating/updating " + succeeded.size() + "  Jobs:");
            for (final IStoredJobLoadResult item : succeeded) {
                logStoredJobItem(item);
            }
        }


    }

    private void logStoredJobItem(IStoredJobLoadResult item) {
        getProject().log("\t" + item.getIndex() + ": " + item.getName() + (null != item.getJobId() ? " [" + item
            .getJobId() + "] <" + item.getUrl() + ">" : "")
                         + (null != item.getMessage() ? " : " + item.getMessage() : ""));
    }

    // The method executing the task, implemented in concrete class
    public void executeTaskX() throws CtlException {
        validateAttributes();

        if (jobsXmlFile.length() > Integer.MAX_VALUE) {
            throw new CtlException("file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }

        if (null == getDupeOption()) {
            dupeOption = "update";
        }
        final HashMap params = new HashMap();
        params.put("dupeOption", getDupeOption());
        params.put("xmlreq", "true");

        /*
         * Send the request bean and the file as a multipart request.
         */
        final Document result = makeJobcenterRequest(JC_ACTION_PATH, params, jobsXmlFile);
        if (null != getResponseMessage()) {
            logger.info("Response: " + getResponseMessage());
        }
        if (null == result) {
            throw new CtlException("Server response was empty");
        }

        if (!"result".equals(result.getRootElement().getName())) {
            throw new CtlException("Response document had unexpected content: " + result);
        }
        boolean isError =false;
        if(null!=result.selectSingleNode("/result/@error")) {
            isError = "true".equals(result.selectSingleNode("/result/@error").getStringValue());
        }
        if(isError) {
            if(null!=getResponseMessage()){
                getProject().log("Error performing request: " + getResponseMessage(), Project.MSG_ERR);
            }else{
                getProject().log("Error performing request.", Project.MSG_ERR);
            }

            List errs = result.selectNodes("/result/error/message");
            if(null!=errs){
                for (Iterator i = errs.iterator(); i.hasNext();) {
                    Node node = (Node) i.next();
                    getProject().log("\t" + node.getStringValue(), Project.MSG_ERR);
                }
            }
            setResponse(RESULT_FAILURE_CODE);
            return;
        }

        setResponse(RESULT_SUCCESS_CODE);
        final int succeeded;
        final int failed;
        final int skipped;
        Node node = result.selectSingleNode("/result/succeeded/@count");
        if (null != node) {
            succeeded = Integer.parseInt(node.getStringValue());
        } else {
            succeeded = -1;
        }
        node = result.selectSingleNode("/result/failed/@count");
        if (null != node) {
            failed = Integer.parseInt(node.getStringValue());
        } else {
            failed = -1;
        }
        node = result.selectSingleNode("/result/skipped/@count");
        if (null != node) {
            skipped = Integer.parseInt(node.getStringValue());
        } else {
            skipped = -1;
        }
        if (succeeded > 0) {
            getProject().log("Succeeded creating/updating " + succeeded + " Jobs:");
            final List nodes = result.selectNodes("/result/succeeded/job");
            for (Iterator i = nodes.iterator(); i.hasNext();) {
                final Node node1 = (Node) i.next();
                final String index = node1.selectSingleNode("@index").getStringValue();
                final String id = node1.selectSingleNode("id").getStringValue();
                final String name = node1.selectSingleNode("name").getStringValue();
                final String url = node1.selectSingleNode("url").getStringValue();
                getProject().log("\t" + index + ": " + name + " [" + id + "] <" + url + ">");
            }
        }
        if (failed > 0) {
            getProject().log("Failed to add " + failed + " Jobs:");
            final List nodes = result.selectNodes("/result/failed/job");
            for (Iterator i = nodes.iterator(); i.hasNext();) {
                final Node node1 = (Node) i.next();
                final String index = node1.selectSingleNode("@index").getStringValue();
                final String id = null != node1.selectSingleNode("id") ? node1.selectSingleNode("id")
                    .getStringValue()
                                  : null;
                final String name = node1.selectSingleNode("name").getStringValue();
                final String url = null != node1.selectSingleNode("id") ? node1.selectSingleNode("url")
                    .getStringValue()
                                   : null;
                final String error = null != node1.selectSingleNode("error") ? node1.selectSingleNode("error")
                    .getStringValue() : null;
                getProject().log("\t" + index + ": " + name + (null != id ? " [" + id + "] <" + url + ">" : "")
                                 + (null != error ? " : " + error : ""));
            }
        }
        if (skipped > 0) {
            getProject().log("Skipped " + skipped + " Jobs:");
            final List nodes = result.selectNodes("/result/skipped/job");
            for (Iterator i = nodes.iterator(); i.hasNext();) {
                final Node node1 = (Node) i.next();
                final String index = node1.selectSingleNode("@index").getStringValue();
                final String id = null != node1.selectSingleNode("id") ? node1.selectSingleNode("id")
                    .getStringValue()
                                  : null;
                final String name = node1.selectSingleNode("name").getStringValue();
                final String url = null != node1.selectSingleNode("url") ? node1.selectSingleNode("url")
                    .getStringValue()
                                   : null;
                final String error = null != node1.selectSingleNode("error") ? node1.selectSingleNode("error")
                    .getStringValue() : null;
                getProject().log("\t" + index + ": " + name + (null != id ? " [" + id + "] <" + url + ">" : "")
                                 + (null != error ? " : " + error : ""));
            }
        }

    }

    /**
     * Get jobsXmlFile value
     *
     * @return jobsXmlFile value
     */
    public File getJobsXmlFile() {
        return jobsXmlFile;
    }

    /**
     * set jobsXmlFile attribute
     *
     * @param jobsXmlFile file to use
     */
    public void setJobsXmlFile(final File jobsXmlFile) {
        this.jobsXmlFile = jobsXmlFile;
    }

}