/*
 * Batch.java
 * 
 * User: greg
 * Created: Sep 13, 2006 6:06:40 PM
 * $Id: PerformBatchRequest.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.BatchOperation;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.util.BatchRequestSet;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;


/**
 * PerformBatchRequest task performs a batch request by sending it to the server.  The batch operations and their
 * parameters can either be embedded elements, or the request can be defined earlier via the {@link CreateBatchRequest} task and the
 * refId specified in the "requestId" attribute.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="perform-batch-request"
 */
public class PerformBatchRequest extends CommanderTaskBase {


    static Logger logger = Logger.getLogger(ResourceRemove.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/BatchRequest";

    private ArrayList requests=new ArrayList();
    private String resultproperty;

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if(null==getRequestId() && 0==requests.size()){
            if(null==getProject().getProperty("test.batch.loadfile")){
                throw new CtlException("Either requestId attribute, or embedded requests are required");
            }
        }
        if(null!=getRequestId() && requests.size()>0){
            throw new CtlException("Only requestId or embedded requests are allowed");
        }
    }

    private String requestId;

    public void add(BatchOperation operation){
        requests.add(operation);
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        this.validateAttributes();


        BatchRequestSet requestSet = null;

        if(null==getRequestId()){
            requestSet = new BatchRequestSet();

            for (Iterator i = requests.iterator(); i.hasNext();) {
                BatchOperation operation = (BatchOperation) i.next();
                requestSet.addRequest(operation.toBatchRequest());
            }
        }else if(null!=getRequestId()){
            Object o = getProject().getReference(getRequestId());
            if(!(o instanceof BatchRequestSet)){
                throw new CtlException("The reference 'requestId' is not a BatchRequestSet");
            }
            requestSet = (BatchRequestSet) o;
        }

        Properties props = requestSet.toProperties();
        if(getProject().getProperty("test.batch.loadfile")!=null){
            String filename = getProject().getProperty("test.batch.loadfile");
            logger.debug("Loading batch props from file: " + filename);
            props = new Properties();
            try {
                FileInputStream fis = new FileInputStream(new File(filename));
                try {
                    props.load(fis);
                } finally {
                    if (null != fis) {
                        fis.close();
                    }
                }
            } catch (IOException e) {
                throw new CtlException("failed: " + e.getMessage(), e);
            }
        }

        if(getProject().getProperty("test.batch.dumpfile")!=null) {
            String filename = getProject().getProperty("test.batch.dumpfile");
            logger.debug("Dumping batch props to file: " + filename);
            try {
                props.store(new FileOutputStream(new File(filename)), null);
            } catch (IOException e) {
                throw new CtlException("Failed: " + e.getMessage(), e);
            }

            return;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream(2048);
        try {
            props.store(baos, null);
        } catch (IOException e) {
            throw new CtlException("Error generating Properties string: " + e.getMessage(), e);
        }

        String propsString;
        try {
            propsString= URLEncoder.encode(baos.toString("ISO-8859-1"), "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            throw new CtlException("Encoding exception: " + e.getMessage(), e);
        }
        logger.info(propsString);



        Wrapper send = new Wrapper(propsString);
        HashMap params = new HashMap();
        params.put("project", getFrameworkProject());
        params.put("historyComment", getComment());
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, params, send);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {

                    if (wrap.booleanValue()) {
                        logger.info(getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else if(isFailonerror()){
                        throw new CtlException("Failed performing batch request. "
                                                   + "response: " + getResponseMessage());
                    }else {
                        logger.error(getResponseMessage());
                        setResponse(RESULT_FAILURE_CODE);
                    }
                }
            } else {
                if(isFailonerror()){
                    throw new CtlException("Unexpected result type received from server: "
                                           + result.getClass());
                }else{
                    logger.error("Unexpected result type received from server: "
                                 + result.getClass());
                    setResponse(RESULT_FAILURE_CODE);
                }
            }
        } else {
            if(isFailonerror()){
                throw new CtlException("Empty result from batch request");
            } else {
                logger.error("Empty result from batch request");
                setResponse(RESULT_FAILURE_CODE);
            }
        }
    }

    public String getResultproperty() {
        return resultproperty;
    }

    public void setResultproperty(String resultproperty) {
        this.resultproperty = resultproperty;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
