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
 * QueueQuery.java
 * 
 * User: greg
 * Created: Jan 19, 2010 9:23:46 AM
 * $Id$
 */

public class QueueQuery extends ExecQuery{
    String runningFilter

    static constraints = {
        runningFilter(nullable:true,inList:["running","completed","killed","cancelled" /*,"pattern"*/])
    }
}