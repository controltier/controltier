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
 * C1Factory.java
 * 
 * User: greg
 * Created: Aug 18, 2004 4:36:57 PM
 * $Id: C1Factory.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks.client1.utils;


import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.tasks.CommanderExecuteEventDesc;
import org.opendepo.services.tasks.Constants;
import org.opendepo.services.tasks.ModelChangeEventDesc;


/**
 * C1Factory is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class C1Factory {
    private C1Factory() {

    }

    /**
     * Create a CommanderExecuteEventDesc for executing a commander command.
     *
     * @param targetUri
     * @param commandName
     *
     * @return
     */
    public static CommanderExecuteEventDesc commanderExecuteEvent(final String targetUri, final String commandName) {
        return new CommanderExecuteEventDesc() {
            public String getTargetEntityURI() {
                return targetUri;
            }

            public String getCommandName() {
                return commandName;
            }
        };
    }

    /**
     * Create a ModelChangeEventDesc for adding a resource to an entity
     *
     * @param targetUri
     * @param resourceUri
     *
     * @return
     */
    public static ModelChangeEventDesc addResourceEvent(final String targetUri, final String resourceUri) {
        return new ModelChangeEventDesc() {
            public String getOperation() {
                return Constants.EVENT_MODEL_CHANGE_OPERATION_ADD;
            }

            public String getAlterObjectURI() {
                return null;
            }

            public Object getAlterObject() {
                return null;
            }

            public String getStatementSubjectURI() {
                return targetUri;
            }

            public String getStatementPredicateURI() {
                return Types.resources.getURI();
            }

            public String getStatementObjectURI() {
                return resourceUri;
            }

            public Object getStatementObject() {
                return null;
            }
        };
    }

    /**
     * Create a ModelChangeEventDesc for removing a resource from an entity
     *
     * @param targetUri
     * @param resourceUri
     *
     * @return
     */
    public static ModelChangeEventDesc removeResourceEvent(final String targetUri, final String resourceUri) {
        return new ModelChangeEventDesc() {
            public String getOperation() {
                return Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE;
            }

            public String getAlterObjectURI() {
                return null;
            }

            public Object getAlterObject() {
                return null;
            }

            public String getStatementSubjectURI() {
                return targetUri;
            }

            public String getStatementPredicateURI() {
                return Types.resources.getURI();
            }

            public String getStatementObjectURI() {
                return resourceUri;
            }

            public Object getStatementObject() {
                return null;
            }
        };
    }
}
