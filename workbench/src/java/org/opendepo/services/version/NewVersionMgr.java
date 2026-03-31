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
//  ResourceVersionHistory.java
//
//  $Id: NewVersionMgr.java 8009 2008-03-31 21:19:40Z gschueler $
//  Copyright (c) 2002 networkGPS. All rights reserved.

package org.opendepo.services.version;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchModelPlugin;
import org.opendepo.services.metadata.WorkbenchPluginException;

import java.util.ArrayList;
import java.util.Collection;


/**
 * VersionMgr - a service to create/lookup and manage ResourceVersion objects
 *
 * @author Alex Honor
 * @version %I%, %G%
 * @since JDK1.3
 */
public class NewVersionMgr {

    static Logger logger = Logger.getLogger(NewVersionMgr.class.getName());


    public NewVersionMgr() {
    }


    /**
     * getResourceVersionHistory - Returns a ResourceVersionHistory object for a given resource. This method will reate
     * a history object if one does not exist.
     */
    public VersHist getObjectVersionHistory(String project, String mapref)
        throws DepoException {
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(project).getObjectsArchiveModel()
                      : Workbench.getModelFinder(project).getObjectsModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Object model for the project was not found");
        }
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Object with URI " + mapref + " not found");
        }
        return Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
    }

    /**
     * getResourceVersionHistory - Returns a ResourceVersionHistory object for a given resource. This method will reate
     * a history object if one does not exist.
     */
    public VersHist getTypeVersionHistory(String project, String mapref)
        throws DepoException {
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(project).getTypesArchiveModel()
                      : Workbench.getModelFinder(project).getTypesModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Type model for the project was not found");
        }
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Type with URI " + mapref + " not found");
        }
        return Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
    }

    /**
     * getResourceVersionHistory - Returns a ResourceVersionHistory object for a given resource. This method will reate
     * a history object if one does not exist.
     */
    public VersHist getXformVersionHistory(String project, String mapref)
        throws DepoException {
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(project).getXformsArchiveModel()
                      : Workbench.getModelFinder(project).getXformsModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Xform model for the project was not found");
        }
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Xform with URI " + mapref + " not found");
        }
        return Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
    }

    /**
     * getResourceVersionHistory - Returns a ResourceVersionHistory object for a given resource. This method will reate
     * a history object if one does not exist.
     */
    public VersHist getProjectVersionHistory(String project)
        throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.getModelFinder(desc).getMapModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Map model for the project was not found");
        }
        String mapref = desc.getURI();
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Project not found: " + project);
        }
        return Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
    }

    /**
     * getResourceVersionHistory - Returns a ResourceVersionHistory object for a given resource. This method will reate
     * a history object if one does not exist.
     */
    public VersHist getPluginObjectVersionHistory(String project, String pluginName, String mapref)
        throws DepoException, WorkbenchPluginException {
        WorkbenchModelPlugin plugin = Workbench.getPlugin(pluginName);
        if (null == plugin) {

            throw new WorkbenchPluginException("Plugin not found: " + pluginName);
        }

        Model model = Workbench.archiveAllHistory()
                      ? plugin.getPluginArchiveModel(project)
                      : plugin.getPluginModel(project);

        if (null == model) {
            throw new WorkbenchPluginException("The Plugin model for the project was not found. Plugin: " + pluginName);
        }
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Object with URI " + mapref + " not found");
        }
        return Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
    }
    /**
     * return the head Revis of an object.
     *
     * @param project   name of the project
     * @param maprefUri URI of the object
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getObjectRevision(String project, String maprefUri) throws DepoException {
        return getObjectRevision(project, maprefUri, -1);
    }

    /**
     * return the specified Revis of an object.
     *
     * @param project   name of the project
     * @param maprefUri URI of the object
     * @param serial    specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getObjectRevision(String project, String maprefUri, int serial) throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getObjectsArchiveModel()
                      : Workbench.getModelFinder(desc).getObjectsModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Objects model for the project was not found");
        }
        Workbench.readlock(model);
        try{
            Resource res = model.getResource(maprefUri);
            if (null == res) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Object not found: " + maprefUri);
            }
            if (serial > 0) {
                return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
            } else {
                return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
            }
        }finally {
            Workbench.unlockread(model);
        }
    }
    /**
     * return the head Revis of a plugin object.
     *
     * @param project   name of the project
     * @param maprefUri URI of the object
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getPluginObjectRevision(String project, String pluginName, String maprefUri) throws DepoException,
                                                                                                     WorkbenchPluginException {
        return getPluginObjectRevision(project, pluginName, maprefUri, -1);
    }

    /**
     * return the specified Revis of a plugin object.
     *
     * @param project   name of the project
     * @param maprefUri URI of the object
     * @param serial    specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getPluginObjectRevision(String project, String pluginName, String maprefUri, int serial)
        throws DepoException, WorkbenchPluginException {
        WorkbenchModelPlugin plugin = Workbench.getPlugin(pluginName);
        if(null==plugin){

            throw new WorkbenchPluginException("Plugin not found: " + pluginName);
        }

        Model model = Workbench.archiveAllHistory() ? plugin.getPluginArchiveModel(project): plugin.getPluginModel(project);

        if (null == model) {
            throw new WorkbenchPluginException("The Plugin model for the project was not found. Plugin: "+pluginName);
        }
        Resource res = model.getResource(maprefUri);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Plugin Object not found: " + maprefUri);
        }
        if (serial > 0) {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
        } else {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
        }
    }
    /**
     * return the head Revis of a Type.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Type
     *
     * @return the head Revis object
     *
     * @throws DepoException
     */
    public Revis getTypeRevision(String project, String maprefUri) throws DepoException {
        return getTypeRevision(project, maprefUri, -1);
    }

    /**
     * return the specified Revis of an Type.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Type
     * @param serial    specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getTypeRevision(String project, String maprefUri, int serial) throws DepoException {

        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getTypesArchiveModel()
                      : Workbench.getModelFinder(desc).getTypesModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Types model for the project was not found");
        }
        Resource res = model.getResource(maprefUri);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Type not found: " + maprefUri);
        }
        if (serial > 0) {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
        } else {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
        }
    }

    /**
     * return the head Revis of an Xform.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Xform
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getXformRevision(String project, XformRef xform) throws DepoException {
        return getXformRevision(project, xform, -1);
    }

    /**
     * return the specified Revis of an Xform.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Xform
     * @param serial    specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getXformRevision(String project, XformRef xform, int serial) throws DepoException {

        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getXformsArchiveModel()
                      : Workbench.getModelFinder(desc).getXformsModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Xforms model for the project was not found");
        }
        ExtMap map = MetadataFacility.instance().getProject(project);
        Xform x = map.getXform(xform.getOutputDoc(), xform.getTarget());
        Resource res = model.getResource(x.getMaprefUri());
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                    "Xform not found: " + xform.getOutputDoc().getName());
        }
        if (serial > 0) {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
        } else {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
        }
    }


    /**
     * return the head Revis of an Xform.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Xform
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getDocRevision(String project, DocRef doc) throws DepoException {
        return getDocRevision(project, doc, -1);
    }

    /**
     * return the specified Revis of an Xform.
     *
     * @param project   name of the project
     * @param maprefUri URI of the Xform
     * @param serial    specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getDocRevision(String project, DocRef doc, int serial) throws DepoException {

        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getXformsArchiveModel()
                      : Workbench.getModelFinder(desc).getXformsModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Xforms model for the project was not found");
        }
        ExtMap map = MetadataFacility.instance().getProject(project);
        Doc d = map.getDoc(Utility.fullpathFromDoc(doc));
        Resource res = d.getMapResource();
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                    "Doc not found: " + doc.getPath() + "/" + doc.getName());
        }
        if (serial > 0) {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
        } else {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
        }
    }

    /**
     * return the head Revis of a Project.
     *
     * @param project name of the project
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getProjectRevision(String project) throws DepoException {
        return getProjectRevision(project, -1);
    }

    /**
     * return the specified Revis of a Project.
     *
     * @param project name of the project
     * @param serial  specified serial
     *
     * @return Revis object
     *
     * @throws DepoException
     */
    public Revis getProjectRevision(String project, int serial) throws DepoException {

        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.getModelFinder(desc).getMapModel();
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "The Map model for the project was not found");
        }
        String mapref = desc.getURI();
        Resource res = model.getResource(mapref);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Project resource not found: " + mapref);
        }
        if (serial > 0) {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res, RevNum.forInt(serial));
        } else {
            return Workbench.getRevisionModelStrategy().getResourceRevision(model, res);
        }
    }

    /**
     * Get the most recent revisions of this Object
     *
     * @param project   project name
     * @param maprefUri URI of the Object
     * @param count     number of revisions to return
     *
     * @return Collection containing at most *count* revisions
     *
     * @throws DepoException
     */
    public Collection getLastObjectRevisions(String project, String maprefUri, int count) throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getObjectsArchiveModel()
                      : Workbench.getModelFinder(desc).getObjectsModel();
        return getLastRevisions(project, maprefUri, count, model, "Object");
    }

    /**
     * Get the most recent revisions of this Object
     *
     * @param project   project name
     * @param maprefUri URI of the Object
     * @param count     number of revisions to return
     *
     * @return Collection containing at most *count* revisions
     *
     * @throws DepoException
     */
    public Collection getLastPluginObjectRevisions(String project, String pluginName, String maprefUri, int count)
        throws DepoException, WorkbenchPluginException {
        WorkbenchModelPlugin plugin = Workbench.getPlugin(pluginName);
        if (plugin != null) {
            Model model = Workbench.archiveAllHistory()
                          ? plugin.getPluginArchiveModel(project) : plugin.getPluginModel(project);
            return getLastRevisions(project, maprefUri, count, model, pluginName);
        } else {
            throw new WorkbenchPluginException("Plugin not found: " + plugin);
        }
    }

    /**
     * Get the most recent revisions of this Type
     *
     * @param project   project name
     * @param maprefUri URI of the Type
     * @param count     number of revisions to return
     *
     * @return Collection containing at most *count* revisions
     *
     * @throws DepoException
     */
    public Collection getLastTypeRevisions(String project, String maprefUri, int count) throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getTypesArchiveModel()
                      : Workbench.getModelFinder(desc).getTypesModel();
        return getLastRevisions(project, maprefUri, count, model, "Type");
    }

    /**
     * Get the most recent revisions of this Xform
     *
     * @param project   project name
     * @param maprefUri URI of the Xform
     * @param count     number of revisions to return
     *
     * @return Collection containing at most *count* revisions, Revis instances
     *
     * @throws DepoException
     */
    public Collection getLastXformRevisions(String project, String maprefUri, int count) throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.archiveAllHistory()
                      ? Workbench.getModelFinder(desc).getXformsArchiveModel()
                      : Workbench.getModelFinder(desc).getXformsModel();
        return getLastRevisions(project, maprefUri, count, model, "Xform");
    }

    /**
     * Get the most recent revisions of this Project
     *
     * @param project project name
     * @param count   number of revisions to return
     *
     * @return Collection containing at most *count* revisions
     *
     * @throws DepoException
     */
    public Collection getLastProjectRevisions(String project, int count) throws DepoException {
        WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
        Model model = Workbench.getModelFinder(desc).getMapModel();
        String maprefUri = desc.getURI();
        return getLastRevisions(project, maprefUri, count, model, "Project");
    }

    private Collection getLastRevisions(String project, String maprefUri, int count, Model model, String type)
        throws DepoException {
        if (null == model) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP,
                                    "The " + type + " model for the project was not found");
        }
        Resource res = model.getResource(maprefUri);
        if (null == res) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, type + " not found: " + maprefUri);
        }
        VersHist hist = Workbench.getRevisionModelStrategy().getResourceVersionHistory(model, res);
        if(null==hist){
            return new ArrayList();
        }
        return getLastRevisions(hist, count);
    }

    private Collection getLastRevisions(VersHist hist, int count) {


        ///////// Implementation 1:
        ///////// sort all the revisions based on serial, then return the top x of them
        /*
        ArrayList allrevs = new ArrayList(hist.getRevisions());
        Collections.sort(allrevs, new Comparator(){
        public int compare(Object o1, Object o2) {
        RevNum a = ((Revis) o1).getRevisionNumber();
        RevNum b = ((Revis) o2).getRevisionNumber();
        return (a.toInt() == b.toInt()
        ? 0
        : (a.toInt() < b.toInt()
        ? -1
        : 1));
        }
        });
        return (allrevs.size() <= count ? allrevs
        : allrevs.subList(0, count));
        */


        ////////// Implementation 2:
        ////////// start at the head and traverse the linked list
        Revis head = hist.getHeadRevision();
        Collection lastRevs = new ArrayList();
        if(null==head){
            return lastRevs;
        }
        lastRevs.add(head);
        int headSer = head.getRevisionNumber().toInt();
        for (int i = headSer - 1; i > headSer - count && i > 0; i--) {
            Revis next = hist.getRevision(RevNum.forInt(i));
            if(null!=next){
                lastRevs.add(next);
            }else{
                break;
            }
        }
        return lastRevs;
    }


    /**
     * getCurrentMapSerialNumber - gets the current map's serial number
     */
    public int getCurrentMapSerialNumber(String project) throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        return map.getSn();
    }
}
