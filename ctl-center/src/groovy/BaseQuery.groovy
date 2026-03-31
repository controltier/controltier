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
 * BaseQuery base for query CommandObject
 * 
 * User: greg
 * Created: Feb 13, 2008 4:18:48 PM
 * $Id$
 */
class BaseQuery {
    int max
    int offset
    String sortBy
    String sortOrder

    static constraints={
        sortOrder(inList:["ascending","descending"])
    }

    /**
     * Set the pagination properties based on another BaseQuery instance
     */
    public void setPagination(BaseQuery query){
        this.max=query.max
        this.offset=query.offset
        this.sortBy=query.sortBy
        this.sortOrder=query.sortOrder
    }
}