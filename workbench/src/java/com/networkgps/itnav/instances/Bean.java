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
// $Id: Bean.java 9857 2010-04-05 22:34:09Z gschueler $
//
package com.networkgps.itnav.instances;


import com.networkgps.itnav.colony.ColonyResultSource;
import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.itnav.process.ForkedProcessBeanBase;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeSet;


/**
 * Base class for instance queries. This class contains all the slots known within the AOME ontology.
 *
 * @author Alex Honor
 * @version $Revision: 9857 $ $Date: 2010-04-06 00:34:09 +0200 (Tue, 06 Apr 2010) $
 */
public class Bean extends ForkedProcessBeanBase implements InstanceRef,ColonyResultSource, KeywordQuery {
    // the log4j logging object
    static Logger logger = Logger.getLogger(Bean.class.getName());
    private boolean copyInstanceReferers;
    private boolean copyInstanceResources;
    private boolean copyInstanceTransforms;
    private int sequenceStep;

    private java.util.Map allTagsMap;
    private String contents = null;
    private Collection entitySet;
    private Map entityMap;
    /**
     * used in the multiple resources/referrers forms.  each entry in the form "uri1^^uri2", which represents that uri2
     * is a resource (or referrer) of uri1.
     */
    private String[] entitySelectedResources;
    /**
     * used in the multiple resources forms for singleton choices.  each entry in the form "uri1^^type^^uri2", which
     * represents that uri2 is a resource  of uri1, filling the singleton slot for "type".
     */
    private java.util.Map entitySelectedSingletonResourcesMap;
    private String[] selectedReferrerTags;
    private String[] selectedResourceTags;
    private String historyComment;
    private String cancel;

    public String getContents() {
        return this.contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    private String description = null;

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String desc) {
        this.description = desc;
    }

    private String project = null;

    public String getFrameworkProject() {
        return this.project;
    }

    public void setFrameworkProject(String project) {
        this.project = project;
    }

    private String resourceType = null;

    public String getResourceType() {
        return this.resourceType;
    }

    public void setResourceType(String className) {
        this.resourceType = className;
    }


    private String resourceOrder = "Resource"; // safe default

    public String getResourceOrder() {
        return this.resourceOrder;
    }

    public void setResourceOrder(String orderName) {
        this.resourceOrder = orderName;
    }

    private String resourceName = null;

    public String getResourceName() {
        return this.resourceName;
    }

    public void setResourceName(String name) {
        this.resourceName = name;
    }

    private String maprefUri = null;

    public String getMaprefUri() {
        return this.maprefUri;
    }

    public void setMaprefUri(String uri) {
        this.maprefUri = uri;
    }

    public String keywordName = null;

    public String getKeywordName() {
        return this.keywordName;
    }

    public void setKeywordName(String name) {
        this.keywordName = name;
    }

    public String keywordValue = null;

    public String getKeywordValue() {
        return this.keywordValue;
    }

    /**
     * Returns true if the value is null or whitespace.
     * @param value
     * @return
     */
    public static boolean isBlankOrNull(String value){
        return value == null || "".equals(value.trim());
    }

    /**
     * Returns a ProcessResult for the appropriate dispatch value, or null if the dispatch property is empty.
     * @return
     */
    public ProcessResult dispatchResultOrNull(){

        if (!isBlankOrNull(getDispatchForward())) {
            ProcessResult res = new ProcessResultBase(getDispatchForward());
            res.setDispatch(getDispatchForward());
            res.setDispatchPath(getDispatchForward().indexOf("/") >= 0);
            return res;
        }
        return null;
    }
    /**
     * Get the Project name.  synonym with {@link #getFrameworkProject()}
     *
     * @return
     */
    public String getProject() {
        return getFrameworkProject();
    }

    public void setKeywordValue(String value) {
        this.keywordValue = value;
    }

    /**
     *
     */
    private boolean includeSelectedResources = false;

    public boolean getIncludeSelectedResources() {
        return this.includeSelectedResources;
    }

    public void setIncludeSelectedResources(boolean b) {
        this.includeSelectedResources = b;
    }

    private ResourceEntity resourceEntity = new ResourceEntity(null);

