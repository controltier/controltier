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

//
// $Id: SetPar.java 8007 2008-03-29 01:06:19Z gschueler $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.*;
import java.util.List;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.util.LabelValueBean;

import org.opendepo.utils.Mapper;
import org.opendepo.utils.Format;

/**
 * gets directory contents and populates DIRENT_PARS by project's name
 *
 * @author Chuck Scott
 */
public class SetPar extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(SetPar.class.getName());
    
    /**
     *  Find a DataDoc by its document ID
     */
    public Object go() throws Exception {

        String projectName = getImportName();
        if ( null==projectName ) {
            logger.debug("getName() returned null, throwing ParameterException");
            throw new ParameterException("importName not specified");
        }
        List results = new ArrayList();
        
        if (Access.projectExists(projectName)) {
        //   throw new ResourceException("Project " + projectName + 
        //             " already exists, Can't Unarchive onto existing project");
            ProcessResult duplicateResult = new ProcessResultBase(Boolean.TRUE);
            duplicateResult.setName("TARGET_PROJECT_EXISTS");
            duplicateResult.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
            results.add(duplicateResult);
        }

        // just this autodocForm
        ProcessResult thisResultForm = new ProcessResultBase(this);
        thisResultForm.setName("projectForm");
        thisResultForm.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
        //thisResultForm.setSingleForm(true);
        results.add(thisResultForm);
        //
        List archiveDirEnts = Access.getArchiveDirParEnts(projectName);
        if (null == archiveDirEnts) {
           throw new ResourceException("dav store for project " + 
                                       projectName + " does not contain any archived projects");
        }
        final java.util.regex.Pattern p = java.util.regex.Pattern.compile("(\\d{14})");
        List dates = new ArrayList(Mapper.map(
            new Mapper(){
                //create a list of Maps containing "bean"=>lvb, "date"=>Date
                public Object map(Object input){
                    LabelValueBean lvb = (LabelValueBean)input;
                    java.util.Map map = new java.util.HashMap();
                    map.put("bean",lvb);
                    String l = lvb.getValue();
                    java.util.regex.Matcher m = p.matcher(l);
                    if(m.find()){
                        String stamp = m.group();
                        Date d = Format.fromStamp(stamp);
                        map.put("date",d);
                        map.put("dateTimeLabel", Format.shortDateTime(d));
                        map.put("dateLabel", Format.shortDate(d));
                        map.put("timeLabel", Format.shortTime(d));
                    }else{
                        map.put("dateTimeLabel", "(unknown)");
                        map.put("dateLabel", "(unknown)");
                        map.put("timeLabel", "");
                    }
                    return map;
                }
            }, 
            archiveDirEnts
            
        ));
        java.util.Collections.sort(dates, new java.util.Comparator(){
            public int compare(Object a, Object b){
                Map am = (Map)a;
                Map bm = (Map)b;
                Object ao = am.get("date");
                Object bo = bm.get("date");
                if(null !=ao && null != bo){
                    Date ad = (Date)ao;
                    Date bd = (Date)bo;
                    return ((Date)ad).compareTo((Date)bd);
                }else{
                    boolean pa = ao!=null;
                    boolean pb = bo!=null;
                    return (pa && !pb)? 1: (!pa&&pb) ? -1 : 0;
                }
            }
        });
        saveResult("DIRENT_PAR_DATES", dates, results);
        saveResult("DIRENT_PARS", archiveDirEnts, results);
        ProcessResult processResults = new ProcessResultBase(results);
        processResults.setAggregate(true);

        return (Object) processResults;

    }


    private void saveResult(String name, Object items, List results) {
       ProcessResult result = new ProcessResultBase();
       result.setData(items);
       result.setName(name);
       result.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
       results.add(result);
    }


} 
