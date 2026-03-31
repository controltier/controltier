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
 * QueryImpl.java
 * 
 * User: greg
 * Created: Jun 13, 2005 2:42:14 PM
 * $Id: QueryImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.*;


/**
 * QueryImpl implementation of IQuery
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class QueryImpl implements IQuery{
    private String project;
    private String queryRDF;
    private String queryRDFFormat;
    private String queryResultsFormat;

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getQueryRDF() {
        return queryRDF;
    }

    public void setQueryRDF(String queryRDF) {
        this.queryRDF = queryRDF;
    }

    public String getQueryRDFFormat() {
        return queryRDFFormat;
    }

    public void setQueryRDFFormat(String queryRDFFormat) {
        this.queryRDFFormat = queryRDFFormat;
    }

    public String getQueryResultsFormat() {
        return queryResultsFormat;
    }

    public void setQueryResultsFormat(String queryResultsFormat) {
        this.queryResultsFormat = queryResultsFormat;
    }
}