    public ResourceEntity getResourceEntity() {
        String orderName = getResourceOrder();
        if (Types.Setting.getLocalName().equals(orderName)) {
            return getSettingEntity();
        } else if (Types.Command.getLocalName().equals(orderName)) {
            return getCommandEntity();
        } else if (Types.Statistic.getLocalName().equals(orderName)) {
            return getStatisticEntity();
        } else if (Types.Node.getLocalName().equals(orderName)) {
            return getNodeEntity();
        } else if (Types.Package.getLocalName().equals(orderName)) {
            return getPackageEntity();
        } else if (Types.Deployment.getLocalName().equals(orderName)) {
            return getDeploymentEntity();
        } else if (Types.Service.getLocalName().equals(orderName)) {
            return getDeploymentEntity();
        } else if (Types.Mediator.getLocalName().equals(orderName)) {
            return getDeploymentEntity();
        } else if (Types.Assembly.getLocalName().equals(orderName)) {
            return getAssemblyEntity();
        } else {
            logger.debug("Bean.getResourceEntity() couldn't find ResourceEntity type for order: " + orderName);
            return this.resourceEntity;
        }

    }

    public void setResourceEntity(ResourceEntity re) {
        String orderName = re.getResourceOrder();
        logger.debug("setResourceEntity() found order name: " + orderName);
        if (Types.Setting.getLocalName().equals(orderName)) {
            setSettingEntity((SettingEntity) re);
        } else if (Types.Command.getLocalName().equals(orderName)) {
            setCommandEntity((CommandEntity) re);
        } else if (Types.Statistic.getLocalName().equals(orderName)) {
            setStatisticEntity((StatisticEntity) re);
        } else if (Types.Node.getLocalName().equals(orderName)) {
            setNodeEntity((NodeEntity) re);
        } else if (Types.Package.getLocalName().equals(orderName)) {
            setPackageEntity((PackageEntity) re);
        } else if (Types.Deployment.getLocalName().equals(orderName)
                || Types.Service.getLocalName().equals(orderName)
                || Types.Mediator.getLocalName().equals(orderName)) {
            setDeploymentEntity((DeploymentEntity) re);
        } else if (Types.Assembly.getLocalName().equals(orderName)) {
            setAssemblyEntity((AssemblyEntity) re);
        } else {
            logger.debug("Bean.setResourceEntity() couldn't find ResourceEntity type for entity: " + re.toString());
            this.resourceEntity = re;
        }
    }

    private ClassEntity classEntity = new ClassEntity((String) null);

    public ClassEntity getClassEntity() {
        return this.classEntity;
    }

    public void setClassEntity(ClassEntity ce) {
        this.classEntity = ce;
    }

    private AssemblyEntity assemblyEntity = new AssemblyEntity(null);

    public AssemblyEntity getAssemblyEntity() {
        return this.assemblyEntity;
    }

    public void setAssemblyEntity(AssemblyEntity re) {
        this.assemblyEntity = re;
    }

    private NodeEntity nodeEntity = new NodeEntity(null);

    public NodeEntity getNodeEntity() {
        return this.nodeEntity;
    }

    public void setNodeEntity(NodeEntity ne) {
        this.nodeEntity = ne;
    }

    private PackageEntity packageEntity = new PackageEntity(null);

    public PackageEntity getPackageEntity() {
        return this.packageEntity;
    }

    public void setPackageEntity(PackageEntity pe) {
        this.packageEntity = pe;
    }

    private DeploymentEntity deploymentEntity = new DeploymentEntity(null);

    public DeploymentEntity getDeploymentEntity() {
        return this.deploymentEntity;
    }

    public void setDeploymentEntity(DeploymentEntity de) {
        this.deploymentEntity = de;
    }

    private CommandEntity commandEntity = new CommandEntity(null);

    public CommandEntity getCommandEntity() {
        return this.commandEntity;
    }

    public void setCommandEntity(CommandEntity ce) {
        this.commandEntity = ce;
    }

    private SettingEntity settingEntity = new SettingEntity(null);

    public SettingEntity getSettingEntity() {
        return this.settingEntity;
    }

    public void setSettingEntity(SettingEntity se) {
        this.settingEntity = se;
    }

    private StatisticEntity statisticEntity = new StatisticEntity(null);

    public StatisticEntity getStatisticEntity() {
        return this.statisticEntity;
    }

    public void setStatisticEntity(StatisticEntity se) {
        this.statisticEntity = se;
    }

    /*
     * Listbox values
     */
    private String listbox1 = null;

    public String getListbox1() {
        return this.listbox1;
    }

    public void setListbox1(String listbox1) {
        this.listbox1 = listbox1;
    }

    private String listbox2 = null;

    public String getListbox2() {
        return this.listbox2;
    }

