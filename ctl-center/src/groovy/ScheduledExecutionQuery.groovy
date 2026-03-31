/*
 * Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * More information on this software can be found at: http://controltier.org
 *
 */
 
/*
 * ScheduledExecutionQuery.java
 * 
 * User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * Created: Feb 12, 2010 1:02:43 PM
 * $Id$
 */

public class ScheduledExecutionQuery extends BaseQuery{

    String jobFilter
    String projFilter
    String objFilter
    String typeFilter
    String cmdFilter
    String groupPath
    
    String descFilter
    String additionalFilter
//    String nodeFilter //not stored in SE
    String loglevelFilter

//    String userFilter //not used
    String idlist
    String argStringFilter
//
//    Boolean nodeKeepgoingFilter
//    Boolean doNodedispatchFilter
//    Integer nodeThreadcountFilter
    String adhocRemoteStringFilter
    String adhocLocalStringFilter
    String adhocFilepathFilter
    Boolean adhocExecutionFilter

    /**
     * text filters
     */
    public final static TEXT_FILTERS = [
                job:'jobName',
                obj:'name',
                type:'type',
                cmd:'command',
//            user:'user',
                proj:'project',
                desc:'description',
                additional:'extraInfo',
                argString:'argString',
                adhocRemoteString:'adhocRemoteString',
                adhocLocalString:'adhocLocalString',
                adhocFilepath:'adhocFilepath',
            ]
    /**
     * equality filters
     */
    public final static EQ_FILTERS=[
                loglevel:'loglevel',
//            doNodedispatch:'doNodedispatch',
//            nodeThreadcount:'nodeThreadcount',
            ]
    /**
     * Boolean filters
     */
    public final static  BOOL_FILTERS=[
                adhocExecution:'adhocExecution',
            ]
    /**
     * all filters
     */
    public final static  ALL_FILTERS = [ :]
    static{
            ALL_FILTERS.putAll(TEXT_FILTERS)
            ALL_FILTERS.putAll(EQ_FILTERS)
            ALL_FILTERS.putAll(BOOL_FILTERS)
    }


    static constraints={
        
    }


    public String toString(){
        StringBuffer sb = new StringBuffer()
        sb.append("ScheduledExecutionQuery[")
        ALL_FILTERS.each{k,v->
            if(this[k+'Filter']){
                sb.append(k)
                sb.append('Filter: ')
                sb.append("'${this[k+'Filter']}',")
            }
        }
        if(this['groupPath']){
            sb.append('groupPath: ')
            sb.append("'${this['groupPath']}',")
        }
        sb.append("]")
        return sb.toString()
    }
    /**
     * validate filter
     */
    public void configureFilter(){
        if(null!=adhocExecutionFilter && adhocExecutionFilter){
            //eliminate non-adhoc filter items
            objFilter=null
            typeFilter=null
            cmdFilter=null
        }else if(null!=adhocExecutionFilter && !adhocExecutionFilter){
            //eliminate adhoc filter items
            adhocRemoteStringFilter=null
            adhocLocalStringFilter=null
            adhocFilepathFilter=null
        }
    }

}