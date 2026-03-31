/*
 * AddBatchParameters.java
 * 
 * User: greg
 * Created: Sep 17, 2006 2:05:23 PM
 * $Id: AddBatchParameters.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.types.EntityParameter;
import com.controltier.commander.types.PropertiesParameter;
import com.controltier.commander.types.Resource;
import com.controltier.commander.types.StringParameter;
import com.networkgps.itnav.colony.util.BatchRequest;
import com.controltier.ctl.CtlException;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Task;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * AddBatchParameters adds parameters to a predefined batch operation.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="add-batch-parameters"
 */
public class AddBatchParameters extends Task{
    private ArrayList parameters = new ArrayList();
private String operationId;

    public void addStringParameter(StringParameter sparam) {
        parameters.add(sparam);
    }

    public void addPropertiesParameter(PropertiesParameter pparam) {
        parameters.add(pparam);
    }

    public void validateAttributes() throws CtlException {
        if (parameters.size()<1) {
            throw new CtlException("One or more parameters required");
        }
        if(null==getOperationId()){
            throw new CtlException("operationId is required");
        }
        Object o = getProject().getReference(getOperationId());
        if (null == o) {
            throw new CtlException("refid 'operationId' is not valid");
        }
        if (!(o instanceof BatchRequest)) {
            throw new CtlException("reference is not valid BatchRequest");
        }

    }

    public void execute() throws BuildException {
        validateAttributes();
        Object o = getProject().getReference(getOperationId());
        BatchRequest request = (BatchRequest) o;
        addParametersBatchRequest(request);
    }

    private void addParametersBatchRequest(BatchRequest request) {

        for (Iterator i = parameters.iterator(); i.hasNext();) {
            Object o = i.next();
            if (o instanceof StringParameter) {
                request.addParameter(((StringParameter) o).getValue());
            } else if (o instanceof PropertiesParameter) {
                request.addParameter(((PropertiesParameter) o).getProperties());
            } else if (o instanceof EntityParameter) {
                request.addParameter(((EntityParameter) o).getProperties());
            }
        }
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

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }
}
