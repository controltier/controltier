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
* QueryParameters.java
* 
* User: greg
* Created: Mar 19, 2007 4:49:49 PM
* $Id: QueryParameters.java 9981 2010-05-14 16:32:03Z gschueler $
*/
package org.opendepo.services.correlation;

import com.controltier.shared.reports.Constants;

/**
 * QueryParameters defines the query parameters for the Reports Query API
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9981 $
 */
public interface QueryParameters {
    /**
     * Action performed
     * @return
     */
    public String getAction();

    /**
     * Type of action
     * @return
     */
    public String getActionType();

    /**
     * author name
     * @return
     */
    public String getAuthor();

    /**
     * command name
     * @return
     */
    public String getCommandName();

    /**
     * Controller name
     * @return
     */
    public String getController();

    /**
     * exact date to match
     * @return
     */
    public String getDate();

    /**
     * start date range to match
     * @return
     */
    public String getDateStart();

    /**
     * end date range to match
     * @return
     */
    public String getDateEnd();

    /**
     * name of entity
     * @return
     */
    public String getResourceName();

    /**
     * type name of entity
     * @return
     */
    public String getResourceType();

    /**
     * itemType
     * @return
     */
    public String getItemType();

    /**
     * entity URI
     * @return
     */
    public String getMaprefUri();

    /**
     * report message
     * @return
     */
    public String getMessage();

    /**
     * origin node name
     * @return
     */
    public String getNodename();

    /**
     * pattern name
     * @return
     */
    public String getPatternName();

    /**
     * project name
     * @return
     */
    public String getProject();

    /**
     * ReportId field
     * @return
     */
    public String getReportId();

    /**
     * full lucene textual query
     * @return
     */
    public String getText();

    /**
     * Field name to sort by
     * @return
     */
    public String getSortBy();

    /**
     * sort order: "ascending" or "descending"
     * @return
     */
    public String getSortOrder();

    /**
     * names of all query fields
     */
    public static final String[] keys = new String[]{
        Constants.LUC_ACTION_FIELD,
        Constants.LUC_ACTION_TYPE_FIELD,
        Constants.LUC_AUTHOR_FIELD,
        Constants.LUC_CMD_NAME_FIELD,
        Constants.LUC_CONTROLLER_FIELD,
        Constants.LUC_DATE_FIELD,
        "dateStart",
        "dateEnd",
        Constants.LUC_ENT_NAME_FIELD,
        Constants.LUC_ENT_TYPE_FIELD,
        Constants.LUC_ITEM_TYPE_FIELD,
        Constants.LUC_MAPREF_FIELD,
        Constants.LUC_MESSAGE_FIELD,
        Constants.LUC_NODENAME_FIELD,
        Constants.LUC_PAT_NAME_FIELD,
        Constants.LUC_PROJECT_FIELD,
        Constants.LUC_REPORTID_FIELD,
        "text",
        "sortBy",
        "sortOrder",
    };
}
