/*
 * BatchRequest.java
 * 
 * User: greg
 * Created: Sep 13, 2006 2:00:15 PM
 * $Id: BatchRequestSet.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.util;


import org.apache.log4j.Logger;
import org.opendepo.utils.PropertiesUtil;

import java.util.ArrayList;
import java.util.Properties;
import java.util.Iterator;
import java.util.Collection;


/**
 * BatchRequestSet contains a sequence of BatchRequest objects.  It can serialize the requests as Properties format, and
 * deserialize a BatchRequestSet from Properties format.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class BatchRequestSet {
    public static Logger logger = Logger.getLogger(BatchRequestSet.class);
    private int refcounter = 0;
    private ArrayList requests;
    public static final String BATCH_PROPS_PREFIX = "batch.request.";

    /**
     * Create new BatchRequestSet
     */
    public BatchRequestSet() {
        requests = new ArrayList();
    }

    /**
     * Add a BatchRequest to the Set.
     * @param req
     */
    public void addRequest(BatchRequest req) {
        getRequests().add(req);
    }

    /**
     * Create a BatchRequestSet from a set of Properties.
     * @param input
     * @return
     */
    public static BatchRequestSet fromProperties(Properties input) {
        /**
        batch.requests.count: holds the number of batch requests N
        batch.request.X.operation: holds the operation of request number <i>X</i> (from 0 to N-1)
        batch.request.X.parameters.count: the number of parameters P for request number <i>X</i>
        batch.request.X.parameter.Y: the type of parameter number <i>Y</i> (from 0 to P-1) for request <i>X</i>

        if the parameter type is "string" then:
            batch.request.X.parameter.Y.value: the string value
        if the parameter type is "properties" then:
            all properties prefixed with "batch.request.X.parameter.Y." are the input properties of parameter Y.

        */
        BatchRequestSet reqset = new BatchRequestSet();
        String countstr = input.getProperty("batch.requests.count");
        int reqcount = 0;
        if (null != countstr) {
            reqcount = Integer.parseInt(countstr);
        } else {
            logger.warn("BatchRequestSet.fromProperties: batch.requests.count property not found");
        }
        for (int i = 0; i < reqcount; i++) {
            String operation = input.getProperty(BATCH_PROPS_PREFIX + i + ".operation");
            if (null == operation) {
                logger.error("BatchRequestSet.fromProperties: request " + i + ", operation property not found");
                continue;
            }
            int paramcount = 0;
            String pcountstr = input.getProperty(BATCH_PROPS_PREFIX + i + ".parameters.count");
            if (null == pcountstr) {
                logger.warn("BatchRequestSet.fromProperties: request " + i + ", parameters.count property not found");
            } else {
                paramcount = Integer.parseInt(pcountstr);
            }
            BatchRequest request = new BatchRequest(operation);
            for (int j = 0; j < paramcount; j++) {
                String paramsprefix = BATCH_PROPS_PREFIX + i + ".parameter." + j;
                String ptype = input.getProperty(paramsprefix);
                if (null == ptype) {
                    logger.error("BatchRequestSet.fromProperties: request " + i + ", parameter " + j + ", not found");
                    continue;
                } else if ("string".equals(ptype)) {
                    String paramvalue = input.getProperty(paramsprefix + ".value");
                    if (null == paramvalue) {
                        logger.error("BatchRequestSet.fromProperties: request " + i + ", parameter " + j
                                     + ", string value not found");
                        continue;

                    }
                    request.addParameter(paramvalue);
                } else if ("properties".equals(ptype)) {

                    PropertiesUtil.Producer pread = new PropertiesUtil.PrefixProducer(input, paramsprefix + ".");
                    Properties paramprops = pread.readProperties();
                    request.addParameter(paramprops);
                } else {
                    logger.warn("BatchRequestSet.fromProperties: request " + i + ", parameter " + j
                                + ",unrecognized parameter type: "
                                + ptype);
                }

            }
            reqset.addRequest(request);


        }
        return reqset;
    }

    /**
     * Convert this BatchRequestSet into Properties data.
     * @return
     */
    public Properties toProperties() {

        Properties props = new Properties();
        int reqcounter = 0;
        props.setProperty("batch.requests.count", getRequests().size() + "");
        for (Iterator i = getRequests().iterator(); i.hasNext(); reqcounter++) {

            BatchRequest request = (BatchRequest) i.next();

            props.put(BATCH_PROPS_PREFIX + reqcounter + ".operation", request.getOperation());
            Collection params = request.getParameters();
            props.put(BATCH_PROPS_PREFIX + reqcounter + ".parameters.count", params.size() + "");
            int paramcounter = 0;
            String paramsprefix = BATCH_PROPS_PREFIX + reqcounter + ".parameter.";
            for (Iterator j = params.iterator(); j.hasNext(); paramcounter++) {

                Object o = (Object) j.next();
                if (o instanceof String) {
                    props.setProperty(paramsprefix + paramcounter, "string");
                    props.setProperty(paramsprefix + paramcounter + ".value", (String) o);
                } else if (o instanceof Properties) {

                    props.put(paramsprefix + paramcounter, "properties");
                    PropertiesUtil.Adder pa = new PropertiesUtil.PrefixAdder(props, paramsprefix + paramcounter + ".");
                    pa.addProperties((Properties) o);

                }

            }
        }
        return props;
    }

    /**
     * Return the collection of BatchRequests.
     * @return
     */
    public ArrayList getRequests() {
        return requests;
    }

    public String toString() {
        return "BatchRequestSet{" +
               "requests=" + requests +
               "}";
    }


}
