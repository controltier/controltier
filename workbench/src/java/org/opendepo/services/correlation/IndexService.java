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
 * Indexer.java
 * 
 * User: greg
 * Created: Jun 21, 2005 12:57:22 PM
 * $Id: IndexService.java 9981 2010-05-14 16:32:03Z gschueler $
 */
package org.opendepo.services.correlation;


import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.PerFieldAnalyzerWrapper;
import org.apache.lucene.analysis.SimpleAnalyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.Term;
import org.apache.lucene.queryParser.ParseException;
import org.apache.lucene.queryParser.QueryParser;
import org.apache.lucene.search.*;
import org.opendepo.depo.DepoException;
import org.opendepo.services.property.PropertyFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.utils.Mapper;
import com.controltier.shared.reports.Constants;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;


/**
 * IndexService provides an interface to the lucene index of reports.  
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9981 $
 */
public class IndexService {
    public static final Logger log = Logger.getLogger(IndexService.class);

    private static Analyzer analyzer;
    private static Sort sorter = new Sort(Constants.LUC_DATE_FIELD, true);
    private static final String REPORT_INDEX_BASEDIR_PROP = "dav.baseDir";

    static{
        PerFieldAnalyzerWrapper wrap = new PerFieldAnalyzerWrapper(new WhitespaceAnalyzer());
        wrap.addAnalyzer(Constants.LUC_MESSAGE_FIELD, new SimpleAnalyzer());
        analyzer=wrap;
    }


    private static String getIndexFilepath(String project) {
        String path = PropertyFacility.instance().get(REPORT_INDEX_BASEDIR_PROP);
        if (null == path || "".equals(path.trim())) {
            throw new RuntimeException(REPORT_INDEX_BASEDIR_PROP
                                       + " is not set in runtime.properties.  Set this to your webDAV root directory.");
        } else {
            return path+"/"+project+"/reports";
        }
    }

    /**
     * Get a writer for teh index.
     *
     * @return
     *
     * @throws IOException
     */
    public synchronized static IndexWriter getIndexWriter(String project) throws IOException {
        String filepath = getIndexFilepath(project);
        File f = new File(filepath);
        log.debug("retrieving writer for index: " + f.getAbsolutePath());
        return new IndexWriter(filepath, analyzer, !f.exists());
    }
    /**
     * Add a document to the index and write it.
     * @param doc
     * @throws IOException
     */
    public synchronized static void addDocument(Document doc) throws IOException {
        String project = doc.get(Constants.LUC_PROJECT_FIELD);
        try {
            if (!Workbench.projectExists(project)) {
                log.error("Not adding document: the specified project does not exist \"" + project + "\": " + doc);
                return;
            }
        } catch (DepoException e) {
            log.error("Error determining if project exists \"" + project + "\"", e);
            return;
        }
        IndexWriter writer = getIndexWriter(project);

        writer.addDocument(doc, analyzer);
        writer.close();
        boolean touched = true;
    }

    /**
     * List all reports for the project.
     * @param project
     * @param mapper mapper to convert the Document objects in the results to something else
     * @return
     * @throws IOException
     */
    public static Collection list(String project,  Mapper mapper)
        throws IOException {
        return list(project, null, null, mapper);

    }
    /**
     * List all reports for the project between the two dates given, if present.
     * @param project
     * @param start first date of reports to include (or null)
     * @param end last date of reports to include (or null)
     * @param mapper
     * @return
     * @throws IOException
     */
    public static Collection list(String project,Date start, Date end, Mapper mapper)
        throws IOException {
        return list(project, start, end, -1, mapper);
    }

