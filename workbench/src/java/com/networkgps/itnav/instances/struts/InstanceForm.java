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
// $Id: InstanceForm.java 9849 2010-04-02 21:23:24Z ahonor $
//
package com.networkgps.itnav.instances.struts;


import com.networkgps.itnav.colony.ColonyInputParameters;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.*;
import com.networkgps.itnav.instances.*;
import com.networkgps.itnav.struts.Form;
import org.apache.log4j.Logger;
import org.apache.struts.action.*;
import org.apache.struts.upload.FormFile;
import org.opendepo.depo.map.vocabulary.Types;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;


/**
 * /** InstanceForm ActionForm.
 * <p/>
 * This class adds a <code>validate()</code> method for the article data-entry forms.
 *
 * @author Alex Honor
 * @version $Revision: 9849 $ $Date: 2010-04-02 23:23:24 +0200 (Fri, 02 Apr 2010) $
 */
public class InstanceForm extends Form implements ColonyInputParameters {

    static Logger logger = Logger.getLogger(InstanceForm.class.getName());
    private boolean copyInstanceReferers;
    private boolean copyInstanceResources;
    private boolean copyInstanceTransforms;
    private int sequenceStep;
    private boolean resources;
    private boolean checkObjects;
    private String restrictToSubclass;
    private FormFile uploadedFile;
    private String filename;
    private String filepath;
    private boolean confirmOverwrite;
    private String colonyString;
    private boolean colonyBoolean;
    private int colonyInt;
    private float colonyFloat;
    private String historyComment;
    private String commandName;
    private String nodeName;
    private String cancel;
    /** used by UploadPackageDAVResource */
    private String selectedLocalFile;
    /** used by UploadPackageDAVResource */
    private boolean removeUploaded;

    private String contents = null;
    private Collection entitySet;
    private Map entityMap;
    private int proximityConstraint;
    private String directionConstraint;
    private boolean includeDeploymentNodeReferrers;
    /** used in the multiple resources/referrers forms.  each entry in the form "uri1^^uri2",
     * which represents that uri2 is a resource (or referrer) of uri1.
     */
    private String[] entitySelectedResources;
    /**
     * used in the multiple resources forms for singleton choices.  each entry in the form "uri1^^type^^uri2",
     * which represents that uri2
     * is a resource  of uri1, filling the singleton slot for "type".
     */
    private java.util.Map entitySelectedSingletonResourcesMap;
    private String[] selectedReferrerTags;
    private String[] selectedResourceTags;
    /**
     * Used by {@link InstancesByClass}
     */
    private boolean includeIndirectInstances;

    /**
     * Used by {@link com.networkgps.itnav.instances.AssemblyAddResource}
     */
    private boolean replaceSingletons;
    /**
     * property URI to use for certain actions
     */
    private String selectedPropertyUri;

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


    private String resourceType = null;

    public String getResourceType() {
        return this.resourceType;
    }

    public void setResourceType(String className) {
        this.resourceType = className;
    }

    private String resourceOrder = "Resource";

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

    public void setKeywordValue(String value) {
        this.keywordValue = value;
    }

    private ResourceEntity resourceEntity = new ResourceEntity(null);

