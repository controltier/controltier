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
 * ScheduledExecutionFilter.java
 * 
 * User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * Created: Feb 12, 2010 1:03:43 PM
 * $Id$
 */

public class ScheduledExecutionFilter {
    String name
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
    String argStringFilter
//
//    Boolean nodeKeepgoingFilter
//    Boolean doNodedispatchFilter
//    Integer nodeThreadcountFilter
    String adhocRemoteStringFilter
    String adhocLocalStringFilter
    String adhocFilepathFilter
    Boolean adhocExecutionFilter
    String idlist

    static belongsTo = [user:User]
    static constraints={
        name(blank:false,unique:true)
        adhocExecutionFilter(nullable:true)
    }

    public ScheduledExecutionQuery createQuery(){
        ScheduledExecutionQuery query = new ScheduledExecutionQuery(this.properties.findAll{it.key=~/(.*Filter|groupPath|idlist)$/})
        return query
    }

}