    /**
     * List all reports for the project between the two dates given, if present.
     *
     * @param project
     * @param start   first date of reports to include (or null)
     * @param end     last date of reports to include (or null)
     * @param mapper
     *
     * @return
     *
     * @throws IOException
     */
    public static Collection list(String project, Date start, Date end, int limit, Mapper mapper)
        throws IOException {
        String filepath = getIndexFilepath(project);
        log.debug("Checking index at path: " + filepath);
        File f = new File(filepath);
        if (!f.exists()) {
            return new ArrayList();
        }
        Searcher searcher = new IndexSearcher(filepath);
        ArrayList results = new ArrayList();
        BooleanQuery query = new BooleanQuery();

        //require the given project
        query.add(new TermQuery(new Term(Constants.LUC_PROJECT_FIELD, project)), true, false);

        //query.add(new TermQuery(new Term(Constants.LUC_ITEM_TYPE_FIELD, "object")), true, false);

        //QueryParser.parse(maprefUri, CorrelationDocumentCreator.LUC_MAPREF_FIELD, analyzer);
//        System.out.println("Searching for: " + query.toString());

        Filter resfilter = null;
        if (null != start && null != end) {
            resfilter = new DateFilter(Constants.LUC_DATE_FIELD, start, end);
        } else if (null != start) {
            resfilter = DateFilter.After(Constants.LUC_DATE_FIELD, start);
        } else if (null != end) {
            resfilter = DateFilter.Before(Constants.LUC_DATE_FIELD, end);
        } else {
            resfilter = null;
        }
        Hits hits = searcher.search(query, resfilter, sorter);

        for (int i = 0; i < hits.length() && (limit <= 0 || i < limit); i++) {
            Document doc = hits.doc(i);
            results.add(doc);
        }
        searcher.close();
        if (null != mapper) {
            return mapper.apply(results);
        } else {
            return results;
        }
    }

    /**
     * List all reports for the project between the two dates given, if present.
     *
     * @param params  query parameters
     * @param start   first date of reports to include (or null)
     * @param end     last date of reports to include (or null)
     * @param mapper
     *
     * @return
     *
     * @throws IOException
     */
    public static Collection list(QueryParameters params, Date start, Date end, Mapper mapper)
        throws IOException, ParseException, ReportsQueryException {
        return list(params, start, end, -1, mapper);
    }



    /**
     * List all reports for the project between the two dates given, if present.
     *
     * @param params  query parameters
     * @param start   first date of reports to include (or null)
     * @param end     last date of reports to include (or null)
     * @param mapper
     *
     * @return
     *
     * @throws IOException
     */
    public static Collection list(QueryParameters params, Date start, Date end, int limit, Mapper mapper)
        throws IOException, ParseException, ReportsQueryException {
        validateProject(params.getProject());
        String filepath = getIndexFilepath(params.getProject());
        File f = new File(filepath);
        log.debug("Checking index at path: " + filepath);
        if (!f.exists()) {
            return new ArrayList();
        }
        Searcher searcher = new IndexSearcher(filepath);
        ArrayList results = new ArrayList();
        BooleanQuery query = new BooleanQuery();

        //require the given project
//        query.add(new TermQuery(new Term(Constants.LUC_PROJECT_FIELD, project)), true, false);
        addParameterSearchTerms(query, params);

        //query.add(new TermQuery(new Term(Constants.LUC_ITEM_TYPE_FIELD, "object")), true, false);

        //QueryParser.parse(maprefUri, CorrelationDocumentCreator.LUC_MAPREF_FIELD, analyzer);
        log.debug("Searching for: " + query.toString());

        Filter resfilter = getDateFilter(params,
                                         null != start ? start.getTime() : -1,
                                         null != end ? end.getTime() : -1);

        Sort sorter = getSorter(params);
        Hits hits = searcher.search(query, resfilter, sorter);

        for (int i = 0; i < hits.length() && (limit <= 0 || i < limit); i++) {
            Document doc = hits.doc(i);
            results.add(doc);
        }
        searcher.close();
        if (null != mapper) {
            return mapper.apply(results);
        } else {
            return results;
        }
    }
    /**
     * Search for reports for the given object URIs
     * @param project
     * @param start
     * @param maprefs URIs to search for
     * @param mapper
     * @return
     * @throws IOException
     */
    public static Collection search(String project, Date start, Collection maprefs, Mapper mapper)
        throws IOException, ReportsQueryException {
        return search(project, maprefs, start, null,-1, -1, mapper);
    }
    /**
     * Search for  reports for the given object URIs
     * @param project
     * @param maprefs URIs to search for
     * @param start
     * @param end
     * @param page page number to include, beginning with 0.
     * @param count number of reports to include per page.
     * @param mapper
     * @return the reports matching the criteria, and mapped by the option mapper.  If page or count is &lt; 0, all reports
     * will be returned.
     * @throws IOException
     */
    public static Collection search(String project, Collection maprefs, Date start, Date end, int page, int count, Mapper mapper)
        throws IOException, ReportsQueryException {
        validateProject(project);
        String filepath = getIndexFilepath(project);
        log.debug("Checking index at path: " + filepath);
        File f = new File(filepath);
        if (!f.exists()) {
            return new ArrayList();
        }
        Searcher searcher = new IndexSearcher(filepath);
        ArrayList results = new ArrayList();
        BooleanQuery query = new BooleanQuery();

        BooleanQuery query2 = new BooleanQuery();
        for (Iterator i = maprefs.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            query2.add(new TermQuery(new Term(Constants.LUC_MAPREF_FIELD, uri)), false, false);

        }
        query.add(query2, true, false);
        //require the given project
        query.add(new TermQuery(new Term(Constants.LUC_PROJECT_FIELD, project)), true, false);
        query.add(new TermQuery(new Term(Constants.LUC_ITEM_TYPE_FIELD, "commandExec")), false, true);

            //QueryParser.parse(maprefUri, CorrelationDocumentCreator.LUC_MAPREF_FIELD, analyzer);
//        System.out.println("Searching for: " + query.toString());


        Filter resfilter = null;
        if (null != start && null != end) {
            resfilter = new DateFilter(Constants.LUC_DATE_FIELD, start, end);
        } else if (null != start) {
            resfilter = DateFilter.After(Constants.LUC_DATE_FIELD, start);
        } else if (null != end) {
            resfilter = DateFilter.Before(Constants.LUC_DATE_FIELD, end);
        } else {
            resfilter = null;
        }
        Hits hits = searcher.search(query, resfilter, sorter);
        if(count>0 && page>=0){
            for(int i=page*count;i<count && i<hits.length();i++){
                Document doc = hits.doc(i);
                results.add(doc);
            }
        }else{
            for (int i = 0; i < hits.length(); i++) {
                Document doc = hits.doc(i);
                results.add(doc);
            }
        }
        searcher.close();
        if(null!=mapper){
            return mapper.apply(results);
        }else{
            return results;
        }
    }

