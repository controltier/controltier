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
 * XformMapStrategy.java
 *
 * Created on January 30, 2004, 2:05 PM
 * $Id: XformMapStrategy.java 9601 2009-12-28 23:47:47Z gschueler $
 */

package org.opendepo.depo.map;


import org.opendepo.depo.*;

import java.util.Collection;

import com.hp.hpl.jena.rdf.model.Model;


/**
 * Strategy for using the Transform Model data
 *
 * @author greg
 * @version $Revision: 9601 $
 */
public interface XformMapStrategy extends MapStrategy {
    /**
     * @param file   the output file
     * @param target the target instance
     *
     * @return a Transform definition
     *
     * @throws DepoException
     */
    public Xform getXform(DocRef file, InstanceRef target) throws DepoException;

    /**
     * Return the Xforms for the target instance
     *
     * @param target target instance
     *
     * @return a collection of Xform instances.
     *
     * @throws DepoException
     */
    public Collection getXforms(InstanceRef target) throws DepoException;

    /**
     * Return the collection of Transforms for the given type.
     *
     * @param type a reference to a Type
     *
     * @return a Collection of Xform instances
     *
     * @throws DepoException
     */
    public Collection getXforms(ClsRef type) throws DepoException;

    /**
     * Search for Transforms with a similar author name.
     *
     * @param author author name query
     *
     * @return a Collectino of Xform instances
     *
     * @throws DepoException
     */
    public Collection findXformsByAuthor(String author) throws DepoException;

    /**
     * Search for Transforms with a matching name.
     *
     * @param name a regular expression query for the file name
     *
     * @return a Collectino of Xform instances
     *
     * @throws DepoException
     */
    public Collection findXformsByName(String name) throws DepoException;

    /**
     * Get all Xforms for this Map
     *
     * @return A Collection of Xform instances.
     *
     * @throws DepoException
     */
    public Collection getAllXforms() throws DepoException;

    /**
     * Create a Transform definition in the map.
     *
     * @param target     the target instance
     * @param con        the constraint
     * @param template   the template file
     * @param templType  the template type
     * @param output     the output file
     * @param outputType the output type
     *
     * @return
     *
     * @throws DepoException
     */
    public Xform createXform(XformDesc desc) throws DepoException;

    /**
     * Delete the Transform
     *
     * @param xform reference to the transform.
     *
     * @throws DepoException
     */
    public void deleteXform(XformRef xform) throws DepoException;

    /**
     * @param outputfile the output file
     * @param target     the target instance
     *
     * @return true if a Transform exists with these parameters
     *
     * @throws DepoException
     */
    public boolean xformExists(DocRef outputfile, InstanceRef target) throws DepoException;

    /**
     * retrieve the document definitino
     *
     * @param filename filename
     *
     * @return
     *
     * @throws DepoException
     */
    public Doc getDoc(String filename) throws DepoException;

    /**
     * Store a document definition
     *
     * @param filename name of the file
     * @param contents data of the file
     *
     * @return
     *
     * @throws DepoException
     */
    public Doc createDoc(String filename) throws DepoException;

    /**
     * delete a document
     *
     * @param doc
     *
     * @throws DepoException
     */
    public void deleteDoc(DocRef doc) throws DepoException;

    /**
     * @param filename
     *
     * @return true if the doc exists
     */
    public boolean docExists(String filename);


    /**
     * Return the Doc definition for the template used for a Transform. Create the Doc entity if it doesn't exist, and
     * update the stored contents if the file has changed since the last update.
     *
     * @param filename the filepath for the template file
     *
     * @return the Doc definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Doc getTemplateDoc(String filename) throws DepoException;

    /**
     * Refresh the stored Transform definition to reflect the latest Template and target Instance revisions.
     *
     * @param xform the Transform reference
     *
     * @return an Xform representing the current Transform definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Xform refreshXform(XformRef xform) throws DepoException;

    /**
     * Update the stored Transform definition
     *
     * @param desc      a reference to the Transform, and a description of any changes.  properties that are not from
     *                  {@link XformRef} may be null, which indicates that they should not be changed.
     * @param newOutput a reference to a new output document, or null to indicate no change
     *
     * @return the updated Transform
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Xform updateXform(XformDesc desc, DocRef newOutput) throws DepoException;

    /**
     * Retrieve a certain revision of a Transform
     *
     * @param r the revision to retrieve
     *
     * @return the XformRevision
     *
     * @throws DepoException
     */
    XformRevision getRevisionXform(Revis r) throws DepoException;

    /**
     * Retrieve a certain revision of a Document
     *
     * @param r the revision to retrieve
     *
     * @return the DocRevision
     *
     * @throws DepoException
     */
    DocRevision getRevisionDoc(Revis r) throws DepoException;

    /**
     * Copy all Transforms from one instance to another.
     *
     * @param fromInst the instance to transfer from
     * @param target   the instance to transfer to.
     *
     * @throws org.opendepo.depo.DepoException
     *          If the from or target instances don't exist, or if a transform exists in the target instance already
     *          with the same name as one about to be copied.
     */
    void copyXforms(InstanceRef fromInst, InstanceRef target) throws DepoException;

    /**
     * Get the URIs of xforms used by the given instances
     * @param targets Collection of URI Strings of instances
     * @return Collection of URI Strings of xform instances
     * @throws org.opendepo.depo.DepoException
     */
    Collection getXformUris(Collection targets) throws DepoException;

    /**
     * Get a model containing the statements for all instances listed
     *
     * @param uris  URIs of instances
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws org.opendepo.depo.DepoException
     */
    Model getXformModel(Collection uris, Model input) throws DepoException;

    /**
     * Import transform definitions from a Jena model
     * @param input input model
     * @throws org.opendepo.depo.DepoException
     */
    void importXforms(Model input) throws DepoException;

    /**
     * Return true if the Transform specified by URI exists
     * @param xformUri
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    boolean xformExists(String xformUri) throws DepoException;

    /**
     * Delete the transform.
     * @param xformUri URI of the transform
     * @throws org.opendepo.depo.DepoException
     */
    void deleteXform(String xformUri) throws DepoException;

    /**
     * Delete all Xforms for the given target instance
     * @param target the target instance
     * @throws org.opendepo.depo.DepoException if an error occurs
     */
    void deleteAllXforms(InstanceRef target) throws DepoException;
}