    public ResourceEntity getResourceEntity() {
        final String orderName = getResourceOrder();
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
            logger.debug("InstanceForm.getResourceEntity() couldn't find ResourceEntity type for order: " + orderName);
            return this.resourceEntity;
        }

    }

    public void setResourceEntity(ResourceEntity re) {
         final String orderName = re.getResourceOrder();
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
             logger.debug("InstanceForm.setResourceEntity() couldn't find ResourceEntity type for entity: " + re.toString());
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

    private String listbox6 = null;

    public String getListbox6() {
        return listbox6;
    }

    public void setListbox6(String lb) {
        listbox6 = lb;
    }

    private String listbox7 = null;

    public String getListbox7() {
        return listbox7;
    }

    public void setListbox7(String lb) {
        listbox7 = lb;
    }

    private String listbox8 = null;

    public String getListbox8() {
        return listbox8;
    }

    public void setListbox8(String lb) {
        listbox8 = lb;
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

    public ActionErrors validate(ActionMapping mapping,
                                 HttpServletRequest request) {

        final ActionErrors errors = new ActionErrors();

        final String projectName = getFrameworkProject();


        // replacement parameters (up to 4) are allowed in resources file such as resources/itnav.properties
        if ((null == projectName) || ("".equals(projectName))) {
            errors.add(ActionErrors.GLOBAL_ERROR,
                new ActionError("errors.required", "FrameworkProject"));
        }


        return (errors);

    }


    public void reset(ActionMapping mapping, HttpServletRequest request) {
        super.reset(mapping, request);
        setCopyInstanceResources(true);
        setCopyInstanceReferers(true);
        setCopyInstanceTransforms(true);
        setSequenceStep(0);
        setEntitySet(new ArrayList());
        setEntityMap(new HashMap());
        setEntitySelectedResources(new String[0]);
        setEntitySelectedSingletonResourcesMap(new HashMap());
        setUploadedFile(null);
        setFilename(null);
        setFilepath(null);
        setConfirmOverwrite(false);
        setSelectedLocalFile(null);
        setRemoveUploaded(true);
        setDirectionConstraint(null);
        setProximityConstraint(0);
        setIncludeDeploymentNodeReferrers(true);


        setFrameworkProject(null);
        setResourceName(null);
        setMaprefUri(null);
        setResourceType(null);
        setSelectedPropertyUri(null);

    }

    /**
     * Describe <code>processColonyInput</code> method here.
     *
     * @param bean a <code>Marshallable</code> value
     */
    public void processColonyInput(Marshallable bean) {
        logger.debug("marshallable bean has class: " + bean.getClass().getName());
        if (bean instanceof SettingEntImpl) {
            SettingEntImpl sei = (SettingEntImpl) bean;
            setFrameworkProject(sei.getFrameworkProject());
            setDescription(sei.getDescription());
            setResourceName(sei.getName());
            setResourceType(sei.getType());
            SettingEntity res = new SettingEntity(sei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(sei.getMaprefUri());
            res.setProject(sei.getFrameworkProject());
            res.setComment(sei.getComment());
            res.setDescription(sei.getDescription());
            res.setResourceName(sei.getName());
            res.setResourceType(sei.getType());
            res.setSettingType(sei.getSettingType());
            res.setSettingValue(sei.getSettingValue());
            res.setAuthor(sei.getAuthor());
            setMaprefUri(sei.getMaprefUri());
            setSettingEntity(res);
            setResourceEntity(res);
            setSelectedReferrerTags((String[]) sei.getSelectedReferrerTags()
                .toArray(new String[sei.getSelectedReferrerTags().size()]));
        } else if (bean instanceof CommandEntImpl) {
            CommandEntImpl sei = (CommandEntImpl) bean;
            setFrameworkProject(sei.getFrameworkProject());
            setDescription(sei.getDescription());
            setResourceName(sei.getName());
            setResourceType(sei.getType());
            CommandEntity res = new CommandEntity(sei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(sei.getMaprefUri());
            res.setProject(sei.getFrameworkProject());
            res.setComment(sei.getComment());
            res.setDescription(sei.getDescription());
            res.setResourceName(sei.getName());
            res.setResourceType(sei.getType());
            res.setExecutionString(sei.getExecutionString());
            res.setArgumentString(sei.getArgumentString());
            res.setAuthor(sei.getAuthor());
            setMaprefUri(sei.getMaprefUri());
            setCommandEntity(res);
            setResourceEntity(res);
        } else if (bean instanceof NodeEntImpl) {
            NodeEntImpl nei = (NodeEntImpl) bean;
            setFrameworkProject(nei.getFrameworkProject());
            setDescription(nei.getDescription());
            setResourceName(nei.getName());
            setResourceType(nei.getType());
            NodeEntity res = new NodeEntity(nei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(nei.getMaprefUri());
            res.setProject(nei.getFrameworkProject());
            res.setComment(nei.getComment());
            res.setDescription(nei.getDescription());
            res.setResourceName(nei.getName());
            res.setResourceType(nei.getType());
            res.setOsFamily(nei.getOsFamily());
            res.setOsName(nei.getOsName());
            res.setOsArch(nei.getOsArch());
            res.setOsVersion(nei.getOsVersion());
            res.setHostname(nei.getHostname());
            res.setCtlBase(nei.getCtlBase());
            res.setCtlHome(nei.getCtlHome());
            res.setCtlUsername(nei.getCtlUsername());
            res.setCtlPassword(nei.getCtlPassword());
            res.setAuthor(nei.getAuthor());
            setIncludeSelectedResources(true); // don't lose existing child resources!
            setMaprefUri(nei.getMaprefUri());
            setNodeEntity(res);
            setResourceEntity(res);
            res.setResourceTags((String[]) nei.getSelectedResourceTags()
                .toArray(new String[nei.getSelectedResourceTags().size()]));
            setSelectedResourceTags((String[]) nei.getSelectedResourceTags()
                .toArray(new String[nei.getSelectedResourceTags().size()]));
            setSelectedReferrerTags((String[]) nei.getSelectedReferrerTags()
                .toArray(new String[nei.getSelectedReferrerTags().size()]));
        } else if (bean instanceof PackageEntImpl) {
            PackageEntImpl pei = (PackageEntImpl) bean;
            setFrameworkProject(pei.getFrameworkProject());
            setDescription(pei.getDescription());
            setResourceName(pei.getName());
            setResourceType(pei.getType());
            PackageEntity res = new PackageEntity(pei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(pei.getMaprefUri());
            res.setProject(pei.getFrameworkProject());
            res.setComment(pei.getComment());
            res.setDescription(pei.getDescription());
            res.setResourceName(pei.getName());
            res.setResourceType(pei.getType());
            res.setPackageFilename(pei.getPackageFilename());
            res.setPackageFiletype(pei.getPackageFiletype());
            res.setPackageBase(pei.getPackageBase());
            res.setPackageVersion(pei.getPackageVersion());
            res.setPackageRelease(pei.getPackageRelease());
            res.setPackageArch(pei.getPackageArch());
            res.setPackageVendor(pei.getPackageVendor());
            res.setPackageBuildtime(pei.getPackageBuildtime());
            res.setPackageRestart(pei.getPackageRestart());
            res.setPackageInstallRoot(pei.getPackageInstallRoot());
            res.setPackageRepoURL(pei.getPackageRepoURL());
            res.setPackageReleaseTag(pei.getPackageReleaseTag());
            res.setPackageInstallRank(pei.getPackageInstallRank());            
            res.setAuthor(pei.getAuthor());
            String[] srUriArray = (String[]) pei.getSelectedResources()
                .toArray(new String[pei.getSelectedResources().size()]);
            res.setSelectedResources(srUriArray);
            setIncludeSelectedResources(pei.getIncludeExistingResources()); // don't lose existing child resources!
            setMaprefUri(pei.getMaprefUri());
            setPackageEntity(res);
            setResourceEntity(res);
            res.setResourceTags((String[]) pei.getSelectedResourceTags()
                .toArray(new String[pei.getSelectedResourceTags().size()]));
            setSelectedResourceTags((String[]) pei.getSelectedResourceTags()
                .toArray(new String[pei.getSelectedResourceTags().size()]));
            setSelectedReferrerTags((String[]) pei.getSelectedReferrerTags()
                .toArray(new String[pei.getSelectedReferrerTags().size()]));
        } else if (bean instanceof DeploymentEntImpl) {
            DeploymentEntImpl dei = (DeploymentEntImpl) bean;
            setFrameworkProject(dei.getFrameworkProject());
            setDescription(dei.getDescription());
            setResourceName(dei.getName());
            setResourceType(dei.getType());
            DeploymentEntity res = new DeploymentEntity(dei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(dei.getMaprefUri());
            res.setProject(dei.getFrameworkProject());
            res.setComment(dei.getComment());
            res.setDescription(dei.getDescription());
            res.setResourceName(dei.getName());
            res.setResourceType(dei.getType());
            res.setAuthor(dei.getAuthor());
            logger.debug("found basedir value to be: " + dei.getBasedir());
            res.setControllerModuleUri(dei.getControllerModuleUri());
            res.setBasedir(dei.getBasedir());
            res.setInstallRoot(dei.getInstallRoot());
            res.setStartupRank(dei.getStartupRank());
            res.setManagesDeployments(dei.getManagesDeployments());
            logger.debug("# selectedresources: " + dei.getSelectedResources().size());
            String[] srUriArray = (String[]) dei.getSelectedResources()
                .toArray(new String[dei.getSelectedResources().size()]);
            res.setSelectedResources(srUriArray);
            setIncludeSelectedResources(dei.getIncludeExistingResources()); // don't lose existing child resources!
            setMaprefUri(dei.getMaprefUri());
            setDeploymentEntity(res);
            setResourceEntity(res);
            res.setResourceTags((String[]) dei.getSelectedResourceTags()
                .toArray(new String[dei.getSelectedResourceTags().size()]));
            setSelectedResourceTags((String[]) dei.getSelectedResourceTags()
                .toArray(new String[dei.getSelectedResourceTags().size()]));
            setSelectedReferrerTags((String[]) dei.getSelectedReferrerTags()
                .toArray(new String[dei.getSelectedReferrerTags().size()]));
        } else if (bean instanceof AssemblyEntImpl) {
            AssemblyEntImpl aei = (AssemblyEntImpl) bean;
            setFrameworkProject(aei.getFrameworkProject());
            setDescription(aei.getDescription());
            setResourceName(aei.getName());
            setResourceType(aei.getType());
            AssemblyEntity res = new AssemblyEntity(aei.getMaprefUri());
            setResourceOrder(res.getResourceOrder());
            res.setMaprefUri(aei.getMaprefUri());
            res.setProject(aei.getFrameworkProject());
            res.setComment(aei.getComment());
            res.setDescription(aei.getDescription());
            res.setResourceName(aei.getName());
            res.setResourceType(aei.getType());
            res.setAuthor(aei.getAuthor());
            logger.debug("# selectedresources: " + aei.getSelectedResources().size());
            String[] srUriArray = (String[]) aei.getSelectedResources()
                .toArray(new String[aei.getSelectedResources().size()]);
            res.setSelectedResources(srUriArray);
            setIncludeSelectedResources(aei.getIncludeExistingResources()); // don't lose existing child resources!
            setMaprefUri(aei.getMaprefUri());
            setAssemblyEntity(res);
            setResourceEntity(res);
            res.setResourceTags((String[]) aei.getSelectedResourceTags()
                .toArray(new String[aei.getSelectedResourceTags().size()]));
            setSelectedResourceTags((String[]) aei.getSelectedResourceTags()
                .toArray(new String[aei.getSelectedResourceTags().size()]));
            setSelectedReferrerTags((String[]) aei.getSelectedReferrerTags()
                .toArray(new String[aei.getSelectedReferrerTags().size()]));
        } else if (bean instanceof ResourceEntImpl) {
            logger.info("Defaulting to ResourceEntImpl");
            ResourceEntImpl rei = (ResourceEntImpl) bean;
            setFrameworkProject(rei.getFrameworkProject());
            setMaprefUri(rei.getMaprefUri());
            setResourceName(rei.getName());
            setResourceType(rei.getType());
            ResourceEntity res = new ResourceEntity(rei.getMaprefUri());
            res.setMaprefUri(rei.getMaprefUri());
            res.setProject(rei.getFrameworkProject());
            res.setComment(rei.getComment());
            res.setAuthor(rei.getAuthor());
            if(null!=rei.getSelectedReferrerTags()){
                setSelectedResourceTags((String[]) rei.getSelectedResourceTags()
                    .toArray(new String[rei.getSelectedResourceTags().size()]));
            }
            setSelectedReferrerTags((String[]) rei.getSelectedReferrerTags()
                .toArray(new String[rei.getSelectedReferrerTags().size()]));
            setResourceEntity(res);
        }else if(bean instanceof Wrapper){
            Wrapper wrapper = (Wrapper) bean;
            if(wrapper.stringType()){
                setColonyString(wrapper.stringValue());
            }else if(wrapper.booleanType()){
                setColonyBoolean(wrapper.booleanValue());
            }else if(wrapper.floatType()){
                setColonyFloat(wrapper.floatValue());
            }else if(wrapper.intType()){
                setColonyInt(wrapper.intValue());
            }
        }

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

    public boolean isCopyInstanceTransforms() {
        return copyInstanceTransforms;
    }

    public void setCopyInstanceTransforms(boolean copyInstanceTransforms) {
        this.copyInstanceTransforms = copyInstanceTransforms;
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

    public String[] getEntitySelectedResources() {
        return entitySelectedResources;
    }

    public void setEntitySelectedResources(String[] entitySelectedResources) {
        this.entitySelectedResources = entitySelectedResources;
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

    public boolean isResources() {
        return resources;
    }

    public void setResources(boolean resources) {
        this.resources = resources;
    }

    public boolean isCheckObjects() {
        return checkObjects;
    }

    public void setCheckObjects(boolean checkObjects) {
        this.checkObjects = checkObjects;
    }

    public String getRestrictToSubclass() {
        return restrictToSubclass;
    }

    public void setRestrictToSubclass(String restrictToSubclass) {
        this.restrictToSubclass = restrictToSubclass;
    }

    public boolean isIncludeIndirectInstances() {
        return includeIndirectInstances;
    }

    public void setIncludeIndirectInstances(boolean includeIndirectInstances) {
        this.includeIndirectInstances = includeIndirectInstances;
    }

    public FormFile getUploadedFile() {
        return uploadedFile;
    }

    public void setUploadedFile(FormFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getFilepath() {
        return filepath;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    public boolean isConfirmOverwrite() {
        return confirmOverwrite;
    }

    public void setConfirmOverwrite(boolean confirmOverwrite) {
        this.confirmOverwrite = confirmOverwrite;
    }

    public String getColonyString() {
        return colonyString;
    }

    public void setColonyString(String colonyString) {
        this.colonyString = colonyString;
    }

    public boolean isColonyBoolean() {
        return colonyBoolean;
    }

    public void setColonyBoolean(boolean colonyBoolean) {
        this.colonyBoolean = colonyBoolean;
    }

    public int getColonyInt() {
        return colonyInt;
    }

    public void setColonyInt(int colonyInt) {
        this.colonyInt = colonyInt;
    }

    public float getColonyFloat() {
        return colonyFloat;
    }

    public void setColonyFloat(float colonyFloat) {
        this.colonyFloat = colonyFloat;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }

    public boolean isReplaceSingletons() {
        return replaceSingletons;
    }

    public void setReplaceSingletons(boolean replaceSingletons) {
        this.replaceSingletons = replaceSingletons;
    }

    public String getSelectedPropertyUri() {
        return selectedPropertyUri;
    }

    public void setSelectedPropertyUri(String selectedPropertyUri) {
        this.selectedPropertyUri = selectedPropertyUri;
    }

    private java.util.Map attributesValuesMap;

    public void setattributesValuesMap(final java.util.Map attributesValuesMap) {
        this.attributesValuesMap = attributesValuesMap;
    }

    public java.util.Map getAttributesValuesMap() {
        return attributesValuesMap;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public String getSelectedLocalFile() {
        return selectedLocalFile;
    }

    public void setSelectedLocalFile(String selectedLocalFile) {
        this.selectedLocalFile = selectedLocalFile;
    }

    public boolean isRemoveUploaded() {
        return removeUploaded;
    }

    public void setRemoveUploaded(boolean removeUploaded) {
        this.removeUploaded = removeUploaded;
    }

    public String getCancel() {
        return cancel;
    }

    public void setCancel(String cancel) {
        this.cancel = cancel;
    }

    public int getProximityConstraint() {
        return proximityConstraint;
    }

    public void setProximityConstraint(int proximityConstraint) {
        this.proximityConstraint = proximityConstraint;
    }

    public String getDirectionConstraint() {
        return directionConstraint;
    }

    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint = directionConstraint;
    }

    public boolean isIncludeDeploymentNodeReferrers() {
        return includeDeploymentNodeReferrers;
    }

    public void setIncludeDeploymentNodeReferrers(boolean includeDeploymentNodeReferrers) {
        this.includeDeploymentNodeReferrers = includeDeploymentNodeReferrers;
    }
}