    public void setListbox2(String listbox2) {
        this.listbox2 = listbox2;
    }

    private String listbox3 = null;

    public String getListbox3() {
        return this.listbox3;
    }

    public void setListbox3(String listbox3) {
        this.listbox3 = listbox3;
    }

    private String listbox4 = null;

    public String getListbox4() {
        return this.listbox4;
    }

    public void setListbox4(String listbox4) {
        this.listbox4 = listbox4;
    }

    private String listbox5 = null;

    public String getListbox5() {
        return this.listbox5;
    }

    public void setListbox5(String listbox5) {
        this.listbox5 = listbox5;
    }

    /**
     * flag used to determine if the operation should be LOCK (true) or UNLOCK (false)
     *
     * @see com.networkgps.itnav.instances.Lock
     * @see com.networkgps.itnav.instances.LockInput
     * @see com.networkgps.itnav.instances.UnlockInput
     */
    private boolean doLockAction = false;

    public boolean getDoLockAction() {
        return this.doLockAction;
    }

    public void setDoLockAction(boolean doLockAction) {
        this.doLockAction = doLockAction;
    }

    private boolean historyLocked = false;

    public boolean isHistoryLocked() {
        return this.historyLocked;
    }

    public void setHistoryLocked(boolean historyLocked) {
        this.historyLocked = historyLocked;
    }

    /**
     * Fills various fields from the Context, unless they are already set (the data may come from the ActionForm, and we
     * want request params to override session context.)
     */
    public void processContext() {
        super.processContext();
        org.apache.log4j.Logger.getLogger(this.getClass()).debug("processContext() called in Intances Bean (class: " + this.getClass() + ", " + getContext());
        if (getContext() != null) {
            if (getContext().isObjectContext()
                    && getMaprefUri() == null) {
                setResourceName(getContext().getResourceName());
                setMaprefUri(getContext().getResourceMaprefUri());
            }
            if (getContext().isTypeContext()
                    && getResourceType() == null) {
                setResourceType(getContext().getClassName());
            }
            if (getContext().isProjectContext()
                    && getFrameworkProject() == null) {
                setFrameworkProject(getContext().getProject());
                org.apache.log4j.Logger.getLogger(this.getClass()).debug("setDepot to " + getFrameworkProject());
            }
        }
    }


    /**
     * Result contains a IResourceEnt object
     *
     * @return a <code>com.networkgps.itnav.colony.Marshallable</code> value
     */
    public com.networkgps.itnav.colony.Marshallable colonyResult() {
        String orderName = getResourceOrder();
        IResourceEnt ent = null;
        logger.debug("colonyResult() found order name: " + orderName);
        if (Types.Setting.getLocalName().equals(orderName)) {
            SettingEntity re = (SettingEntity) getResourceEntity();
            ent = re.toResourceEnt();
        } else if (Types.Assembly.getLocalName().equals(orderName)) {
            AssemblyEntity re = (AssemblyEntity) getResourceEntity();
            ent = re.toResourceEnt();
        } else if (Types.Node.getLocalName().equals(orderName)) {
            NodeEntity re = (NodeEntity) getResourceEntity();
            ent = re.toResourceEnt();
        } else if (Types.Package.getLocalName().equals(orderName)) {
            PackageEntity re = (PackageEntity) getResourceEntity();
            ent = re.toResourceEnt();
        } else if (Types.Deployment.getLocalName().equals(orderName)
                || Types.Service.getLocalName().equals(orderName)
                || Types.Mediator.getLocalName().equals(orderName)) {
            DeploymentEntity re = (DeploymentEntity) getResourceEntity();
            ent = re.toResourceEnt();
        } else {
            // order unknown
            logger.warn("Unkown Marshallable object order: " + orderName);
        }
        return ent;
    }

    public boolean isCopyInstanceReferers() {
        return copyInstanceReferers;
    }

    public void setCopyInstanceReferers(boolean copyInstanceReferers) {
        this.copyInstanceReferers = copyInstanceReferers;
    }

    public boolean isCopyInstanceResources() {
        return copyInstanceResources;
    }

    public void setCopyInstanceResources(boolean copyInstanceResources) {
        this.copyInstanceResources = copyInstanceResources;
    }

    public int getSequenceStep() {
        return sequenceStep;
    }

    public void setSequenceStep(int sequenceStep) {
        this.sequenceStep = sequenceStep;
    }


