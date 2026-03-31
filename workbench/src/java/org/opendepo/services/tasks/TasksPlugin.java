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
 * TasksPlugin.java
 * 
 * User: greg
 * Created: Aug 13, 2004 11:42:47 AM
 * $Id: TasksPlugin.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package org.opendepo.services.tasks;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtKnowledgeMap;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.ModelLockPlugin;
import org.opendepo.depo.map.Project;
import org.opendepo.services.metadata.*;
import org.opendepo.services.tasks.vocabulary.Tasks;
import org.opendepo.utils.Iterators;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Properties;


/**
 * TasksPlugin is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class TasksPlugin implements WorkbenchModelPlugin {
    public static final Logger logger = Logger.getLogger(TasksPlugin.class);
    public static final String PLUGIN_NAME = "Tasks";
    public static final String MODEL_NAME_PREFIX = "Tasks_";
    public static final String URI_PATH = "Tasks";
    public static final String SCHEMA_RESOURCE = "org/opendepo/services/tasks/schema.rdfs";

    private PluginAccess workbenchInst;

    public TasksPlugin(PluginAccess workbenchInst) {
        this.workbenchInst = workbenchInst;
    }

    public static TasksPlugin get() {
        WorkbenchModelPlugin wmp = Workbench.getPlugin(PLUGIN_NAME);
        if (null != wmp && wmp instanceof TasksPlugin) {
            return (TasksPlugin) wmp;
        } else {
            return null;
        }
    }
    
    public void configure(Properties props) {
        //nop
    }

    public Model getPluginModel(String project) throws WorkbenchPluginException {
        Model mod = Workbench.getModel(getPluginModelName(project));
        if (mod == null) {
            mod = Workbench.createModel(getPluginModelName(project));
            initModel(mod);
            /*workbenchInst.registerProjectProperty(project,
              Modules.modules_model_name,
              MODEL_NAME_PREFIX_MODULES + project);
              */
        }
        return mod;
    }

    private void initModel(Model mod) {
        Workbench.writelock(mod);
        mod.add(getSchemaModel());
        Workbench.unlockwrite(mod);
    }

    /**
     * Attempts to load the schema model from a file named "schema.rdfs" on the classpath. throws a runtime exception if
     * it is not found or unsuccessful or empty.
     */
    private synchronized static Model getSchemaModel() {
        java.net.URL url = Workbench.class.getClassLoader().getResource(SCHEMA_RESOURCE);
        if (null == url) {
            logger.fatal("Unable to load required schema file for Tasks: " + SCHEMA_RESOURCE);
            throw new RuntimeException("Unable to load required schema file for Tasks: " + SCHEMA_RESOURCE);
        }

        Model m = ModelFactory.createDefaultModel();
        m.read(url.toExternalForm(), "RDF/XML");
        return m;
    }

    public String getModelUriBase(String project) throws DepoException {
        return Workbench.getProjectBaseNamespaceURI(project) + "/" + URI_PATH;
    }

    public String getModelUriBase(String namespaceUri, String project) {
        return Workbench.getProjectBaseNamespaceURI(namespaceUri, project) + "/" + URI_PATH;
    }

    public String getModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH;
    }

    public String getPluginModelName(String project) {
        return MODEL_NAME_PREFIX + project;
    }

    public Model getPluginArchiveModel(String project) throws WorkbenchPluginException {
        return Workbench.getOrCreateModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + getPluginModelName(project));
    }

    public String getPluginArchiveModelName(String project) {
        return Workbench.MODEL_NAME_PREFIX_ARCHIVE + getPluginModelName(project);
    }

    public String getPluginName() {
        return PLUGIN_NAME;
    }

    public void removedProject(String project) throws WorkbenchPluginException {
        Workbench.removeModel(getPluginModelName(project));
        Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + getPluginModelName(project));
    }

    public void copiedProject(ExtMap original, ExtMap project) throws WorkbenchPluginException {
        //TODO: need to implement?
        logger.warn("TasksPlugin: no Tasks data has been copied to the new project. (Unimplemented)");
    }

    public void willCopyProject(ExtMap original, ExtMap project) throws WorkbenchPluginException {
    }

    public void createdProject(String project) throws WorkbenchPluginException {
        //nop
    }


    /**
     * Returns a TasksMapStrategy for interacting with the model.
     *
     * @param project name of the project
     * @param ctx     change context
     *
     * @return a TasksMapStrategy instance.
     *
     * @throws DepoException            if there is an error accessing the KnowledgeMap
     * @throws WorkbenchPluginException if there is an error with the plugin
     */
    public TasksMapStrategy getTasksMapStrategy(String project, DeltaContext ctx) throws DepoException,
                                                                                         WorkbenchPluginException {
        Model tasksModel = getPluginModel(project);
        Model archiveModel = getPluginArchiveModel(project);
        TasksMapStrategy strat = new DefaultTasksMapStrategy(this, tasksModel, archiveModel);
        workbenchInst.configureMapStrategy(project, ctx, strat);
        return strat;
    }

    /**
     * Returns a TasksMapStrategy for interacting with the model.
     *
     * @param project name of the project
     * @param ctx     change context
     *
     * @return a TasksMapStrategy instance.
     *
     * @throws DepoException            if there is an error accessing the KnowledgeMap
     * @throws WorkbenchPluginException if there is an error with the plugin
     */
    public TasksMapStrategy getTasksMapStrategy(ExtMap map) throws DepoException, WorkbenchPluginException {
        if (map instanceof ExtKnowledgeMap) {
            ExtKnowledgeMap kmap = (ExtKnowledgeMap) map;
            if (kmap.isRegisteredPlugin(PLUGIN_NAME)) {
                ModelLockPlugin mlp = kmap.getRegisteredPlugin(PLUGIN_NAME);
                Object owner = mlp.getOwner();
                if (owner instanceof TasksMapStrategy) {
                    return (TasksMapStrategy) owner;
                } else {
                    throw new WorkbenchPluginException("Could not get access to the Taskss map: a different plugin is already registered under the name "
                                                       + PLUGIN_NAME);
                }
            }
        }
        Model tasksModel = getPluginModel(map.getProject().getName());
        Model arModel = getPluginArchiveModel(map.getProject().getName());
        TasksMapStrategy strat = new DefaultTasksMapStrategy(this, tasksModel, arModel);
        workbenchInst.configureMapStrategy(map, strat);
        return strat;
    }

    public RevisionItemStrategy getTasksRevisionItemStrategyInstance() {
        return new RevisionItemStrategy() {
            public Collection getStatements(Resource resource, DeltaType type) {

                if (resource.hasProperty(RDF.type, Tasks.Task) || resource.hasProperty(RDF.type, Tasks.C1Task)) {
                    ArrayList l = new ArrayList();
                    StmtIterator sti = resource.getModel().listStatements(
                        Workbench.safeSelector(resource, null, (RDFNode) null));
                    l.addAll(Iterators.toCollection(sti));
                    if (resource.getProperty(Tasks.task_events) != null) {

                        Resource seqres = resource.getProperty(Tasks.task_events).getResource();
                        StmtIterator sti2 = resource.getModel().listStatements(seqres, null, (RDFNode) null);
                        l.addAll(Iterators.toCollection(sti2));
                        Seq seq = resource.getProperty(Tasks.task_events).getSeq();
                        for (Iterator i = seq.iterator(); i.hasNext();) {
                            Resource r = (Resource) i.next();
                            l.addAll(Iterators.toCollection(r.listProperties()));
                        }
                    }
                    return l;
                }
                return null;
            }
        };
    }


    /**
     * Create a new unique URI for a task object.
     *
     * @param proj  the Project
     * @param model the Model
     *
     * @return a new and unused URI in the model namespace
     */
    public String newTaskUri(Project proj, Model model) {
        return newUri(proj, model, "task_");
    }

    /**
     * Create a new unique URI for a task object.
     *
     * @param proj  the Project
     * @param model the Model
     *
     * @return a new and unused URI in the model namespace
     */
    public String newEventUri(Project proj, Model model) {
        return newUri(proj, model, "event_");
    }

    /**
     * Generate a URI for a new Object instance in the project and model. NOTE:  Callers of this method MUST hold a
     * write-lock on the the model prior to calling this method.
     *
     * @param model  the Model for the new URI
     * @param prefix an optional prefix for the localname of the generated URI. If this parameter is null, "inst_" will
     *               be the prefix.
     * @param proj   the project
     *
     * @return the full URI for a new Object
     */
    public String newUri(Project proj, Model model, String prefix) {
        String baseObjUri = proj.getNSUriString() + "/" + URI_PATH;

        String base = baseObjUri + "#" + (null == prefix ? "obj_" : prefix);
        return Workbench.getRevisionModelStrategy().generateUri(base, model);

    }
}
