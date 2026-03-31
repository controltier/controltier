/*
 * AddBatchOperation.java
 * 
 * User: greg
 * Created: Sep 14, 2006 8:11:10 PM
 * $Id: AddBatchOperation.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.ctl.CtlException;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Task;
import com.networkgps.itnav.colony.util.BatchRequestSet;
import com.networkgps.itnav.colony.util.BatchRequest;
import com.controltier.commander.types.StringParameter;
import com.controltier.commander.types.PropertiesParameter;
import com.controltier.commander.types.EntityParameter;
import com.controltier.commander.types.Resource;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * AddBatchOperation task adds a batch operation to a predefined batch request.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="add-batch-operation"
 */
public class AddBatchOperation extends Task{
    private String name;
    private String requestId;
    private ArrayList parameters = new ArrayList();

    public void validateAttributes() throws CtlException{
        if(null==getName()){
            throw new CtlException("name required");
        }
        if (null==getRequestId()){
            throw new CtlException("requestId required");
        }
    }
    public void execute() throws BuildException {
        validateAttributes();
        Object o = getProject().getReference(getRequestId());
        if(null==o){
            throw new CtlException("refid 'requestid' is not valid");
        }
        if(!(o instanceof BatchRequestSet)){
            throw new CtlException("reference is not valid BatchRequestSet");
        }
        BatchRequestSet set = (BatchRequestSet) o;
        set.addRequest(toBatchRequest());
        

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void addStringParameter(StringParameter sparam) {
        parameters.add(sparam);
    }

    public void addPropertiesParameter(PropertiesParameter pparam) {
        parameters.add(pparam);
    }


    public BatchRequest toBatchRequest() {
        BatchRequest request = new BatchRequest(getName());
        for (Iterator i = parameters.iterator(); i.hasNext();) {
            Object o = i.next();
            if (o instanceof StringParameter) {
                request.addParameter(((StringParameter) o).getValue());
            } else if (o instanceof PropertiesParameter) {
                request.addParameter(((PropertiesParameter) o).getProperties());
            } else if (o instanceof EntityParameter) {
                ((EntityParameter) o).validate();
                ((EntityParameter) o).setProject(getProject());
                request.addParameter(((EntityParameter) o).getProperties());
            }
        }
        return request;
    }


    public Resource createSetting() throws CtlException {
        EntityParameter param = new EntityParameter();
        parameters.add(param);
        return param.createSetting();
    }

    public Resource createNode() throws CtlException {
        EntityParameter param = new EntityParameter();
        parameters.add(param);
        return param.createNode();
    }

    public Resource createPackage() throws CtlException {
        EntityParameter param = new EntityParameter();
        //param.setProject(getProject());
        parameters.add(param);
        return param.createPackage();
    }

    public Resource createAssembly() throws CtlException {
        EntityParameter param = new EntityParameter();
        parameters.add(param);
        return param.createAssembly();
    }

    public Resource createDeployment() throws CtlException {
        EntityParameter param = new EntityParameter();

        parameters.add(param);
        return param.createDeployment();
    }
}
