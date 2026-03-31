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
 * CorrelationAppender.java
 * 
 * User: greg
 * Created: Jun 21, 2005 12:54:11 PM
 * $Id: LuceneAppender.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.correlation;


import org.apache.log4j.jdbc.JDBCAppender;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.log4j.spi.ErrorCode;
import org.apache.log4j.AppenderSkeleton;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexWriter;

import java.util.*;
import java.sql.SQLException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.io.IOException;


/**
 * CorrelationAppender uses a {@link DocumentCreator} instance to convert Log4j LoggingEvents into
 * Lucene Documents, then it adds those documents to the index via {@link IndexService#addDocument(org.apache.lucene.document.Document)}.
 *
 * The specific class of DocumentCreator used can be defined with the "DocumentCreatorClass" parameter
 * in the Log4j configuration.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class LuceneAppender extends AppenderSkeleton{
    private String documentCreatorClass="org.opendepo.services.correlation.CorrelationDocumentCreator";
    private DocumentCreator creator;
    protected void append(LoggingEvent event) {
        DocumentCreator c = getCreator();
        if(null!=c){
            Document doc = c.createDocument(event);
            try {
                IndexService.addDocument(doc);
            } catch (IOException e) {
                errorHandler.error("Error indexing document", e, ErrorCode.WRITE_FAILURE);
            }

        }
    }

    public void activateOptions() {
        super.activateOptions();
        if (null == getDocumentCreatorClass()) {
            errorHandler.error("documentCreatorClass param was not set");
        }
        try {
            Class c = Class.forName(getDocumentCreatorClass());
            Constructor cons = c.getConstructor(new Class[0]);
            Object o = cons.newInstance(new Object[0]);
            if(o instanceof DocumentCreator){
                creator = (DocumentCreator) o;
            }else{
                errorHandler.error("documentCreatorClass class is not a DocumentCreator");
            }
        } catch (ClassNotFoundException e) {
            errorHandler.error("documentCreatorClass class not found", e, ErrorCode.GENERIC_FAILURE);
        } catch (NoSuchMethodException e) {
            errorHandler.error("documentCreatorClass class could not be instantiated", e, ErrorCode.GENERIC_FAILURE);
        } catch (IllegalAccessException e) {
            errorHandler.error("documentCreatorClass class could not be instantiated", e, ErrorCode.GENERIC_FAILURE);
        } catch (InvocationTargetException e) {
            errorHandler.error("documentCreatorClass class could not be instantiated", e, ErrorCode.GENERIC_FAILURE);
        } catch (InstantiationException e) {
            errorHandler.error("documentCreatorClass class could not be instantiated", e, ErrorCode.GENERIC_FAILURE);
        }
    }

    private DocumentCreator getCreator(){
        return creator;
    }
    public boolean requiresLayout() {
        return false;
    }

    public void close() {
        closed=true;
    }

    public String getDocumentCreatorClass() {
        return documentCreatorClass;
    }

    public void setDocumentCreatorClass(String documentCreatorClass) {
        this.documentCreatorClass = documentCreatorClass;
    }
}
