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
* ProjectDocumentGenerator.java
* 
* User: greg
* Created: Sep 16, 2009 10:35:42 AM
* $Id$
*/
package org.opendepo.services.document;

import com.controltier.shared.resources.ResourceXMLConstants;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.DocumentType;
import org.dom4j.Element;
import org.dom4j.tree.DefaultDocumentType;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.InstanceRef;

import java.util.Collection;

/**
 * ProjectDocumentGenerator is a service providing generation of project.xml formatted documents given a set of input
 * options.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class ProjectDocumentGenerator {
    private static Logger logger = Logger.getLogger(ProjectDocumentGenerator.class);

    /**
     * Return the Document for the project.xml representation of the context view, with specified options
     *
     * @param map     the ExtMap
     * @param options document generation options
     *
     * @return the Document for the project.xml representation of the context view, with specified options
     *
     * @throws DepoException if an error occurs
     */
    public static Document getProjectDocument(final ExtMap map, final ProjectDocumentOptions options) throws
            DepoException {

        final Document document = DocumentHelper.createDocument();
        /*
        <!DOCTYPE project PUBLIC
        "-//ControlTier Software Inc.//DTD Project Document 1.0//EN" "project.dtd">
         */
        final DocumentType doctype = new DefaultDocumentType("project",
                ResourceXMLConstants.DTD_PROJECT_DOCUMENT_1_0_EN, "project.dtd");
        document.setDocType(doctype);
        final Element rootElement = document.addElement("project");
        final Instance in = map.getInstance(options);
        in.getKnowledgeMap().createProjectDocumentView(in, options, rootElement);
        return document;
    }

    /**
     * Return the Document for the project.xml representation of the context view, with specified options
     *
     * @param map       the ExtMap
     * @param options   document generation options
     * @param resources collection of resources to include in the generated document
     *
     * @return the Document for the project.xml representation of the context view, with specified options
     *
     * @throws DepoException if an error occurs
     */
    public static Document getProjectDocument(final ExtMap map, final ProjectDocumentOptions options,
                                              final Collection<InstanceRef> resources) throws DepoException {

        final Document document = DocumentHelper.createDocument();
        /*
        <!DOCTYPE project PUBLIC
        "-//ControlTier Software Inc.//DTD Project Document 1.0//EN" "project.dtd">
         */
        final DocumentType doctype = new DefaultDocumentType("project",
            ResourceXMLConstants.DTD_PROJECT_DOCUMENT_1_0_EN, "project.dtd");
        document.setDocType(doctype);
        final Element rootElement = document.addElement("project");
        map.createProjectDocumentView(resources, options, rootElement);
        return document;
    }
}