    /**
     * Search for  reports for the given object URIs
     *
     * @param project
     * @param maprefs URIs to search for
     * @param start
     * @param end
     * @param page    page number to include, beginning with 0.
     * @param count   number of reports to include per page.
     * @param mapper
     *
     * @return the reports matching the criteria, and mapped by the option mapper.  If page or count is &lt; 0, all
     *         reports will be returned.
     *
     * @throws IOException
     */
    public static Collection searchCommandExec(String project,
                                    Collection maprefs,
                                    Date start,
                                    Date end,
                                    int page,
                                    int count,
                                    Mapper mapper) throws IOException, ReportsQueryException {
        validateProject(project);
        String filepath = getIndexFilepath(project);
        log.debug("Checking index at path: " + filepath);
        File f = new File(filepath);
        if (!f.exists()) {
            return new ArrayList();
        }
        Searcher searcher = new IndexSearcher(filepath);
        ArrayList results = new ArrayList();
        BooleanQuery query = new BooleanQuery();

        BooleanQuery query2 = new BooleanQuery();
        for (Iterator i = maprefs.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            query2.add(new TermQuery(new Term(Constants.LUC_MAPREF_FIELD, uri)), false, false);

        }
        query.add(query2, true, false);
        //require the given project
        query.add(new TermQuery(new Term(Constants.LUC_PROJECT_FIELD, project)), true, false);
        query.add(new TermQuery(new Term(Constants.LUC_ITEM_TYPE_FIELD, "commandExec")), true, false);

        //QueryParser.parse(maprefUri, CorrelationDocumentCreator.LUC_MAPREF_FIELD, analyzer);
//        System.out.println("Searching for: " + query.toString());


        Filter resfilter = null;
        if (null != start && null != end) {
            resfilter = new DateFilter(Constants.LUC_DATE_FIELD, start, end);
        } else if (null != start) {
            resfilter = DateFilter.After(Constants.LUC_DATE_FIELD, start);
        } else if (null != end) {
            resfilter = DateFilter.Before(Constants.LUC_DATE_FIELD, end);
        } else {
            resfilter = null;
        }
        Hits hits = searcher.search(query, resfilter, sorter);
        if (count > 0 && page >= 0) {
            for (int i = page * count; i < count && i < hits.length(); i++) {
                Document doc = hits.doc(i);
                results.add(doc);
            }
        } else {
            for (int i = 0; i < hits.length(); i++) {
                Document doc = hits.doc(i);
                results.add(doc);
            }
        }
        searcher.close();
        if (null != mapper) {
            return mapper.apply(results);
        } else {
            return results;
        }
    }

