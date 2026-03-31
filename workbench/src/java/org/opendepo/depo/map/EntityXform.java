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
 * EntityXform.java
 * 
 * User: greg
 * Created: Mar 10, 2004 4:32:02 PM
 * $Id: EntityXform.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Date;


/**
 * EntityXform is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class EntityXform implements Xform, XformRevision {
    private InstanceRef target;
    private DocRef outputDoc;
    private String outputType;
    private DocRef templateDoc;
    private String templateType;
    private Constraint constraint;
    private RevNum templateRevNum;
    private String maprefUri;
    private RevNum targetRevNum;
    private ExtMap knowledgeMap;
    private String author;
    private Date creationDate;
    private String description;
    private Revis revision;


    public EntityXform(InstanceRef target,
                       DocRef output,
                       String outputType,
                       DocRef template,
                       String templateType,
                       Constraint constraint,
                       ExtMap knowledgeMap,
                       String author,
                       Date creationDate,
                       String description, boolean isManagementView) {
        
        this.setAuthor(author);
        this.setCreationDate(creationDate);
        this.setTarget(target);
        this.setOutputDoc(output);
        this.setOutputType(outputType);
        this.setTemplateDoc(template);
        this.setTemplateType(templateType);
        this.setConstraint(constraint);
        this.setKnowledgeMap(knowledgeMap);
        this.setDescription(description);
        this.setManagementView(isManagementView);
    }

    /**
     * Create an EntityXform with a revision
     * @see {@link #EntityXform(org.opendepo.depo.map.InstanceRef, org.opendepo.depo.map.DocRef, java.lang.String, org.opendepo.depo.map.DocRef, java.lang.String, org.opendepo.depo.map.Constraint, org.opendepo.depo.map.ExtMap, java.lang.String, java.util.Date, java.lang.String, boolean)}
     * @param revision the revision this entity represents
     */
    public EntityXform(InstanceRef target,
                       DocRef output,
                       String outputType,
                       DocRef template,
                       String templateType,
                       Constraint constraint,
                       ExtMap knowledgeMap,
                       String author,
                       Date creationDate,
                       String description,
                       Revis revision) {
        this(target,
             output,
             outputType,
             template,
             templateType,
             constraint,
             knowledgeMap,
             author,
             creationDate,
             description, false);
        this.setRevision(revision);
    }

    public InstanceRef getTarget() {
        return target;
    }

    public void setTarget(InstanceRef target) {
        this.target = target;
    }

    public DocRef getOutputDoc() {
        return outputDoc;
    }

    public void setOutputDoc(DocRef outputDoc) {
        this.outputDoc = outputDoc;
    }

    public String getOutputType() {
        return outputType;
    }

    public void setOutputType(String outputType) {
        this.outputType = outputType;
    }

    public DocRef getTemplateDoc() {
        return templateDoc;
    }

    public void setTemplateDoc(DocRef templateDoc) {
        this.templateDoc = templateDoc;
    }

    public String getTemplateType() {
        return templateType;
    }

    public void setTemplateType(String templateType) {
        this.templateType = templateType;
    }

    public Constraint getConstraint() {
        return constraint;
    }


    public void setConstraint(Constraint constraint) {
        this.constraint = constraint;
    }

    public RevNum getTemplateRevNum() {
        return templateRevNum;
    }

    public Instance getTargetInstance() throws DepoException{
        return getKnowledgeMap().getInstance(getTarget());
    }

    public void setTemplateRevNum(RevNum templateRevNum) {
        this.templateRevNum = templateRevNum;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }

    /**
     * @return the Doc instance for the output file
     */
    public Doc getOutput() throws DepoException{
        return getKnowledgeMap().getDoc(Utility.fullpathFromDoc(getOutputDoc()));
    }

    public Doc getTemplate() throws DepoException{
        return getKnowledgeMap().getDoc(Utility.fullpathFromDoc(getTemplateDoc()));
    }

    public void setKnowledgeMap(ExtMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public RevNum getTargetRevNum() {
        return targetRevNum;
    }

    public void setTargetRevNum(RevNum targetRevNum) {
        this.targetRevNum = targetRevNum;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }

    public boolean isManagementView() {
         return isManagementView;
     }

     public void setManagementView(boolean managementView) {
         isManagementView = managementView;
     }

     private boolean isManagementView;

}
