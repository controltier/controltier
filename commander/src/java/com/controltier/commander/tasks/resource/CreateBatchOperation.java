/*
 * CreateBatchOperation.java
 * 
 * User: greg
 * Created: Sep 17, 2006 2:00:04 PM
 * $Id: CreateBatchOperation.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Task;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.util.BatchRequestSet;
import com.networkgps.itnav.colony.util.BatchRequest;


/**
 * CreateBatchOperation creates a batch operation with a given Id and attaches it to a given requestId from a BatchRequestSet created earlier
 * via the {@link CreateBatchRequest} task.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="create-batch-operation"
 */
public class CreateBatchOperation extends Task{
    public void execute() throws BuildException {
        validateAttributes();

        Object o = getProject().getReference(getRequestid());
        if (null == o) {
            throw new CtlException("refid 'requestid' is not valid");
        }
        if (!(o instanceof BatchRequestSet)) {
            throw new CtlException("reference is not valid BatchRequestSet");
        }
        BatchRequestSet set = (BatchRequestSet) o;
        BatchRequest request = new BatchRequest(getName());
        set.addRequest(request);
        getProject().addReference(getId(), request);

    }

    private void validateAttributes() {
        if(null==getId()){
            throw new CtlException("id is required");
        }
        if (null==getRequestid()){
            throw new CtlException("requestid is required");
        }
        if(null==getName()){
            throw new CtlException("name is required");
        }
    }

    private String id;
    private String requestid;
    private String name;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRequestid() {
        return requestid;
    }

    public void setRequestid(String requestid) {
        this.requestid = requestid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
