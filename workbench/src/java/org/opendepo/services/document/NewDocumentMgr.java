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
// $Id: NewDocumentMgr.java 9673 2010-01-10 18:09:08Z ahonor $
//

package org.opendepo.services.document;


import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.storedresource.StoredCollection;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.services.AbstractFacility;
import org.opendepo.services.context.ContextView;
import org.opendepo.services.context.ContextViewHelper;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.expansion.AntFilterExpansionProcess;
import org.opendepo.services.expansion.ExpansionFacility;
import org.opendepo.services.expansion.ExpansionProcess;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.version.VersionFacility;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;


/**
 * NewDocumentMgr is the management object for Transforms and Documents. NewDocumentMgr supercedes DocumentMgr.
 *
 * @author Alex Honor
 * @version %I%, %G%
 * @since JDK1.3
 */
public class NewDocumentMgr extends AbstractFacility {

    // the log4j logging object
    static Logger logger = Logger.getLogger(NewDocumentMgr.class.getName());


    /**
     * No args constructor
     */
    public NewDocumentMgr() {

    }


    /**
     * Remove a Transform from the knowledge map.
     *
     * @param project   name of the project
     * @param file      full path of the file
     * @param maprefUri URI of the target
     *
     * @throws DepoException
     */
    public void removeTransform(String project, String file, String maprefUri)
            throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        map.deleteXform(Utility.xformRef(maprefUri, file));

    }

    /**
     * Remove all Transforms for an object
     *
     * @param project   name of the project
     * @param maprefUri URI of the target
     *
     * @throws DepoException if an error occurs
     */
    public void removeAllTransforms(final String project, final String maprefUri)
            throws DepoException {
        final ExtMap map = MetadataFacility.instance().getProject(project);
        final InstanceRef target = Utility.instanceRef(maprefUri);
        map.deleteAllXforms(target);
    }

    /**
     * List all Transforms defined for the project
     *
     * @param project the name of the Project
     *
     * @return a Collection of Xform instances
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public java.util.Collection listDocuments(String project)
            throws DepoException {

        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.getAllXforms();
    }

    /**
	 * Find all Transforms for instances with the given class name.
	 * @param project the project name
	 * @param resourceType name of the class
	 * @return a collection of Xform instances
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
	 */
    public java.util.Collection findByClass(String project, String resourceType) throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.getXforms(Utility.clsRef(resourceType));
    }

    /**
	 * Find all Transforms for instances with the given class name and object name.
	 * @param project the project name
	 * @param resourceType name of the class
	 * @param objectName the name of the object
	 * @return a collection of Xform instances
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
	 */
    public java.util.Collection findByClassAndObject(String project, String resourceType, String objectName)
            throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        java.util.Collection ic = map.getInstances(resourceType, objectName);
        ArrayList al = new ArrayList();
        for (Iterator i = ic.iterator(); i.hasNext();) {
            Instance in = (Instance) i.next();
            al.addAll(map.getXforms(in));
        }
        return al;
    }


    /**
	 * Find all Transforms which have an author which matches a regular expression.
	 * @param project the project name
	 * @param authorName a regular expression to match for the author
	 * @return a collection of Xform instances
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
	 */
    public java.util.Collection findByAuthor(String project, String authorName) throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.findXformsByAuthor(authorName);
    }

    /**
	 * Find all Transforms which have a name which matches a regular expression.
	 * @param project the project name
	 * @param name a regular expression to match for the file name
	 * @return a collection of Xform instances
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
	 */
    public java.util.Collection findByName(String project, String name) throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.findXformsByName(name);
    }

    /**
     * Retrieve an Xform definition
     *
     * @param project   name of the project
     * @param file      the full output file path
     * @param maprefUri the URI of the target
     *
     * @return the Xform representation
     *
     * @throws DepoException
     */
    public Xform getXform(String project, String file, String maprefUri)
            throws DepoException {

        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.getXform(Utility.docFromFullpath(file), Utility.instanceRef(maprefUri));
    }

    /**
     * Retrieve all Transforms for a given target.
     *
     * @param project   name of the project
     * @param maprefUri the URI of the target
     *
     * @return A Collection of Xform instances
     *
     * @throws DepoException
     */
    public java.util.Collection getXforms(String project, String maprefUri)
            throws DepoException {

        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.getXforms(Utility.instanceRef(maprefUri));
    }

    /**
     * Regenerates the output for the Transform, using the latest target instance and template file.
     * @param project name of the project
     * @param file path of the output file
     * @param maprefUri URI of the target instance
     * @return the updated Xform definition
     * @throws DepoException
     */
    public Xform refreshXform(String project, String file, String maprefUri) throws DepoException {

        ExtMap map = MetadataFacility.instance().getProject(project);
        map.beginWriteXform();
        boolean commit = false;
        try {
            Xform x = map.getXform(Utility.docFromFullpath(file), Utility.instanceRef(maprefUri));
            //String xmlString = getViewRepresentationXML(x);


            String templatePath = Utility.fullpathFromDoc(x.getTemplateDoc());
            logger.debug("transforming template: " + templatePath
                         + " type: " + x.getTemplateType());

            DAVMgr davMgr = DAVFacility.instance();

            Doc template = null;
            try {
                template = map.getTemplateDoc(templatePath);
            } catch (DepoException e) {
                if(DepoErrorCodes.NO_SUCH_RESOURCE==e.errorCode){
                    return x;
                }else{
                    throw e;
                }
            }
            String templateContents = template.getContents();

            if (null == templateContents || "".equals(templateContents.trim())) {
                logger.error("template contents are empty or null: " + templatePath);
                throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0,
                                        "templateResource " + templatePath + " not found");
            }

            ExpansionProcess expansionProcess = null;
            String results = null;

            if (x.getTemplateType().equals("xsl")) {
                logger.debug("manufacturing an ExpansionProcess object for xsl template type");
                Document dataDocument = getViewRepresentationDocument(x);
                expansionProcess = ExpansionFacility.instance().createXSLTExpansionProcess(dataDocument,
                                                                                           templateContents);
            } else if (x.getTemplateType().equals("simple")) {
                logger.debug("manufacturing an ExpansionProcess object for simple template type");
                String xmlString = getViewRepresentationXML(x);
                expansionProcess = ExpansionFacility.instance().createSimpleTextExpansionProcess(xmlString,
                                                                                                 templateContents);
            } else if (x.getTemplateType().equals(AntFilterExpansionProcess.PROCESS_TYPE)) {
                logger.debug("manufacturing an ExpansionProcess object for antfilter template type");
                String xmlString = getViewRepresentationXML(x);
                expansionProcess = ExpansionFacility.instance().createAntFilterExpansionProcess(xmlString,
                                                                                                 templateContents);
            } else {
                //should never get here
                throw new DepoException(DepoErrorCodes.INVALID_TEMPLATE_TYPE, 0,
                                        x.getTemplateType() + " is an unsupported template type");
            }

            logger.debug("invoking expansion process");
            ExpansionFacility.instance().process(expansionProcess);
            logger.debug("retrieving expansion results");
            results = expansionProcess.getResults();
            String outputFileDir = x.getOutputDoc().getPath();
            String outputFileName = x.getOutputDoc().getName();
            boolean resourceAdded;
            logger.debug("adding StoredCollection " + DepoConstants.DAV_URI + outputFileDir);
            String encodedOutputFileDir = DAVMgr.encode(DepoConstants.DAV_URI + outputFileDir);
            if(!DAVMgr.isValidURI(encodedOutputFileDir)){
                resourceAdded=false;
            }else{
                resourceAdded = davMgr.addStoredCollection(encodedOutputFileDir);
            }

            if (!resourceAdded) {
                logger.error("error creating collection: " + encodedOutputFileDir);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR,
                                        "Error creating/verifying output directory: " + encodedOutputFileDir);
            }

            logger.debug("created collection " + encodedOutputFileDir);


            // create resource describing the document to store
            StoredResource webResourceDoc = null;
            logger.debug("creating StoredResource " + DepoConstants.DAV_URI + encodedOutputFileDir + "/" + outputFileName);
            String encodedFileName = DAVMgr.encode(outputFileName);
            webResourceDoc = StoredResource.create(encodedFileName,
                                                   encodedOutputFileDir,
                                                   "DAVResource",
                                                   "TEXT");

            webResourceDoc.setContents(results);
            resourceAdded = davMgr.addStoredResource(webResourceDoc, true);

            if (!resourceAdded) {
                logger.error("error storing transformed content: " + encodedOutputFileDir + "/" + encodedFileName);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR,
                                        "Error storing transformed content: " + encodedOutputFileDir + "/" + encodedFileName);
            }

            map.refreshXform(x);

            commit = true;
            return map.getXform(Utility.docFromFullpath(file), Utility.instanceRef(maprefUri));
        } catch (IOException e) {
            logger.warn("IO Error in refreshXform: " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR,
                                    e.getMessage());
        } finally {
            map.endWriteXform(commit);
        }
    }

    /*
     * Get the revision id for the specified instance
     * @param instance the Instance object
     * @param project the map project
     * @return version id
     */
    public int getInstanceVersionId(Instance instance, String project) throws DepoException {
        return getInstanceVersionId(instance.getMaprefUri(), project);
    }

    /*
     * Get the revision id for the specified instance
     * @param instance the Instance object
     * @param project the map project
     * @return version id
     */
    public int getInstanceVersionId(String maprefUri, String project) throws DepoException {
        // default version number
        int version = 0;
        // lookup last revision for this instance
        java.util.Collection versions = VersionFacility.instance().getLastObjectRevisions(project,
                                                                                          maprefUri, 1);
        // check if any versions exist
        if (versions.size() > 0) {
            Iterator citer = versions.iterator();
            Revis rv = (Revis) citer.next();
            // set it
            version = rv.getRevisionNumber().toInt();
        }
        return version;
    }

    /**
     * Given a collectionURI and an XPath queries the XMLDB for matching XML resources.
     *
     * @param colName     a <code>String</code> value
     * @param queryString a <code>String</code> value
     *
     * @return a <code>StoredCollection</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    protected StoredCollection xPathQuery(String colName, String queryString)
            throws DepoException {

        throw new DepoException(DepoErrorCodes.NOT_SUPPORTED,
                                "NewDocumentMgr.xpathQuery() calls end of life method in StorageFacility");
    }

    /**
     * Return the Document for the View Representation of this Transform (compatible with previous DataDoc XML).
     */
    public Document getViewRepresentationDocument(Xform x) throws DepoException {

        Document document = DocumentHelper.createDocument();
        //Date dNow = new Date();
        //SimpleDateFormat formatter = new SimpleDateFormat ("yyyyMMddHHmmss");

        //setCreateDate(formatter.format(dNow));
        Element rootElement = document.addElement("viewdoc")
                .addAttribute("create-date", x.getCreationDate().toString())
                .addAttribute("author", x.getAuthor())
                .addAttribute("name", x.getOutputDoc().getName())
                .addAttribute("project", x.getKnowledgeMap().getProject().getName())
                .addAttribute("server", DepoConstants.SERVER_URI)
                .addAttribute("version", DepoConstants.VIEWDOC_VERSION);

        Element viewElement = rootElement.addElement("view");

        ContextView cv = contextView(x);
        ContextViewHelper.writeConstraints(viewElement, cv);
        Instance in = x.getTargetInstance();

        //getContextPathNode().writeElement(viewElement);
        Element entities = viewElement.addElement("entities");
        Element entityElement = entities.addElement("entity")
                .addAttribute("name", in.getResourceName())
                .addAttribute("class", in.getResourceType())
                .addAttribute("mapref-uri", in.getMaprefUri())
                .addAttribute("revision", x.getTargetRevNum().toString())
                ;

        Element entitiesElement = rootElement.addElement("entities");
        String role = "target";
        long start = System.currentTimeMillis();
        logger.debug("Using new OBJmap strategy method for xforrm view");
        int dir;
        if (DepoConstants.INTERNAL.equals(cv.getDirectionConstraint()))
            dir=0;
        else if(DepoConstants.EXTERNAL.equals(cv.getDirectionConstraint()))
            dir=1;
        else if(DepoConstants.BIDIRECTIONAL.equals(cv.getDirectionConstraint()))
            dir=2;
        else
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE_PATH, "Invalid direction constraint: "+cv.getDirectionConstraint());
        in.getKnowledgeMap().createDataView(in, cv.getProximityConstraint(), dir, entitiesElement);
        //ContextViewHelper.writeRepresentation(entitiesElement, role, cv);
        logger.debug("writeRepresentation: "+(System.currentTimeMillis()-start)+"ms");
        return document;
    }


    /**
     * Return the XML String for the View Representation of this Transform (compatible with previous DataDoc XML).
     */
    public String getViewRepresentationXML(Xform x) throws DepoException {
        return getViewRepresentationDocument(x).asXML();
    }

    /**
	 * Create a ContextView from an Xform.
	 * @param x the Xform
	 * @return a ContextView
	 */
    public static ContextView contextView(Xform x) {
        final String maprefUri = x.getTarget().getMaprefUri();
        final String dir = x.getConstraint().getDirection();
        final int prox = x.getConstraint().getProximity();
        final String project = x.getKnowledgeMap().getProject().getName();
        return new ContextView() {
            /**
             * <code>getFrameworkProject</code> project getter method
             *
             * @return a <code>String</code> value
             */
            public String getFrameworkProject() {
                return project;
            }

            /**
             * Describe <code>getProximityConstraint</code> method here.
             *
             * @return an <code>int</code> value
             */
            public int getProximityConstraint() {
                return prox;
            }

            /**
             * Describe <code>getDirectionConstraint</code> method here.
             *
             * @return a <code>String</code> value
             */
            public String getDirectionConstraint() {
                return dir;
            }

            /**
             * Describe <code>getMaprefUri</code> method here.
             *
             * @return a <code>String</code> value
             */
            public String getMaprefUri() {
                return maprefUri;
            }
        };
    }
}
