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
 * GetQuery.java
 * 
 * User: greg
 * Created: Jun 14, 2005 1:32:31 PM
 * $Id: GetQuery.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.query;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Query;
import com.controltier.ctl.CtlException;
import com.hp.hpl.jena.rdf.model.Model;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.QueryImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Category;
import org.apache.tools.ant.Project;

import java.io.*;
import java.net.URLDecoder;


/**
 * <p>
 * GetQuery commander task builds a query based on embedded {@link Query} type and makes a commander request to
 * workbench to evaluate it. "format" attribute is one of "plain", or "properties". Result will be set as the
 * resultproperty attribute.  When the format is set to "xml", then the "output" attribute is required, and is a location
 * to store the xml output file.
 * </p>
 *
 * <p>A null format or "plain" returns a basic description of the
 * results, without any details. "xml" returns the project.xml format content which is stored in the location specified
 * by the "output" attribute. "properties" returns the property view (java properties),
 * and "query" returns an EntityList object for a Colony API response.</p>
 * <p>
 * The deprecated "viewdoc" format returns the data view XML format.
 * </p>
 *
 * @ant.task name="get-query"
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 */
public class GetQuery extends CommanderTaskBase {


    static final Category logger = Category.getInstance(GetQuery.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/query/ColonyQuery";

    private String format;
    private Query query;
    private static final String RDF_FORMAT = "N3";
    private File output;

    public Query createQuery() {
        if (query != null) {
            logger.error("only one query allowed");
            throw new CtlException("only one query allowed");
        }
        this.query = new Query();
        return this.query;
    }

    /**
     * checks if the required properties/attributes are set
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        query.validate();
        if("xml".equals(getFormat())){
            if(null==getOutput()){
                throw new CtlException("output must be specified when format is 'xml'.");
            }
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();

        Marshallable bean = execQuery();
        if (null != bean ) {
            if(bean instanceof Wrapper && ((Wrapper)bean).stringType()){
                Wrapper entity = (Wrapper) bean;
                try {
                    String decode = URLDecoder.decode(entity.stringValue(), "ISO-8859-1");
                    getProject().setProperty(getResultproperty(), decode);
                } catch (UnsupportedEncodingException e) {
                    throw new CtlException("Unable decode result string: " + e.getMessage(), e);
                }
            } else {
                //TODO: format of "query" would return a EntityList.  this could be stored as a reference
                logger.warn("Result type was not expected: " + bean);
            }
        }else if(null==bean && null!=getOutput() && "xml".equals(getFormat())){
            logger.info("Result content stored in:" + getOutput());
        } else {
            logger.warn("Request failed or response was invalid:" + getResponseMessage());
        }
    }

    /**
     * Executes the query on the server and returns the Marshallable result.
     *
     * @param query     the Query
     * @param project   project name
     * @param format    format of the query results: one of: xml, properties, plain, or query
     * @param serverUrl Colony interface base URL
     *
     * @return
     */
    private  Marshallable execQuery()  {
        QueryImpl q = new QueryImpl();
        q.setProject(getFrameworkProject());
        q.setQueryResultsFormat(getFormat());

        if (query.getRestrictions().size() > 0) {
            Model mod = Util.makeModel(query);
            StringWriter sw = new StringWriter();
            logger.debug("writing model");
            mod.write(sw, RDF_FORMAT);
            sw.flush();
            q.setQueryRDF(sw.getBuffer().toString());
            q.setQueryRDFFormat(RDF_FORMAT);

        } else if (null != query.getQueryString()) {
            q.setQueryRDF(query.getQueryString());
            q.setQueryRDFFormat("ctierQueryString");
        } else {
            throw new CtlException("Query had no textual query string or restriction elements");
        }

        if(null!=getOutput() && "xml".equals(getFormat())) {
            try {
                makeCommanderRequestForFile(ITNAV_ACTION_PATH, null, q, new FileOutputStream( getOutput()), "text/xml");
            } catch (FileNotFoundException e) {
                throw new CtlException("Error storing file: " + e.getMessage(), e);
            }
            return null;
        }else{
            Marshallable bean = CommanderTaskBase.makeCommanderRequest(getServerUrl(), ITNAV_ACTION_PATH, null, q,
                getProject());
            return bean;
        }
    }
    /**
     * Executes the query on the server and returns the Marshallable result.
     * @param query the Query
     * @param project project name
     * @param format format of the query results: one of: xml, properties, plain, or query
     * @param serverUrl Colony interface base URL
     * @return
     */
    public static Marshallable execQuery(Query query, String project, String format, String serverUrl, Project antproject){
        QueryImpl q = new QueryImpl();
        q.setProject(project);
        q.setQueryResultsFormat(format);

        if(query.getRestrictions().size()>0){
            Model mod = Util.makeModel(query);
            StringWriter sw = new StringWriter();
            logger.debug("writing model");
            mod.write(sw, RDF_FORMAT);
            sw.flush();
            q.setQueryRDF(sw.getBuffer().toString());
            q.setQueryRDFFormat(RDF_FORMAT);

        }else if(null!=query.getQueryString()){
            q.setQueryRDF(query.getQueryString());
            q.setQueryRDFFormat("ctierQueryString");
        }else{
            throw new CtlException("Query had no textual query string or restriction elements");
        }


        Marshallable bean = CommanderTaskBase.makeCommanderRequest(serverUrl, ITNAV_ACTION_PATH, null, q, antproject);
        return bean;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public File getOutput() {
        return output;
    }

    public void setOutput(File output) {
        this.output = output;
    }
}
