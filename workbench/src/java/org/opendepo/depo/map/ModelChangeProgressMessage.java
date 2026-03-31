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
 * ModelChangeFailureProgressMessage.java
 * 
 * User: greg
 * Created: Sep 20, 2004 6:04:13 PM
 * $Id: ModelChangeProgressMessage.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import org.opendepo.utils.ProgressMessage;


/**
 * ModelChangeProgressMessage reports the results of a ModelChange operation.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class ModelChangeProgressMessage implements ProgressMessage {
    private ModelChange change;
    private boolean success;
    private String message;
    private Reason reason;

    /**
     * Create a new ModelChangeProgressMessage.  if reason is null, it will default to Success or UnknownFailure
     * depending on the success parameter.
     *
     * @param change  the model change
     * @param success success or failure
     * @param reason  reason for the success or failure
     * @param message additional text message
     */
    public ModelChangeProgressMessage(ModelChange change, boolean success, Reason reason, String message) {
        this.change = change;
        this.success = success;
        this.message = message;
        this.reason = reason;
        if (null == reason) {
            reason = success ? Success : UnknownFailure;
        }
    }

    /**
     * Create a new ModelChangeProgressMessage, with Success or UnknownFailure reason.
     *
     * @param change  the model change
     * @param success success or failure of the change.  True will set the reason to Success, false to UnknownFailure.
     */
    public ModelChangeProgressMessage(ModelChange change, boolean success) {
        this(change, success, null, null);
    }

    /**
     * Create a new ModelChangeProgressMessage with no message.
     *
     * @param change  the model change
     * @param success success or failure of the change.
     * @param reason  reason for the succes or failure
     */
    public ModelChangeProgressMessage(ModelChange change, boolean success, Reason reason) {
        this(change, success, reason, null);
    }


    public ModelChange getModelChange() {
        return change;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public Reason getReason() {
        return reason;
    }

    /**
     * Success reason
     */
    public static Reason Success = new Reason("Success");

    /**
     * Unknown failure reason
     */
    public static Reason UnknownFailure = new Reason("Reason for failure was unknown");

    /**
     * Expected statement not present reason
     */
    public static Reason ExpectedStatementNotPresent = new Reason("An expected Statement was not present");
    /**
     * Target instance does not exist reason
     */
    public static Reason ChangeTargetInstanceDoesNotExist = new Reason("Instance Target of the change does not exist");
    /**
     * ModelChange was not valid
     */
    public static Reason ChangeWasInvalid = new Reason("Invalid Change Requested");


    /**
     * Enumerative class of Progress message reasons
     */
    public static class Reason {
        private String message;

        private Reason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
