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
 * VerisonSystemStrategy.java
 * 
 * User: greg
 * Created: Feb 23, 2004 7:21:34 PM
 * $Id: RevisionModelStrategy.java 6808 2007-02-05 21:56:06Z gschueler $
 */
package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.VersHist;

import java.util.Collection;


/**
 * RevisionModelStrategy is an interface for doing revisioned resources in a model
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Version$
 */
public interface RevisionModelStrategy {
    /**
     * connect object revision instances to a Project revision
     *
     * @param model the model
     * @param revis the Revision of the project
     * @param objs  Collection of Resources which are revisions of instances
     */
    void addObjectsToProjectRevision(Model model, Resource revis, Collection objs);

    /**
     * create version history for an object resource
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     */
    Resource createObjectVersionHistory(String nsUriBase, Model model, Resource r, DeltaContext dct);

    /**
     * create a new revision of a object
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     * @param type      The type of the change
     */
    Resource createNewObjectRevision(String nsUriBase, Model model, Resource r, DeltaContext dct,
                                     DeltaType type);

    /**
     * create a new revision of a document
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     * @param type      The type of the change
     */
    Resource createNewDocRevision(String nsUriBase, Model model, Resource r, DeltaContext dct,
                                  DeltaType type);

    /**
     * create version history for a Transform
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     */
    Resource createXformVersionHistory(String nsUriBase, Model model, Resource r, DeltaContext dct);

    /**
     * create a new revision of a Transform
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     * @param type      The type of the change
     */
    Resource createNewXformRevision(String nsUriBase, Model model, Resource r, DeltaContext dct,
                                    DeltaType type);

    /**
     * return the SerialIDAssignor for this model.  Create it if none exists
     *
     * @param model the Model
     *
     * @return the SerialIDAssignor Resource
     */
    Resource getSerial(Model model);

    /**
     * return the next serial id for this model.  updates the model for the next id.
     *
     * @param model the model
     *
     * @return a string usable as an ID
     */
    String nextSerial(Model model);

    /**
     * Generate an unused URI from the model based on the base URI given.
     *
     * @param start The base URI to which a unique value will be appended to generate the URI
     * @param model the Model which will contain the resource with the generated URI
     *
     * @return a URI which doesn't exist in the model and which begins with the URI base.
     */
    String generateUri(String start, Model model);


    /**
     * create a new revision of a project
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the project instance
     * @param types   types model
     * @param tUris   A collection of URIs for modified types
     * @param objs    the objects model
     * @param oUris   A collection of URIs for modified objects
     * @param docs    the documents model
     * @param xUris   A collection of URIs for modified transforms
     * @param dct     the delta context
     *
     * @return the Revision resource
     */
    public Resource createNewProjectRevision(String baseUri, Model model, Resource r,
                                             Model types, Collection tUris,
                                             Model objs, Collection oUris,
                                             Model docs, Collection xUris,
                                             DeltaContext dct);

    /**
     * create version history for a project resource
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the project instance
     * @param author    the author of the project
     *
     * @return The new Revision resource
     */
    Resource createProjectVersionHistory(String nsUriBase, Model model, Resource r, String author);

    /**
     * get the HEAD Revis instance for the head revision of a resource.
     *
     * @param model model to search
     * @param res   the resource
     *
     * @return a Revis instance
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error making the query
     */
    Revis getResourceRevision(Model model, Resource res) throws DepoException;

    /**
     * get a Revis instance for a certain revision of a resource.
     *
     * @param model  model to search
     * @param res    the resource
     * @param revnum the revision number
     *
     * @return a Revis instance
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error making the query
     */
    Revis getResourceRevision(Model model, Resource res, RevNum revnum) throws DepoException;

    /**
     * return a VersHist instance.
     *
     * @param model the model
     * @param res   the resource
     *
     * @return a VersHist instance.
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error making the query.
     */
    VersHist getResourceVersionHistory(Model model, Resource res) throws DepoException;

    /**
     * recreates a resource from the specified revision
     *
     * @param origin   the resource to be recreated
     * @param revision the revision resource
     * @param read     the model to read the revision information from
     * @param build    the model to write to to recreate the resource
     *
     * @return the written-to model
     */
    Model loadResourceFromRevision(Resource origin, Resource revision, Model read, Model build);

    /**
     * recreate an entire project from a revision.
     *
     * @param project  the project resource
     * @param revision the revision of the project
     * @param map      the model containing the project revision information
     * @param build    the model to write to
     * @param models   a collection of models to search in for each instance to load.
     *
     * @return the written-to model
     */
    public Model loadProjectFromRevision(Resource project, Resource revision, Model map, Model build,
                                         Collection models);

    /**
     * create a new revision of a type
     *
     * @param nsUriBase the base of the namespace URI (everything up to '#')
     * @param model     the model
     * @param r         the resource of the object instance
     * @param dct       context of the change
     * @param type      The type of the change
     */
    Resource createNewTypeRevision(String nsUriBase, Model model, Resource r, DeltaContext dct,
                                   DeltaType type);

    /**
     * create a new revision of a generic item given a strategy
     *
     * @param baseUri  the base URI for this model
     * @param model    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat Strategy for determining the changed statements
     */
    Resource createNewGenericRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                      DeltaType type, RevisionItemStrategy revStrat);


    /**
     * Return the basic revision item strategy
     *
     * @return
     */
    RevisionItemStrategy getBasicRevisionItemStrategy();

    /**
     * Return the revision item strategy used for Objects
     *
     * @return
     */
    RevisionItemStrategy getObjectRevisionItemStrategy();

    /**
     * Return the revision item strategy used for Types
     * @return
     */
    RevisionItemStrategy getTypeRevisionItemStrategy();

    /**
     * Return a special revision item strategy that lists all statements of
     * the Version History for any item.
     * @return
     */
    RevisionItemStrategy getHistoryRevisionItemStrategy();

    /**
     * Copies a version history for the resource from an input model into the current model.
     * @param stemUri
     * @param model
     * @param r
     * @param input
     * @return
     */
    void importVersionHistory(String stemUri, Model model, Resource r, Model input);

    /**
     * Copies a Revision resource and all associated statements to a new model.
     * @param source
     * @param revis
     * @param target
     */
    Resource copyRevision(Model source, Resource revis, Model target);

    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param source   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    Resource createNewObjectRevisionIntoModel(String baseUri, Model source, Model history, Resource r, DeltaContext dct,
                                            DeltaType type);

    /**
     * create a new revision of a generic item given a strategy, storing the revision in a given model.
     *
     * @param baseUri  the base URI for this model
     * @param source   the model
     * @param history  the model to store the history into.
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat Strategy for determining the changed statements, if null then the normal Object revision strategy
     *                 will be used
     */
    Resource createNewGenericRevisionIntoModel(String baseUri, Model source, Model history, Resource r, DeltaContext dct,
                                             DeltaType type, RevisionItemStrategy revStrat);

    /**
     * Return a special revision item strategy that lists all statements of a Version History
     *
     * @return
     */
    RevisionItemStrategy getVersionHistoryRevisionItemStrategy();
}