    public void validProject() throws ResourceException {
        if (null == getFrameworkProject() || "".equals(getFrameworkProject())) {
            throw new ResourceException("Project is not set");
        }
    }

    public void validMaprefUri() throws ResourceException {
        if (null == getMaprefUri() || "".equals(getMaprefUri())) {
            throw new ResourceException("maprefUri is not set");
        }
    }


    public boolean isCopyInstanceTransforms() {
        return copyInstanceTransforms;
    }

    public void setCopyInstanceTransforms(boolean copyInstanceTransforms) {
        this.copyInstanceTransforms = copyInstanceTransforms;
    }

    public java.util.Map getAllTagsMap() {
        return allTagsMap;
    }

    public void setAllTagsMap(java.util.Map allTagsMap) {
        this.allTagsMap = allTagsMap;
    }

    public Collection getAllTagsKeys() {
        return new TreeSet(getAllTagsMap().keySet());
    }

    public Collection getEntitySet() {
        return entitySet;
    }

    public void setEntitySet(Collection entitySet) {
        this.entitySet = entitySet;
    }

    public Map getEntityMap() {
        return entityMap;
    }

    public void setEntityMap(Map entityMap) {
        this.entityMap = entityMap;
    }

    /**
     * Parse the contents of the entitySelectedResources array,
     * where each entry is stored as "uri1^^uri2".
     *
     * @return Map from String to Collection
     */
    public java.util.Map parseEntitySelectedResources() {
        if (null == getEntitySelectedResources())
            return null;
        String[] sel = getEntitySelectedResources();
        HashMap mymap = new HashMap();
        for (int i = 0; i < sel.length; i++) {
            String r = sel[i];
            if (null == r || "".equals(r.trim())) {
                continue;
            }
            String[] parts = r.split("\\^\\^");
            if (parts.length == 2) {
                ArrayList resEnt = null;
                if (mymap.containsKey(parts[0])) {
                    resEnt = (ArrayList) mymap.get(parts[0]);
                } else {
                    resEnt = new ArrayList();
                }

                resEnt.add(parts[1]);
                mymap.put(parts[0], resEnt);
            }
        }
        return mymap;
    }

    public String[] getEntitySelectedResources() {
        return entitySelectedResources;
    }

    public void setEntitySelectedResources(String[] entitySelectedResources) {
        this.entitySelectedResources = entitySelectedResources;
    }

    /**
     * Parse the contents of the entitySelectedSingletonResourcesMap,
     * where each key entry is stored as "uri1^^type" with a value of "uri2".
     *
     * @return Map from String to Map (from String to String)
     */
    public java.util.Map parseEntitySelectedSingletonResourcesMap() {
        HashMap singletonMap = new HashMap();
        if (null == getEntitySelectedSingletonResourcesMap()) {
            return null;
        }
        Collection keys = getEntitySelectedSingletonResourcesMap().keySet();
        for (Iterator i = keys.iterator(); i.hasNext();) {
            String a = (String) i.next();
            String r = (String) getEntitySelectedSingletonResourcesMap().get(a);
            if (null == r || "".equals(r.trim())) {
                continue;
            }
            String[] parts = a.split("\\^\\^");
            if (parts.length == 2) {
                HashMap resMap = null;
                if (singletonMap.containsKey(parts[0])) {
                    resMap = (HashMap) singletonMap.get(parts[0]);
                } else {
                    resMap = new HashMap();
                }

                resMap.put(parts[1], r);
                singletonMap.put(parts[0], resMap);
            }
        }
        return singletonMap;
    }

    public Map getEntitySelectedSingletonResourcesMap() {
        return entitySelectedSingletonResourcesMap;
    }

    public void setEntitySelectedSingletonResourcesMap(Map entitySelectedSingletonResourcesMap) {
        this.entitySelectedSingletonResourcesMap = entitySelectedSingletonResourcesMap;
    }

    public String[] getSelectedReferrerTags() {
        return selectedReferrerTags;
    }

    public void setSelectedReferrerTags(String[] selectedReferrerTags) {
        this.selectedReferrerTags = selectedReferrerTags;
    }

    public String[] getSelectedResourceTags() {
        return selectedResourceTags;
    }

    public void setSelectedResourceTags(String[] selectedResourceTags) {
        this.selectedResourceTags = selectedResourceTags;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }

    public String getCancel() {
        return cancel;
    }

    public void setCancel(String cancel) {
        this.cancel = cancel;
    }

    public void setProject(String project) {
        this.project = project;
    }
}