    private static void validateProject(String project) throws ReportsQueryException {
        if (null == project) {
            throw new ReportsQueryException("project is required");
        }
        try {
            if (!Workbench.projectExists(project)) {
                throw new ReportsQueryException("No such project exists: " + project);
            }
        } catch (DepoException e) {
            throw new ReportsQueryException("Error determining if project exists: " + project, e);
        }
    }

    /**
     * Adds terms to the BooleanQuery based on the parameters input.
     * @param q
     * @param p
     * @throws org.apache.lucene.queryParser.ParseException
     */
    private static void addParameterSearchTerms(BooleanQuery q, QueryParameters p)
        throws org.apache.lucene.queryParser.ParseException {

        //add Project if specified before the "text" parameter gets checked.
        if (notEmpty(p.getProject())) {
            q.add(new TermQuery(new Term(Constants.LUC_PROJECT_FIELD, p.getProject())), true, false);
        }

        //if present, use the "text" parameter to be the full lucene query
        if(notEmpty(p.getText())){
            parseField(q, Constants.LUC_MESSAGE_FIELD, p.getText());
            return;
        }
        //otherwise go through each parameter field.
        
        //keyword indexed fields search for exact values
        if (notEmpty( p.getActionType())) {
            q.add(new TermQuery(new Term(Constants.LUC_ACTION_TYPE_FIELD, p.getActionType())), true, false);
        }
        if (notEmpty(p.getItemType())) {
            q.add(new TermQuery(new Term(Constants.LUC_ITEM_TYPE_FIELD, p.getItemType())), true, false);
        }
        if (notEmpty(p.getCommandName())) {
            q.add(new TermQuery(new Term(Constants.LUC_CMD_NAME_FIELD, p.getCommandName())), true, false);
        }
        if (notEmpty(p.getController())) {
            q.add(new TermQuery(new Term(Constants.LUC_CONTROLLER_FIELD, p.getController())), true, false);
        }
        if (notEmpty(p.getMaprefUri())) {
            q.add(new TermQuery(new Term(Constants.LUC_MAPREF_FIELD, p.getMaprefUri())), true, false);
        }
        //text indexed fields search using textual query
        //parse the following parameters as lucene query strings
        if (notEmpty(p.getAuthor())) {
            parseField(q, Constants.LUC_AUTHOR_FIELD, p.getAuthor());
        }
        if (notEmpty(p.getAction())) {
            parseField(q, Constants.LUC_ACTION_FIELD, p.getAction());
        }
        if (notEmpty(p.getResourceName())) {
            parseField(q, Constants.LUC_ENT_NAME_FIELD, p.getResourceName());
        }
        if (notEmpty(p.getResourceType())) {
            parseField(q, Constants.LUC_ENT_TYPE_FIELD, p.getResourceType());
        }
        if (notEmpty(p.getMessage())) {
            parseField(q, Constants.LUC_MESSAGE_FIELD, p.getMessage());
        }
        if (notEmpty(p.getNodename())) {
            parseField(q, Constants.LUC_NODENAME_FIELD, p.getNodename());
        }
        if (notEmpty(p.getPatternName())) {
            parseField(q, Constants.LUC_PAT_NAME_FIELD, p.getPatternName());
        }
        if (notEmpty(p.getReportId())) {
            parseField(q, Constants.LUC_REPORTID_FIELD, p.getReportId());
        }

    }

    /**
     * Return true if not null and not an empty or whitespace string.
     * @param value
     * @return
     */
    private static boolean notEmpty( String value) {
        return null != value && !"".equals(value.trim());
    }

    /**
     * Parse a field query value and add it as a term to the BooleanQuery.  Uses the custom analyzer, and if the field
     * is the "message" field, then wildcard query terms are lowercased, otherwise not.
     * @param q the BooleanQuery
     * @param field field name
     * @param value query value
     * @throws org.apache.lucene.queryParser.ParseException
     */
    private static void parseField(BooleanQuery q, String field, String value) throws org.apache.lucene.queryParser.ParseException {
        QueryParser qp = new QueryParser(field, analyzer);
        if(!Constants.LUC_MESSAGE_FIELD.equals(field)) {
            qp.setLowercaseWildcardTerms(false);
        }
        q.add(qp.parse(value), true, false);
    }

