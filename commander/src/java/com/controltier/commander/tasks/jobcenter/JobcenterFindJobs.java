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
* JobcenterFindJobs.java
* 
* User: greg
* Created: Jul 24, 2008 10:05:55 AM
* $Id$
*/
package com.controltier.commander.tasks.jobcenter;

import com.controltier.commander.types.jobs.Filter;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.dispatcher.CentralDispatcherException;
import com.controltier.ctl.dispatcher.IStoredJob;
import com.controltier.ctl.dispatcher.IStoredJobsQuery;
import org.apache.tools.ant.Project;
import org.dom4j.Document;
import org.dom4j.Node;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.*;


/**
 * <p>JobcenterFindJobs searches the available jobs in the Jobcenter web application based on a set of filter
 * parameters.</p>
 * <p> The task is named
 * "jobcenter-find-jobs". </p>
 * <p/>
 * Attributes:
 * <ul>
 * <li>
 * purge - if present, the jobs matched by the query are subsequently deleted.
 * </li>
 * <li>
 * outfile - specify a location to write the found jobs as an xml file formatted in the Jobs XML format.  If the value of this
 * parameter is "-" then the XML content will be printed to the console.
 * </li>
 * <li>
 * idlist - specify a comma separated list of job IDs to match
 * </li>
 * <li>resultProperty - used to set a success/failure project property</li> <li>username
 * - jobcenter username</li> <li>password - jobcenter password</li> <li>jobcenterUrl - Base URL to jobcenter, e.g.
 * "http://manager:8080/jobcenter" </ul>
 *
 * <p>
 * Jobs can be filtered with embedded &lt;{@link com.controltier.commander.types.jobs.Filter Filter} ... /&gt; elements
 * </p>
 * <p>
 * Allowed filter are:
 * </p>
 * <ul>
 * <li>name - Job name</li>
 * <li>group - Job group</li>
 * <li>project - Name of project</li>
 * <li>object - Name of object</li>
 * <li>type - Name of type</li>
 * <li>command - Name of command</li>
 * </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="ctlcenter-find-jobs"
 */
public class JobcenterFindJobs extends JobcenterTaskBase implements IStoredJobsQuery {
    private static final String JS_FIND_ACTION = "/menu/workflows.xml";
    private static final String JS_DELETE_ACTION = "/scheduledExecution/deleteBulk.xml";

    /**
     * Map from {@link com.controltier.commander.types.jobs.Filter} values to correct
     * parameter names for jobcenter app query. 
     *
     */
    private static final HashMap filterParams = new HashMap();
    static {
        filterParams.put("name", "jobFilter");
        filterParams.put("group", "groupPath");
        filterParams.put("project", "projFilter");
        filterParams.put("object", "objFilter");
        filterParams.put("type", "typeFilter");
        filterParams.put("command", "cmdFilter");
        filterParams.put("idlist", "idlist");
    }
    private boolean purge;
    private String xmlFile;
    private File outfile;

    private ArrayList filters = new ArrayList();
    private ArrayList validfilters = new ArrayList();

    public void addFilter(Filter filter) {
        filters.add(filter);
    }

    public boolean isPurge() {
        return purge;
    }

    public void setPurge(boolean purge) {
        this.purge = purge;
    }

    public void validateAttributes() {
        super.validateAttributes();
        for (Iterator i = filters.iterator(); i.hasNext();) {
            Filter filter = (Filter) i.next();
            if(filter.isValid()) {
                validfilters.add(filter);
            }
        }
        if (null != xmlFile && (xmlFile.startsWith("${") || "".equals(xmlFile))) {
            setXmlFile(null);
        }
        if(null!=xmlFile && !"-".equals(xmlFile)) {
            outfile = new File(xmlFile);
        }
        
    }

    private String findFilterValue(String key){
        for (Iterator i = filters.iterator() ; i.hasNext() ;) {
            Filter filter = (Filter) i.next();
            if (filter.isValid() && filter.getName().equals(key)) {
                return filter.getValue();
            }
        }
        return null;
    }
    public String getNameMatch() {
        return findFilterValue("name");
    }

