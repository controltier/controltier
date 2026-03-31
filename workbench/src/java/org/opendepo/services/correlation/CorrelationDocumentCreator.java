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
 * CorrelationDocumentCreator.java
 * 
 * User: greg
 * Created: Jun 21, 2005 1:41:17 PM
 * $Id: CorrelationDocumentCreator.java 9981 2010-05-14 16:32:03Z gschueler $
 */
package org.opendepo.services.correlation;


import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.log4j.spi.LoggingEvent;
import com.controltier.shared.reports.Constants;

import java.util.*;


/**
 * CorrelationDocumentCreator creates Lucene Documents from Log4j LoggingEvent objects
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9981 $
 */
public class CorrelationDocumentCreator implements DocumentCreator{


    public Document createDocument(LoggingEvent event) {
        Date date = new Date();
        Document doc = new Document();

        //keyword fields
        String val = (String) event.getMDC(Constants.MDC_PROJECT_KEY);
        if(val!=null){
            doc.add(Field.Keyword(Constants.LUC_PROJECT_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_MAPREF_KEY);
        if (val != null) {
            doc.add(Field.Keyword(Constants.LUC_MAPREF_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_ACTION_TYPE_KEY);
        if (val != null) {
            doc.add(Field.Keyword(Constants.LUC_ACTION_TYPE_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_ITEM_TYPE_KEY);
        if (val != null) {
            doc.add(Field.Keyword(Constants.LUC_ITEM_TYPE_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_CMD_NAME_KEY);
        if (val != null) {
            doc.add(Field.Keyword(Constants.LUC_CMD_NAME_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_CONTROLLER_KEY);
        if (val != null) {
            doc.add(Field.Keyword(Constants.LUC_CONTROLLER_FIELD, val));
        }
        doc.add(Field.UnIndexed(Constants.LUC_LEVEL_FIELD, event.getLevel().toString()));

        //text fields
        val = (String) event.getMDC(Constants.MDC_ACTION_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_ACTION_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_AUTHOR_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_AUTHOR_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_ENT_TYPE_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_ENT_TYPE_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_ENT_NAME_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_ENT_NAME_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_PAT_NAME_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_PAT_NAME_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_NODENAME_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_NODENAME_FIELD, val));
        }
        val = (String) event.getMDC(Constants.MDC_REPORTID_KEY);
        if (val != null) {
            doc.add(Field.Text(Constants.LUC_REPORTID_FIELD, val));
        }

        if(null!=event.getRenderedMessage()){
            doc.add(Field.Text(Constants.LUC_MESSAGE_FIELD, event.getRenderedMessage()));
        }


        //date fields
        doc.add(Field.Keyword(Constants.LUC_DATE_FIELD, date));
        return doc;
    }
}