    /**
     * Return a DateFilter for the parameters specified.  If "date" is present, the filter includes only the matching
     * timestamp.  Otherwise, if "dateStart" or "dateEnd" are present, or both, the DateFilter includes timestamps
     * within the range.
     * @param p
     * @return
     */
    private static Filter getDateFilter(QueryParameters p) {
        return getDateFilter(p, -1, -1);
    }

    /**
     * Return a DateFilter for the parameters specified.  If "date" is present, the filter includes only the matching
     * timestamp.  Otherwise, if "dateStart" or "dateEnd" are present, or both, the DateFilter includes timestamps
     * within the range.  Otherwise, the start and end parameters are used.
     * If no start or end is specified, either via method parameters or the QueryParameters, then null is returned.
     * @param p
     * @param start default start date
     * @param end default end date
     * @return
     */
    private static Filter getDateFilter(QueryParameters p, long start, long end) {
        Filter resfilter = null;
        if(notEmpty(p.getDateStart())){
            start = Long.parseLong(p.getDateStart());

        }
        if(notEmpty(p.getDateEnd())){
            end = Long.parseLong(p.getDateEnd());
        }
        if (notEmpty(p.getDate())) {
            long date = Long.parseLong(p.getDate());
            resfilter = new DateFilter(Constants.LUC_DATE_FIELD, date, date);
        } else if (0 < start || 0 < end) {
            if (0 > start) {
                resfilter = DateFilter.Before(Constants.LUC_DATE_FIELD, end);
            } else if (0 > end) {
                resfilter = DateFilter.After(Constants.LUC_DATE_FIELD, start);
            } else {
                resfilter = new DateFilter(Constants.LUC_DATE_FIELD, start, end);
            }
        }
        return resfilter;
    }

    /**
     * Search for  reports for the given object URIs
     *
     * @param params
     * @param mapper
     *
     * @return the reports matching the criteria, and mapped by the option mapper.  If page or count is &lt; 0, all
     *         reports will be returned.
     *
     * @throws IOException
     */
    public static Collection search(QueryParameters params, Mapper mapper)
        throws IOException, org.apache.lucene.queryParser.ParseException, ReportsQueryException {
        validateProject(params.getProject());
        String filepath = getIndexFilepath(params.getProject());
        log.debug("Checking index at path: " + filepath);
        File f = new File(filepath);
        if (!f.exists()) {
            return new ArrayList();
        }
        Searcher searcher = new IndexSearcher(filepath);
        ArrayList results = new ArrayList();
        BooleanQuery query = new BooleanQuery();


        //go through parameters

        addParameterSearchTerms(query, params);
        if (query.getClauses().length < 2) {
            throw new ReportsQueryException("Not enough query parameters are specified.");
        }


        log.debug("Searching for: " + query.toString());


        Filter resfilter = getDateFilter(params);
        if(null!=resfilter){
            log.debug("resfilter: " + resfilter.toString());
        }

        Sort sorter = getSorter(params);

        Hits hits = searcher.search(query, resfilter, sorter);
        
        log.debug("hits: " + hits.length());
        for (int i = 0; i < hits.length(); i++) {
            Document doc = hits.doc(i);
            results.add(doc);
        }
        searcher.close();
        if (null != mapper) {
            return mapper.apply(results);
        } else {
            return results;
        }
    }

    /**
     * Return a Sort object to sort the results, based on the query parameters.
     * Uses the "sortBy" property of params to specify the field, and the "sortOrder" property to specify the sort
     * direction (ascending or descending).  Defaults to "date" field and "descending" order.
     * @param params
     * @return
     */
    private static Sort getSorter(QueryParameters params) {
        boolean descending=true;
        String field = Constants.LUC_DATE_FIELD;
        String sortby = params.getSortBy();
        String sortorder = params.getSortOrder();
        if(null!=sortby){
            HashSet set = new HashSet(Arrays.asList(QueryParameters.keys));

            //TODO filter only to non-tokenized fields.
            
            if(set.contains(sortby)){
                field=sortby;
            }
        }
        if(null!=sortorder) {
            if("ascending".equalsIgnoreCase(sortorder)){
                descending=false;
            }else if ("descending".equalsIgnoreCase(sortorder)){
                descending=true;
            }
        }

        return new Sort(field, descending);
    }
}
