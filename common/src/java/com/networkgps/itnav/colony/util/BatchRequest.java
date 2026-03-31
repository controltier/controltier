/*
 * BatchRequest.java
 * 
 * User: greg
 * Created: Sep 13, 2006 2:01:38 PM
 * $Id: BatchRequest.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.util;


import java.util.*;


/**
 * BatchRequest represents a single batch processing request, with an operation and a collection of parameters.
 * Each parameter is either a single string parameter, or a set of Properties.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class BatchRequest {
    private String operation;
    private ArrayList parameters;

    public BatchRequest(String operation) {
        this(operation, new ArrayList());
    }

    public BatchRequest(String operation, ArrayList parameters) {
        this.operation = operation;
        this.parameters = parameters;
    }

    /**
     * Add a parameter that is a set of Properties
     * @param parameter
     */
    public void addParameter(Properties parameter) {
        getParameters().add(parameter);
    }

    /**
     * Add a parameter that is a String.
     * @param parameter
     */
    public void addParameter(String parameter) {
        getParameters().add(parameter);
    }

    public String getOperation() {
        return operation;
    }

    public Collection getParameters() {
        return parameters;
    }

    public String toString() {
        return "BatchRequest{" +
               "operation='" + operation + "'" +
               ", parameters=" + parameters +
               "}";
    }
}
