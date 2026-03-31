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
 * Factory.java
 * 
 * User: greg
 * Created: Aug 17, 2004 11:22:04 AM
 * $Id: Factory.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package org.opendepo.services.tasks.utils;


import org.apache.log4j.Logger;
import org.opendepo.depo.map.ModelChange;
import org.opendepo.depo.map.Utility;
import org.opendepo.services.tasks.*;

import java.util.Collection;
import java.util.Date;


/**
 * Factory is a utility for creating helper objects
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class Factory {
    public static Logger logger = Logger.getLogger(Factory.class);

    /**
     * Create a TaskRef from a URI
     *
     * @param maprefUri
     *
     * @return
     */
    public static TaskRef taskRef(final String maprefUri) {
        return new TaskRef() {
            public String getMaprefUri() {
                return maprefUri;
            }
        };
    }

    /**
     * Create a TaskDesc suitable for a status change task update
     *
     * @param status     the new Status
     * @param logMessage
     *
     * @return the taskDesc
     */
    public static TaskDesc statusChangeTaskDesc(String status, String logMessage) {
        return taskDesc(null, null, status, -1, false, null, new Date(), null, null, logMessage);
    }

    /**
     * Create a TaskDesc
     *
     * @param name
     * @param description
     * @param status
     * @param priority
     * @param locked
     * @param creationDate
     * @param changeDate
     * @param targetUri
     * @param eventDescs
     * @param logMessage
     *
     * @return
     */
    public static TaskDesc taskDesc(final String name, final String description, final String status, final int priority,
                                    final boolean locked, final Date creationDate, final Date changeDate, final String targetUri,
                                    final Collection eventDescs, final String logMessage) {

        return new TaskDesc() {
            public String getName() {
                return name;
            }

            public String getDescription() {
                return description;
            }

            public String getStatus() {
                return status;
            }

            public String getLogMessage() {
                return logMessage;
            }

            public int getPriority() {
                return priority;
            }

            public boolean isLocked() {
                return locked;
            }

            public Date getCreationDate() {
                return creationDate;
            }

            public Date getLastStatusChangeDate() {
                return changeDate;
            }

            public String getTargetUri() {
                return targetUri;
            }

            public Collection/*<EventDesc>*/ getEventDescs() {
                return eventDescs;
            }
        };
    }

    /**
     * Create a commander execute event descriptor
     *
     * @param targetUri
     * @param commandName
     *
     * @return
     */
    public static CommanderExecuteEventDesc commanderExecuteEventDesc(final String targetUri,
                                                                      final String commandName) {
        return new CommanderExecuteEventDesc() {
            public String getCommandName() {
                return commandName;
            }

            public String getTargetEntityURI() {
                return targetUri;
            }
        };
    }

    /**
     * Convert a ModelChangeEventDesc to a ModelChange
     *
     * @param mcdesc description of the model change
     *
     * @return ModelChange object, or null if the ModelChangeEventDesc is not valid
     */
    public static ModelChange fromEventDesc(ModelChangeEventDesc mcdesc) {
        return fromEventDesc(mcdesc, false);
    }

    /**
     * Convert a ModelChangeEventDesc to a ModelChange
     *
     * @param mcdesc  description of the model change
     * @param reverse if true, reverse the model change.
     *
     * @return ModelChange object, or null if the ModelChangeEventDesc is not valid
     */
    public static ModelChange fromEventDesc(ModelChangeEventDesc mcdesc, boolean reverse) {
        ModelChange mc = null;
        if (!reverse && Constants.EVENT_MODEL_CHANGE_OPERATION_ADD.equals(mcdesc.getOperation())
            || reverse && Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE.equals(mcdesc.getOperation())) {

            if (null != mcdesc.getStatementObjectURI()) {
                mc = Utility.modelChangeAdd(mcdesc.getStatementSubjectURI(),
                                            mcdesc.getStatementPredicateURI(),
                                            mcdesc.getStatementObjectURI());
            } else if (null != mcdesc.getStatementObject()) {
                mc = Utility.modelChangeAdd(mcdesc.getStatementSubjectURI(),
                                            mcdesc.getStatementPredicateURI(),
                                            mcdesc.getStatementObject());
            } else {
                logger.debug("fromEventDesc: descriptor has no statement object/object-uri set");
            }
        } else if (!reverse && Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE.equals(mcdesc.getOperation())
                   || reverse && Constants.EVENT_MODEL_CHANGE_OPERATION_ADD.equals(mcdesc.getOperation())) {

            if (null != mcdesc.getStatementObjectURI()) {
                mc = Utility.modelChangeRemove(mcdesc.getStatementSubjectURI(),
                                               mcdesc.getStatementPredicateURI(),
                                               mcdesc.getStatementObjectURI());
            } else if (null != mcdesc.getStatementObject()) {
                mc = Utility.modelChangeRemove(mcdesc.getStatementSubjectURI(),
                                               mcdesc.getStatementPredicateURI(),
                                               mcdesc.getStatementObject());
            } else {
                logger.debug("fromEventDesc: descriptor has no statement object/object-uri set");
            }
        } else if (reverse) {
            throw new IllegalArgumentException("Cannot perform the reverse of an ALTER operation");
        } else if (Constants.EVENT_MODEL_CHANGE_OPERATION_ALTER.equals(mcdesc.getOperation())) {
            if (null != mcdesc.getStatementObjectURI()) {
                if (null != mcdesc.getAlterObjectURI()) {
                    mc = Utility.modelChangeAlter(mcdesc.getStatementSubjectURI(),
                                                  mcdesc.getStatementPredicateURI(),
                                                  mcdesc.getStatementObjectURI(),
                                                  mcdesc.getAlterObjectURI());
                } else if (null != mcdesc.getAlterObject()) {

                    mc = Utility.modelChangeAlter(mcdesc.getStatementSubjectURI(),
                                                  mcdesc.getStatementPredicateURI(),
                                                  mcdesc.getStatementObjectURI(),
                                                  mcdesc.getAlterObject());
                } else {
                    logger.debug("fromEventDesc: descriptor has no alter object/object-uri set");
                }
            } else if (null != mcdesc.getStatementObject()) {
                if (null != mcdesc.getAlterObjectURI()) {
                    mc = Utility.modelChangeAlter(mcdesc.getStatementSubjectURI(),
                                                  mcdesc.getStatementPredicateURI(),
                                                  mcdesc.getStatementObject(),
                                                  mcdesc.getAlterObjectURI());
                } else if (null != mcdesc.getAlterObject()) {

                    mc = Utility.modelChangeAlter(mcdesc.getStatementSubjectURI(),
                                                  mcdesc.getStatementPredicateURI(),
                                                  mcdesc.getStatementObject(),
                                                  mcdesc.getAlterObject());
                } else {
                    logger.debug("fromEventDesc: descriptor has no alter object/object-uri set");
                }
            } else {
                logger.debug("fromEventDesc: descriptor has no statement object/object-uri set");
            }
        }
        return mc;
    }
}
