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
 * ModelChangeEventImpl.java
 * 
 * User: greg
 * Created: Aug 17, 2004 11:15:00 AM
 * $Id: ModelChangeEventImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks;


/**
 * ModelChangeEventImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class ModelChangeEventImpl extends EventImpl implements ModelChangeEvent {
    private String operation;
    private String alterObjectURI;
    private String statementSubjectURI;
    private String statementPredicateURI;
    private String statementObjectURI;
    private String statementObjectString;
    private int statementObjectInt;
    private Object statementObject;

    private String alterObjectString;
    private int alterObjectInt;
    private Object alterObject;

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getAlterObjectURI() {
        return alterObjectURI;
    }

    public void setAlterObjectURI(String alterObjectURI) {
        this.alterObjectURI = alterObjectURI;
    }

    public String getStatementSubjectURI() {
        return statementSubjectURI;
    }

    public void setStatementSubjectURI(String statementSubjectURI) {
        this.statementSubjectURI = statementSubjectURI;
    }

    public String getStatementPredicateURI() {
        return statementPredicateURI;
    }

    public void setStatementPredicateURI(String statementPredicateURI) {
        this.statementPredicateURI = statementPredicateURI;
    }

    public String getStatementObjectURI() {
        return statementObjectURI;
    }

    public void setStatementObjectURI(String statementObjectURI) {
        this.statementObjectURI = statementObjectURI;
    }

    public String getStatementObjectString() {
        return statementObjectString;
    }

    public void setStatementObjectString(String statementObjectString) {
        this.statementObjectString = statementObjectString;
    }

    public int getStatementObjectInt() {
        return statementObjectInt;
    }

    public void setStatementObjectInt(int statementObjectInt) {
        this.statementObjectInt = statementObjectInt;
    }

    public Object getStatementObject() {
        return statementObject;
    }

    public void setStatementObject(Object statementObject) {
        this.statementObject = statementObject;
    }

    public String getAlterObjectString() {
        return alterObjectString;
    }

    public void setAlterObjectString(String alterObjectString) {
        this.alterObjectString = alterObjectString;
    }

    public int getAlterObjectInt() {
        return alterObjectInt;
    }

    public void setAlterObjectInt(int alterObjectInt) {
        this.alterObjectInt = alterObjectInt;
    }

    public Object getAlterObject() {
        return alterObject;
    }

    public void setAlterObject(Object alterObject) {
        this.alterObject = alterObject;
    }
}
