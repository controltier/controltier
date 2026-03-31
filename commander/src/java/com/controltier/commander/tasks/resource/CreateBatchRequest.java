/*
 * BatchRequest.java
 * 
 * User: greg
 * Created: Sep 14, 2006 8:01:53 PM
 * $Id: CreateBatchRequest.java 9987 2010-05-16 21:57:04Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import org.apache.tools.ant.Task;
import org.apache.tools.ant.BuildException;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.util.BatchRequestSet;


/**
 * CreateBatchRequest creates a batch request object and stores it with the given Id.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9987 $
 * @ant.task name="create-batch-request"
 */
public class CreateBatchRequest extends Task{
    private String id;
    private String framworkProject;
    private String comment = "";

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFrameworkProject() {
        return framworkProject;
    }


    public void setFrameworkProject(String project) {
        this.framworkProject = project;
    }

    public void setDepot(final String project) {
        setFrameworkProject(project);
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void execute() throws BuildException {
        validateAttributes();

        BatchRequestSet requestSet = new BatchRequestSet();
        getProject().addReference(getId(), requestSet);
    }

    public void validateAttributes() throws CtlException{
        if(null==getId()){
            throw new CtlException("id required");
        }
        if(null==getFrameworkProject()){
            throw new CtlException("framworkProject required");
        }
        if(null==getComment()){
            throw new CtlException("comment required");
        }
    }
}
