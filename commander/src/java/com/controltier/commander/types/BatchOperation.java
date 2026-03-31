/*
 * BatchRequest.java
 * 
 * User: greg
 * Created: Sep 14, 2006 2:33:04 PM
 * $Id: BatchOperation.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.networkgps.itnav.colony.util.BatchRequest;
import com.controltier.ctl.CtlException;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * BatchOperation type can be embedded in a PerformBatchOperation or CreateBatchOperation task. 
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 * @ant.type name="batch-operation"
 */
public class BatchOperation {
    private String name;
    private ArrayList parameters = new ArrayList();


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addStringParameter(StringParameter sparam){
        parameters.add(sparam);
    }

    public void addPropertiesParameter(PropertiesParameter pparam){
        parameters.add(pparam);
    }

    public void validateAttributes() throws CtlException{
        if(null==getName()){
            throw new CtlException("BatchOperation requires 'name' attribute");
        }

    }

    public BatchRequest toBatchRequest(){
        BatchRequest request = new BatchRequest(getName());
        for (Iterator i = parameters.iterator(); i.hasNext();) {
            Object o = i.next();
            if(o instanceof StringParameter){
                request.addParameter(((StringParameter) o).getValue());
            }else if(o instanceof PropertiesParameter){
                request.addParameter(((PropertiesParameter) o).getProperties());
            } else if (o instanceof EntityParameter) {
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
