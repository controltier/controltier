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
 * ReportQuery.java
 *
 * User: greg
 * Created: Jan 2, 2008 2:25:41 PM
 * $Id$
 */
/**
 * Used as a command object for the reports action, for date conversion from g:datePicker in gsp page
 */
class ReportQuery extends BaseQuery{

    Date startafterFilter
    Date startbeforeFilter
    Date endafterFilter
    Date endbeforeFilter
    boolean dostartafterFilter
    boolean dostartbeforeFilter
    boolean doendafterFilter
    boolean doendbeforeFilter
    String recentFilter

    String jobFilter
    String jobIdFilter
    String nodeFilter
    String titleFilter
    String projFilter
    String cmdFilter
    String objFilter
    String maprefUriFilter
    String typeFilter
    String userFilter
    String messageFilter
    String statFilter
    String reportIdFilter
    String tagsFilter

    public void configureFilter(){
        if(recentFilter){
            Calendar n = GregorianCalendar.getInstance()
            def matcher = recentFilter =~ /^(\d+)([hdwmy])$/
            if(matcher.matches()){
                def i = matcher.group(1).toInteger()
                def ndx
                switch(matcher.group(2)){
                    case 'h':
                        ndx=Calendar.HOUR_OF_DAY
                        break
                    case 'd':
                        ndx=Calendar.DAY_OF_YEAR
                        break
                    case 'w':
                        ndx=Calendar.WEEK_OF_YEAR
                    break
                    case 'm':
                        ndx=Calendar.MONTH
                    break
                    case 'y':
                        ndx=Calendar.YEAR
                    break
                }
                n.add(ndx,-1 * i)
                
                doendafterFilter=true
                endafterFilter=n.getTime()
                
                doendbeforeFilter=false
                dostartafterFilter=false
                dostartbeforeFilter=false
            }else{
                if(!doendbeforeFilter && !dostartafterFilter && !dostartbeforeFilter && !doendafterFilter){
                    recentFilter=null
                }
            }
        }
    }
}