    public String getGroupMatch() {
        return findFilterValue("group");
    }

    public String getIdlist() {
        return findFilterValue("idlist");
    }

    public String getCommand() {
        return findFilterValue("command");
    }

    public String getType() {
        return findFilterValue("type");
    }

    public String getResource() {
        return findFilterValue("object");
    }

    public String getProjectFilter() {
        return findFilterValue("project");
    }

    public void executeTask() throws CtlException {
        validateAttributes();

        getProject().log("Query jobs with filters: " + validfilters, Project.MSG_DEBUG);
        final Collection<IStoredJob> result;
        try {
            result = getFramework().getCentralDispatcherMgr().listStoredJobs(this, null != outfile ? new FileOutputStream(
                outfile) : null);
        } catch (CentralDispatcherException e) {
            final String msg = "Failed request to list the queue: " + e.getMessage();
            throw new CtlException(msg, e);
        } catch (FileNotFoundException e) {
            final String msg = "Failed request to list the queue: " + e.getMessage();
            throw new CtlException(msg, e);
        }
        setResponse(RESULT_SUCCESS_CODE);

        if (null == result) {
            throw new CtlException("List request returned null");
        }
        if (0 == result.size()) {
            setResponse(RESULT_FAILURE_CODE);
            getProject().log("No jobs found matching filters: " + validfilters, Project.MSG_WARN);
            return;
        }
        if (null != outfile) {
            log("Wrote XML to file: " + outfile.getAbsolutePath());
        }

        if (isPurge()) {
            //accrue idlist
            StringBuffer sb = new StringBuffer();
//            List ids = result.selectNodes("/joblist/job/id");
//            for (Iterator i = ids.iterator() ; i.hasNext() ;) {
//                Node node = (Node) i.next();
//                if (sb.length() > 0) {
//                    sb.append(",");
//                }
//                sb.append(node.getStringValue());
//            }
            for (IStoredJob job : result) {
                if(null!=job.getJobId()){
                    if(sb.length()>0) {
                        sb.append(",");
                    }
                    sb.append(job.getJobId());
                }
            }
            //TODO: migrate this functinoality into CentralDisptacher
            HashMap deleteParams = new HashMap();
            deleteParams.put("idlist", sb.toString());
            deleteParams.put("deleteAffirm", "true");
            final Document removeResult = makeJobcenterRequest(JS_DELETE_ACTION, deleteParams, null, "DELETE");

            if (null == removeResult) {
                throw new CtlException("Purge command had no response from server");
            }
            if (!"result".equals(removeResult.getRootElement().getName())) {
                throw new CtlException("Response document had unexpected content: " + removeResult);
            }
            Node node = removeResult.selectSingleNode("@error");
            boolean error = false;
            if (null != node) {
                error = "true".equals(node.getStringValue());
            }
            if (!error) {
                if (null != getResponseMessage()) {
                    getProject().log("Delete succeeded: " + getResponseMessage());
                } else {
                    getProject().log("Delete succeeded");
                }
                List msgs = removeResult.selectNodes("/result/success/message");
                if (msgs.size() > 0) {
                    for (Iterator i = msgs.iterator() ; i.hasNext() ;) {
                        Node msg = (Node) i.next();
                        getProject().log("\t" + msg.getStringValue(), Project.MSG_INFO);
                    }
                }
            } else {
                if (null != getResponseMessage()) {
                    getProject().log("Delete failed: " + getResponseMessage());
                } else {
                    getProject().log("Delete failed");
                }
                List errs = removeResult.selectNodes("/result/error/message");
                if (errs.size() > 0) {
                    for (Iterator i = errs.iterator() ; i.hasNext() ;) {
                        Node msg = (Node) i.next();
                        getProject().log("\t" + msg.getStringValue(), Project.MSG_ERR);
                    }
                }
            }

        }
    }


    public String getXmlFile() {
        return xmlFile;
    }

    public void setXmlFile(String xmlFile) {
        this.xmlFile = xmlFile;
    }

    public File getOutfile() {
        return outfile;
    }

}
