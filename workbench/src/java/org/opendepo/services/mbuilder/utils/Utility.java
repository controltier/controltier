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
 * Utility.java
 * 
 * User: greg
 * Created: Jul 6, 2004 2:05:04 PM
 * $Id: Utility.java 9418 2009-08-22 02:32:54Z gschueler $
 */
package org.opendepo.services.mbuilder.utils;


import org.opendepo.services.mbuilder.*;

import java.util.Collection;
import java.util.Date;


/**
 * Utility for creating interface implementations.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9418 $
 */
public class Utility {


    /**
     * Create a ModuleRef instance.
     *
     * @param maprefUri the module URI
     * @return a ModuleRef
     */
    public static ModuleRef moduleRef(final String maprefUri) {
        return new ModuleRef() {
            public String getMaprefUri() {
                return maprefUri;
            }
        };
    }

    /**
     * Create a ModuleDesc instance
     *
     * @param name        module name
     * @param description module description
     * @param xformsDir   transforms directory
     * @param isNotify    true to notify on failure
     * @return
     */
    public static ModuleDesc moduleDesc(final String name, final String description, final String xformsDir,
                                        final boolean isNotify, final String notifyEmail) {
        return new ModuleDesc() {
            /**
             * return the email address to send notifications
             */
            public String getNotifyEmail() {
                return notifyEmail;
            }

            public boolean isNotifyOnFailure() {
                return isNotify;
            }

            public String getXformsDir() {
                return xformsDir;
            }

            public String getDescription() {
                return description;
            }

            public String getName() {
                return name;
            }

            public String getLoggerName() {
                return name;
            }

            public int getProximityConstraint() {
                return 1;
            }

            public String getDirectionConstraint() {
                return "internal";
            }
        };
    }

    /**
     * Create a ModuleDesc instance
     *
     * @param name        module name
     * @param description module description
     * @param xformsDir   transforms directory
     * @param isNotify    true to notify on failure
     * @param direction   view direction constraint
     * @param proximity   view proximity constraint
     * @param logger      name of logger for the module
     * @return
     */
    public static ModuleDesc moduleDesc(final String name,
                                        final String description,
                                        final String xformsDir,
                                        final boolean isNotify,
                                        final String notifyEmail,
                                        final String direction,
                                        final int proximity,
                                        final String logger) {
        return new ModuleDesc() {
            /**
             * return the email address to send notifications
             */
            public String getNotifyEmail() {
                return notifyEmail;
            }

            public boolean isNotifyOnFailure() {
                return isNotify;
            }

            public String getXformsDir() {
                return xformsDir;
            }

            public String getDescription() {
                return description;
            }

            public String getName() {
                return name;
            }

            public String getLoggerName() {
                return logger;
            }

            public int getProximityConstraint() {
                return proximity;
            }

            public String getDirectionConstraint() {
                return direction;
            }
        };
    }


    /**
     * Create a CommandMapRef instance.
     *
     * @param desc      a CommandDesc
     * @param uri       URI of the command
     * @param parentUri the owning module's URI
     * @return CommandMapRef instance
     */
    public static CommandMapRef commandMapRef(final CommandDesc desc,
                                              final String uri,
                                              final String parentUri,
                                              final String overriddenUri,
                                              final boolean privateAccess,
                                              final boolean staticAccess) {

        if (CommandDesc.COMMAND_TYPE.equals(desc.getCommandType()) || null == desc.getCommandType()) {
            return commandMapRef(desc.getName(),
                    desc.getDescription(),
                    desc.getExecutionString(),
                    desc.getArgumentString(),
                    desc.isExecutionDaemonized(),
                    uri,
                    parentUri,
                    overriddenUri,
                    privateAccess,
                    staticAccess,
                    desc.getLastHandlerGenerationDate(),
                    desc.getCommandlineOptions(),
                    desc.isCommandlineOptionsEnabled());
        } else if (CommandDesc.ANTCOMMAND_TYPE.equals(desc.getCommandType())) {
            return antCommandMapRef(desc.getName(),
                    desc.getDescription(),
                    uri,
                    parentUri,
                    overriddenUri,
                    privateAccess,
                    staticAccess,
                    desc.getLastHandlerGenerationDate(),
                    desc.getCommandlineOptions(),
                    desc.isCommandlineOptionsEnabled());
        } else if (CommandDesc.BSFCOMMAND_TYPE.equals(desc.getCommandType())) {
            return bsfCommandMapRef(desc.getName(),
                    desc.getDescription(),
                    uri,
                    parentUri,
                    overriddenUri,
                    privateAccess,
                    staticAccess,
                    desc.getLastHandlerGenerationDate(),
                    desc.getCommandlineOptions(),
                    desc.isCommandlineOptionsEnabled());
        } else if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(desc.getCommandType())) {
            return workflowCommandMapRef(desc.getName(),
                    desc.getDescription(),
                    desc.getWorkflowCommands(),
                    desc.getErrorHandlerType(),
                    desc.getErrorHandlerPrompt(),
                    desc.getErrorHandlerNotifyEmail(),
                    desc.getErrorHandlerNotifySubject(),
                    desc.getErrorHandlerNotifyMessagefile(),
                    desc.getErrorHandlerCommandURI(),
                    desc.getErrorHandlerReportMessage(),
                    desc.isErrorHandlerQuiet(),
                    desc.getSuccessHandlerNotifyEmail(),
                    desc.getSuccessHandlerNotifySubject(),
                    desc.getSuccessHandlerNotifyMessagefile(),
                    desc.getThreadCount(),
                    uri,
                    parentUri,
                    overriddenUri,
                    privateAccess,
                    staticAccess,
                    desc.getLastHandlerGenerationDate(),
                    desc.getCommandlineOptions(),
                    desc.isCommandlineOptionsEnabled());

        } else if (CommandDesc.DISPATCHCOMMAND_TYPE.equals(desc.getCommandType())) {
            if(desc instanceof DispatchCommandDesc){
                DispatchCommandDesc ddesc = (DispatchCommandDesc) desc;
                return dispatchCommandMapRef(desc.getName(),
                        desc.getDescription(),
                        desc.getErrorHandlerType(),
                        desc.getErrorHandlerPrompt(),
                        desc.getErrorHandlerNotifyEmail(),
                        desc.getErrorHandlerNotifySubject(),
                        desc.getErrorHandlerNotifyMessagefile(),
                        desc.getErrorHandlerCommandURI(),
                        desc.getErrorHandlerReportMessage(),
                        desc.isErrorHandlerQuiet(),
                        desc.getSuccessHandlerNotifyEmail(),
                        desc.getSuccessHandlerNotifySubject(),
                        desc.getSuccessHandlerNotifyMessagefile(),
                        desc.getThreadCount(),
                        uri,
                        parentUri,
                        overriddenUri,
                        privateAccess,
                        staticAccess,
                        desc.getLastHandlerGenerationDate(),
                        desc.getCommandlineOptions(),
                        desc.isCommandlineOptionsEnabled(),
                        ddesc.getDispatchCommand(),
                        ddesc.isRequireMatch(),
                        ddesc.getSortOrder(),
                        ddesc.getSortKey(),
                        ddesc.getDispatchStrategy(),
                        ddesc.getDispatchOptions(),
                        ddesc.getDispatchTargetType(),
                        ddesc.getResourceName(),
                        ddesc.getResourceType(),
                        ddesc.getResourceOrder(), ddesc.getRequireMatchAttribute(), ddesc.getSortOrderAttribute(),
                        ddesc.getSortKeyAttribute(), ddesc.getDispatchStrategyAttribute(),
                        ddesc.getDispatchOptionsAttribute(), ddesc.getResourceNameAttribute(),
                        ddesc.getResourceTypeAttribute(), ddesc.getResourceOrderAttribute(),
                        ddesc.getThreadCountAttribute());
            } else {

                return dispatchCommandMapRef(desc.getName(),
                        desc.getDescription(),
                        desc.getErrorHandlerType(),
                        desc.getErrorHandlerPrompt(),
                        desc.getErrorHandlerNotifyEmail(),
                        desc.getErrorHandlerNotifySubject(),
                        desc.getErrorHandlerNotifyMessagefile(),
                        desc.getErrorHandlerCommandURI(),
                        desc.getErrorHandlerReportMessage(),
                        desc.isErrorHandlerQuiet(),
                        desc.getSuccessHandlerNotifyEmail(),
                        desc.getSuccessHandlerNotifySubject(),
                        desc.getSuccessHandlerNotifyMessagefile(),
                        desc.getThreadCount(),
                        uri,
                        parentUri,
                        overriddenUri,
                        privateAccess,
                        staticAccess,
                        desc.getLastHandlerGenerationDate(),
                        desc.getCommandlineOptions(),
                        desc.isCommandlineOptionsEnabled(),
                        null,
                        true,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null, null, null, null, null, null, null, null, null, null);
            }


        } else {
            throw new IllegalArgumentException("CommandDesc has invalid type: " + desc.getCommandType());
        }
    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef antCommandMapRef(final String name,
                                                 final String desc,
                                                 final String uri,
                                                 final String ownerUri,
                                                 final String overriddenUri,
                                                 final boolean privateAccess,
                                                 final boolean staticAccess,
                                                 final Date lastHandlerGen) {
        return antCommandMapRef(name, desc, uri, ownerUri, overriddenUri, privateAccess, staticAccess, lastHandlerGen, null, false);

    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef antCommandMapRef(final String name,
                                                 final String desc,
                                                 final String uri,
                                                 final String ownerUri,
                                                 final String overriddenUri,
                                                 final boolean privateAccess,
                                                 final boolean staticAccess,
                                                 final Date lastHandlerGen,
                                                 final Collection<CLIOption> options,
                                                 final boolean optionsEnabled) {
        return new CommandMapRef() {
            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return 0;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }

            public String getArgumentString() {
                return null;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return null;
            }

            public boolean isExecutionDaemonized() {
                return false;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return uri;
            }

            public String getOwnerModuleURI() {
                return ownerUri;
            }

            public String getOverriddenModuleURI() {
                return overriddenUri;
            }

            public String getCommandType() {
                return CommandDesc.ANTCOMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return null;
            }

            public String getErrorHandlerReportMessage() {
                return null;
            }

            public boolean isErrorHandlerQuiet() {
                return false;
            }

            public String getErrorHandlerNotifyEmail() {
                return null;
            }

            public String getErrorHandlerNotifySubject() {
                return null;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return null;
            }

            public String getErrorHandlerPrompt() {
                return null;
            }

            public String getErrorHandlerType() {
                return null;
            }

            public Collection getWorkflowCommands() {
                return null;
            }

            public String getSuccessHandlerNotifyEmail() {
                return null;
            }

            public String getSuccessHandlerNotifySubject() {
                return null;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return null;
            }
        };
    }


    /**
      * Create a bsf CommandMapRef instance
      *
      * @param name     command name
      * @param desc     description
      * @param uri      URI
      * @param ownerUri the owning module's URI
      * @return a CommandMapRef
      */
     public static CommandMapRef bsfCommandMapRef(final String name,
                                                  final String desc,
                                                  final String uri,
                                                  final String ownerUri,
                                                  final String overriddenUri,
                                                  final boolean privateAccess,
                                                  final boolean staticAccess,
                                                  final Date lastHandlerGen) {
         return bsfCommandMapRef(name, desc, uri, ownerUri, overriddenUri, privateAccess, staticAccess, lastHandlerGen, null, false);

     }

     /**
      * Create a bsf CommandMapRef instance
      *
      * @param name     command name
      * @param desc     description
      * @param uri      URI
      * @param ownerUri the owning module's URI
      * @return a CommandMapRef
      */
     public static CommandMapRef bsfCommandMapRef(final String name,
                                                  final String desc,
                                                  final String uri,
                                                  final String ownerUri,
                                                  final String overriddenUri,
                                                  final boolean privateAccess,
                                                  final boolean staticAccess,
                                                  final Date lastHandlerGen,
                                                  final Collection<CLIOption> options,
                                                  final boolean optionsEnabled) {
         return new CommandMapRef() {
             public boolean isCommandlineOptionsEnabled() {
                 return optionsEnabled;
             }

             public Collection<CLIOption> getCommandlineOptions() {
                 return options;
             }

             public int getThreadCount() {
                 return 0;
             }

             public Date getLastHandlerGenerationDate() {
                 return lastHandlerGen;
             }

             public boolean isPrivateAccess() {
                 return privateAccess;
             }

             public boolean isStaticAccess() {
                 return staticAccess;
             }

             public String getArgumentString() {
                 return null;
             }

             public String getDescription() {
                 return desc;
             }

             public String getExecutionString() {
                 return null;
             }

             public boolean isExecutionDaemonized() {
                 return false;
             }

             public String getName() {
                 return name;
             }

             public String getMaprefUri() {
                 return uri;
             }

             public String getOwnerModuleURI() {
                 return ownerUri;
             }

             public String getOverriddenModuleURI() {
                 return overriddenUri;
             }

             public String getCommandType() {
                 return CommandDesc.BSFCOMMAND_TYPE;
             }

             public String getErrorHandlerCommandURI() {
                 return null;
             }

             public String getErrorHandlerReportMessage() {
                 return null;
             }

             public boolean isErrorHandlerQuiet() {
                 return false;
             }

             public String getErrorHandlerNotifyEmail() {
                 return null;
             }

             public String getErrorHandlerNotifySubject() {
                 return null;
             }

             public String getErrorHandlerNotifyMessagefile() {
                 return null;
             }

             public String getErrorHandlerPrompt() {
                 return null;
             }

             public String getErrorHandlerType() {
                 return null;
             }

             public Collection getWorkflowCommands() {
                 return null;
             }

             public String getSuccessHandlerNotifyEmail() {
                 return null;
             }

             public String getSuccessHandlerNotifySubject() {
                 return null;
             }

             public String getSuccessHandlerNotifyMessagefile() {
                 return null;
             }
         };
     }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef workflowCommandMapRef(final String name,
                                                      final String desc,
                                                      final Collection workflowCommands,
                                                      final String errorHandlerType,
                                                      final String errorHandlerPrompt,
                                                      final String errorHandlerNotifyEmail,
                                                      final String errorHandlerNotifySubject,
                                                      final String errorHandlerNotifyMessagefile,
                                                      final String errorHandlerCommandURI,
                                                      final String errorHandlerReportMessage,
                                                      final boolean errorHandlerQuiet,
                                                      final String successHandlerNotifyEmail,
                                                      final String successHandlerNotifySubject,
                                                      final String successHandlerNotifyMessagefile,
                                                      final int threadCount,
                                                      final String uri,
                                                      final String ownerUri,
                                                      final String overriddenUri,
                                                      final boolean privateAccess,
                                                      final boolean staticAccess,
                                                      final Date lastHandlerGen) {
        return workflowCommandMapRef(name,
                desc,
                workflowCommands,
                errorHandlerType,
                errorHandlerPrompt,
                errorHandlerNotifyEmail,
                errorHandlerNotifySubject,
                errorHandlerNotifyMessagefile,
                errorHandlerCommandURI,
                errorHandlerReportMessage,
                errorHandlerQuiet,
                successHandlerNotifyEmail,
                successHandlerNotifySubject,
                successHandlerNotifyMessagefile,
                threadCount,
                uri,
                ownerUri,
                overriddenUri,
                privateAccess,
                staticAccess,
                lastHandlerGen,
                null,
                false);

    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef workflowCommandMapRef(final String name,
                                                      final String desc,
                                                      final Collection workflowCommands,
                                                      final String errorHandlerType,
                                                      final String errorHandlerPrompt,
                                                      final String errorHandlerNotifyEmail,
                                                      final String errorHandlerNotifySubject,
                                                      final String errorHandlerNotifyMessagefile,
                                                      final String errorHandlerCommandURI,
                                                      final String errorHandlerReportMessage,
                                                      final boolean errorHandlerQuiet,
                                                      final String successHandlerNotifyEmail,
                                                      final String successHandlerNotifySubject,
                                                      final String successHandlerNotifyMessagefile,
                                                      final int threadCount,
                                                      final String uri,
                                                      final String ownerUri,
                                                      final String overriddenUri,
                                                      final boolean privateAccess,
                                                      final boolean staticAccess,
                                                      final Date lastHandlerGen,
                                                      final Collection<CLIOption> options,
                                                      final boolean optionsEnabled) {
        return new CommandMapRef() {
            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return threadCount;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }
            public String getArgumentString() {
                return null;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return null;
            }

            public boolean isExecutionDaemonized() {
                return false;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return uri;
            }

            public String getOwnerModuleURI() {
                return ownerUri;
            }

            public String getOverriddenModuleURI() {
                return overriddenUri;
            }

            public String getCommandType() {
                return CommandDesc.WORKFLOWCOMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return errorHandlerCommandURI;
            }

            public String getErrorHandlerReportMessage() {
                return errorHandlerReportMessage;
            }

            public boolean isErrorHandlerQuiet() {
                return errorHandlerQuiet;
            }

            public String getErrorHandlerNotifyEmail() {
                return errorHandlerNotifyEmail;
            }

            public String getErrorHandlerNotifySubject() {
                return errorHandlerNotifySubject;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return errorHandlerNotifyMessagefile;
            }

            public String getErrorHandlerPrompt() {
                return errorHandlerPrompt;
            }

            public String getErrorHandlerType() {
                return errorHandlerType;
            }

            public Collection getWorkflowCommands() {
                return workflowCommands;
            }

            public String getSuccessHandlerNotifyEmail() {
                return successHandlerNotifyEmail;
            }

            public String getSuccessHandlerNotifySubject() {
                return successHandlerNotifySubject;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return successHandlerNotifyMessagefile;
            }
        };
    }
    /**
     * Create a CommandMapRef instance
     *
     * @param dispatchCommand
     * @param requireMatch
     * @param sortOrder
     * @param sortKey
     * @param strategy
     * @param dispatchOptions
     * @param dispatchTargetType
     * @param resourceName
     * @param resourceType
     * @param resourceOrder
     * @param requireMatchAttribute
     * @param sortOrderAttribute
     * @param sortKeyAttribute
     * @param dispatchStrategyAttribute
     * @param dispatchOptionsAttribute
     * @param resourceNameAttribute
     * @param resourceTypeAttribute
     * @param resourceOrderAttribute
     * @param threadCountAttribute
     * @param name     command name
     * @param desc     description
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef dispatchCommandMapRef(final String name,
                                                      final String desc,
                                                      final String errorHandlerType,
                                                      final String errorHandlerPrompt,
                                                      final String errorHandlerNotifyEmail,
                                                      final String errorHandlerNotifySubject,
                                                      final String errorHandlerNotifyMessagefile,
                                                      final String errorHandlerCommandURI,
                                                      final String errorHandlerReportMessage,
                                                      final boolean errorHandlerQuiet,
                                                      final String successHandlerNotifyEmail,
                                                      final String successHandlerNotifySubject,
                                                      final String successHandlerNotifyMessagefile,
                                                      final int threadCount,
                                                      final String uri,
                                                      final String ownerUri,
                                                      final String overriddenUri,
                                                      final boolean privateAccess,
                                                      final boolean staticAccess,
                                                      final Date lastHandlerGen,
                                                      final Collection<CLIOption> options,
                                                      final boolean optionsEnabled,
                                                      final String dispatchCommand,
                                                      final boolean requireMatch,
                                                      final String sortOrder,
                                                      final String sortKey,
                                                      final String strategy,
                                                      final String dispatchOptions,
                                                      final String dispatchTargetType,
                                                      final String resourceName,
                                                      final String resourceType,
                                                      final String resourceOrder, final String requireMatchAttribute,
                                                      final String sortOrderAttribute, final String sortKeyAttribute,
                                                      final String dispatchStrategyAttribute,
                                                      final String dispatchOptionsAttribute,
                                                      final String resourceNameAttribute,
                                                      final String resourceTypeAttribute,
                                                      final String resourceOrderAttribute,
                                                      final String threadCountAttribute) {
        return new DispatchCommandMapRef() {
            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return threadCount;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }
            public String getArgumentString() {
                return null;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return null;
            }

            public boolean isExecutionDaemonized() {
                return false;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return uri;
            }

            public String getOwnerModuleURI() {
                return ownerUri;
            }

            public String getOverriddenModuleURI() {
                return overriddenUri;
            }

            public String getCommandType() {
                return CommandDesc.DISPATCHCOMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return errorHandlerCommandURI;
            }

            public String getErrorHandlerReportMessage() {
                return errorHandlerReportMessage;
            }

            public boolean isErrorHandlerQuiet() {
                return errorHandlerQuiet;
            }

            public String getErrorHandlerNotifyEmail() {
                return errorHandlerNotifyEmail;
            }

            public String getErrorHandlerNotifySubject() {
                return errorHandlerNotifySubject;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return errorHandlerNotifyMessagefile;
            }

            public String getErrorHandlerPrompt() {
                return errorHandlerPrompt;
            }

            public String getErrorHandlerType() {
                return errorHandlerType;
            }

            public Collection getWorkflowCommands() {
                return null;
            }

            public String getSuccessHandlerNotifyEmail() {
                return successHandlerNotifyEmail;
            }

            public String getSuccessHandlerNotifySubject() {
                return successHandlerNotifySubject;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return successHandlerNotifyMessagefile;
            }

            public String getDispatchCommand() {
                return dispatchCommand;
            }

            public boolean isRequireMatch() {
                return requireMatch;
            }

            public String getRequireMatchAttribute() {
                return requireMatchAttribute;
            }

            public String getSortOrder() {
                return sortOrder;
            }

            public String getSortOrderAttribute() {
                return sortOrderAttribute;
            }

            public String getSortKey() {
                return sortKey;
            }

            public String getSortKeyAttribute() {
                return sortKeyAttribute;
            }

            public String getDispatchStrategy() {
                return strategy;
            }

            public String getDispatchStrategyAttribute() {
                return dispatchStrategyAttribute;
            }

            public String getDispatchOptions() {
                return dispatchOptions;
            }

            public String getDispatchOptionsAttribute() {
                return dispatchOptionsAttribute;
            }

            public String getDispatchTargetType() {
                return dispatchTargetType;
            }

            public String getResourceName() {
                return resourceName;
            }

            public String getResourceNameAttribute() {
                return resourceNameAttribute;
            }

            public String getResourceType() {
                return resourceType;
            }

            public String getResourceTypeAttribute() {
                return resourceTypeAttribute;
            }

            public String getResourceOrder() {
                return resourceOrder;
            }

            public String getResourceOrderAttribute() {
                return resourceOrderAttribute;
            }

            public String getThreadCountAttribute() {
                return threadCountAttribute;
            }
        };
    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param exec     execution string
     * @param args     argument string
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef commandMapRef(final String name,
                                              final String desc,
                                              final String exec,
                                              final String args,
                                              final boolean daemon,
                                              final String uri,
                                              final String ownerUri,
                                              final String overriddenUri, final boolean privateAccess,
                                              final boolean staticAccess,
                                              final Date lastHandlerGen) {
        return commandMapRef(name,
                desc,
                exec,
                args,
                daemon,
                uri,
                ownerUri,
                overriddenUri,
                privateAccess,
                staticAccess,
                lastHandlerGen,
                null,
                false);
    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name     command name
     * @param desc     description
     * @param exec     execution string
     * @param args     argument string
     * @param uri      URI
     * @param ownerUri the owning module's URI
     * @return a CommandMapRef
     */
    public static CommandMapRef commandMapRef(final String name,
                                              final String desc,
                                              final String exec,
                                              final String args,
                                              final boolean daemon,
                                              final String uri,
                                              final String ownerUri,
                                              final String overriddenUri,
                                              final boolean privateAccess,
                                              final boolean staticAccess,
                                              final Date lastHandlerGen,
                                              final Collection<CLIOption> options,
                                              final boolean optionsEnabled) {
        return new CommandMapRef() {

            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return 0;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }

            public String getArgumentString() {
                return args;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return exec;
            }

            public boolean isExecutionDaemonized() {
                return daemon;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return uri;
            }

            public String getOwnerModuleURI() {
                return ownerUri;
            }

            public String getOverriddenModuleURI() {
                return overriddenUri;
            }

            public String getCommandType() {
                return CommandDesc.COMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return null;
            }

            public String getErrorHandlerReportMessage() {
                return null;
            }

            public boolean isErrorHandlerQuiet() {
                return false;
            }

            public String getErrorHandlerNotifyEmail() {
                return null;
            }

            public String getErrorHandlerNotifySubject() {
                return null;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return null;
            }

            public String getErrorHandlerPrompt() {
                return null;
            }

            public String getErrorHandlerType() {
                return null;
            }

            public Collection getWorkflowCommands() {
                return null;
            }

            public String getSuccessHandlerNotifyEmail() {
                return null;
            }

            public String getSuccessHandlerNotifySubject() {
                return null;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return null;
            }
        };
    }

    /**
     * Create a CommandDesc object
     *
     * @param name command name
     * @param desc command description
     * @param exec command execution string
     * @param args command arguments
     * @return
     */
    public static CommandDesc commandDesc(final String name,
                                          final String desc,
                                          final String exec,
                                          final String args,
                                          final boolean daemon,
                                          final boolean privateAccess,
                                          final boolean staticAccess,
                                          final Date lastHandlerGen) {
        return commandDesc(name, desc, exec, args, daemon, privateAccess, staticAccess, lastHandlerGen, null, false);
    }

    /**
     * Create a CommandDesc object
     *
     * @param name command name
     * @param desc command description
     * @param exec command execution string
     * @param args command arguments
     * @return
     */
    public static CommandDesc commandDesc(final String name,
                                          final String desc,
                                          final String exec,
                                          final String args,
                                          final boolean daemon,
                                          final boolean privateAccess,
                                          final boolean staticAccess,
                                          final Date lastHandlerGen,
                                          final Collection<CLIOption> options,
                                          final boolean optionsEnabled) {
        return new CommandDesc() {
            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return 0;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }

            public String getArgumentString() {
                return args;
            }

            public String getExecutionString() {
                return exec;
            }

            public String getDescription() {
                return desc;
            }

            public boolean isExecutionDaemonized() {
                return daemon;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return null;
            }

            public String getCommandType() {
                return CommandDesc.COMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return null;
            }

            public String getErrorHandlerReportMessage() {
                return null;
            }

            public boolean isErrorHandlerQuiet() {
                return false;
            }

            public String getErrorHandlerNotifyEmail() {
                return null;
            }

            public String getErrorHandlerNotifySubject() {
                return null;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return null;
            }

            public String getErrorHandlerPrompt() {
                return null;
            }

            public String getErrorHandlerType() {
                return null;
            }

            public Collection getWorkflowCommands() {
                return null;
            }

            public String getSuccessHandlerNotifyEmail() {
                return null;
            }

            public String getSuccessHandlerNotifySubject() {
                return null;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return null;
            }
        }
                ;


    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name command name
     * @param desc description
     * @return a CommandMapRef
     */
    public static CommandDesc antCommandDesc(final String name,
                                             final String desc,
                                             final boolean privateAccess,
                                             final boolean staticAccess,
                                             final Date lastHandlerGen) {
        return antCommandDesc(name, desc, privateAccess, staticAccess, lastHandlerGen, null, false);
    }

    /**
     * Create a CommandMapRef instance
     *
     * @param name command name
     * @param desc description
     * @return a CommandMapRef
     */
    public static CommandDesc antCommandDesc(final String name,
                                             final String desc,
                                             final boolean privateAccess,
                                             final boolean staticAccess,
                                             final Date lastHandlerGen,
                                             final Collection<CLIOption> options,
                                             final boolean optionsEnabled) {
        return new CommandDesc() {
            /**
             * Return true if the command has CLI options enabled.
             *
             * @return
             */
            public boolean isCommandlineOptionsEnabled() {
                return optionsEnabled;
            }

            /**
             * Return the collection of {@link org.opendepo.services.mbuilder.CLIOption} instances.
             *
             * @return
             */
            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return 0;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

            public boolean isStaticAccess() {
                return staticAccess;
            }

            public String getArgumentString() {
                return null;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return null;
            }

            public boolean isExecutionDaemonized() {
                return false;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return null;
            }

            public String getCommandType() {
                return CommandDesc.ANTCOMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return null;
            }

            public String getErrorHandlerReportMessage() {
                return null;
            }

            public boolean isErrorHandlerQuiet() {
                return false;
            }

            public String getSuccessHandlerNotifyEmail() {
                return null;
            }

            public String getSuccessHandlerNotifySubject() {
                return null;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return null;
            }

            public String getErrorHandlerNotifyEmail() {
                return null;
            }

            public String getErrorHandlerNotifySubject() {
                return null;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return null;
            }

            public String getErrorHandlerPrompt() {
                return null;
            }

            public String getErrorHandlerType() {
                return null;
            }

            public Collection getWorkflowCommands() {
                return null;
            }
        };
    }


    /**
      * Create a bsf CommandMapRef instance
      *
      * @param name command name
      * @param desc description
      * @return a CommandMapRef
      */
     public static CommandDesc bsfCommandDesc(final String name,
                                              final String desc,
                                              final boolean privateAccess,
                                              final boolean staticAccess,
                                              final Date lastHandlerGen) {
         return bsfCommandDesc(name, desc, privateAccess, staticAccess, lastHandlerGen, null, false);
     }

     /**
      * Create a bsf CommandMapRef instance
      *
      * @param name command name
      * @param desc description
      * @return a CommandMapRef
      */
     public static CommandDesc bsfCommandDesc(final String name,
                                              final String desc,
                                              final boolean privateAccess,
                                              final boolean staticAccess,
                                              final Date lastHandlerGen,
                                              final Collection<CLIOption> options,
                                              final boolean optionsEnabled) {
         return new CommandDesc() {
             /**
              * Return true if the command has CLI options enabled.
              *
              * @return
              */
             public boolean isCommandlineOptionsEnabled() {
                 return optionsEnabled;
             }

             /**
              * Return the collection of {@link org.opendepo.services.mbuilder.CLIOption} instances.
              *
              * @return
              */
             public Collection<CLIOption> getCommandlineOptions() {
                 return options;
             }

             public int getThreadCount() {
                 return 0;
             }

             public Date getLastHandlerGenerationDate() {
                 return lastHandlerGen;
             }

             public boolean isPrivateAccess() {
                 return privateAccess;
             }

             public boolean isStaticAccess() {
                 return staticAccess;
             }
             
             public String getArgumentString() {
                 return null;
             }

             public String getDescription() {
                 return desc;
             }

             public String getExecutionString() {
                 return null;
             }

             public boolean isExecutionDaemonized() {
                 return false;
             }

             public String getName() {
                 return name;
             }

             public String getMaprefUri() {
                 return null;
             }

             public String getCommandType() {
                 return CommandDesc.BSFCOMMAND_TYPE;
             }

             public String getErrorHandlerCommandURI() {
                 return null;
             }

             public String getErrorHandlerReportMessage() {
                 return null;
             }

             public boolean isErrorHandlerQuiet() {
                 return false;
             }

             public String getSuccessHandlerNotifyEmail() {
                 return null;
             }

             public String getSuccessHandlerNotifySubject() {
                 return null;
             }

             public String getSuccessHandlerNotifyMessagefile() {
                 return null;
             }

             public String getErrorHandlerNotifyEmail() {
                 return null;
             }

             public String getErrorHandlerNotifySubject() {
                 return null;
             }

             public String getErrorHandlerNotifyMessagefile() {
                 return null;
             }

             public String getErrorHandlerPrompt() {
                 return null;
             }

             public String getErrorHandlerType() {
                 return null;
             }

             public Collection getWorkflowCommands() {
                 return null;
             }
         };
     }

    /**
     * Create a CommandMapRef instance
     *
     * @param name command name
     * @param desc description
     * @return a CommandMapRef
     */
    public static CommandDesc workflowCommandDesc(final String name,
                                                  final String desc,
                                                  final Collection workflowCommands,
                                                  final String errorHandlerType,
                                                  final String errorHandlerPrompt,
                                                  final String errorHandlerNotifyEmail,
                                                  final String errorHandlerNotifySubject,
                                                  final String errorHandlerNotifyMessagefile,
                                                  final String errorHandlerCommandURI,
                                                  final String errorHandlerReportMessage,
                                                  final boolean errorHandlerQuiet,
                                                  final String successHandlerNotifyEmail,
                                                  final String successHandlerNotifySubject,
                                                  final String successHandlerNotifyMessagefile,
                                                  final int threadCount,
                                                  final boolean privateAccess,
                                                  final boolean staticAccess,
                                                  final Date lastHandlerGen) {
        return workflowCommandDesc(name,
                desc,
                workflowCommands,
                errorHandlerType,
                errorHandlerPrompt,
                errorHandlerNotifyEmail,
                errorHandlerNotifySubject,
                errorHandlerNotifyMessagefile,
                errorHandlerCommandURI,
                errorHandlerReportMessage,
                errorHandlerQuiet,
                successHandlerNotifyEmail,
                successHandlerNotifySubject,
                successHandlerNotifyMessagefile,
                threadCount,
                privateAccess,
                staticAccess,
                lastHandlerGen,
                null,
                false);
    }


    /**
     * Create a CommandMapRef instance
     *
     * @param name command name
     * @param desc description
     * @return a CommandMapRef
     */
    public static CommandDesc workflowCommandDesc(final String name,
                                                  final String desc,
                                                  final Collection workflowCommands,
                                                  final String errorHandlerType,
                                                  final String errorHandlerPrompt,
                                                  final String errorHandlerNotifyEmail,
                                                  final String errorHandlerNotifySubject,
                                                  final String errorHandlerNotifyMessagefile,
                                                  final String errorHandlerCommandURI,
                                                  final String errorHandlerReportMessage,
                                                  final boolean errorHandlerQuiet,
                                                  final String successHandlerNotifyEmail,
                                                  final String successHandlerNotifySubject,
                                                  final String successHandlerNotifyMessagefile,
                                                  final int threadCount,
                                                  final boolean privateAccess,
                                                  final boolean staticAccess,
                                                  final Date lastHandlerGen,
                                                  final Collection<CLIOption> options,
                                                  final boolean useOptions) {
        return new CommandDesc() {
            public boolean isCommandlineOptionsEnabled() {
                return useOptions;
            }

            public Collection<CLIOption> getCommandlineOptions() {
                return options;
            }

            public int getThreadCount() {
                return threadCount;
            }

            public Date getLastHandlerGenerationDate() {
                return lastHandlerGen;
            }

            public boolean isPrivateAccess() {
                return privateAccess;
            }

             public boolean isStaticAccess() {
                return staticAccess;
            }

            public String getArgumentString() {
                return null;
            }

            public String getDescription() {
                return desc;
            }

            public String getExecutionString() {
                return null;
            }

            public boolean isExecutionDaemonized() {
                return false;
            }

            public String getName() {
                return name;
            }

            public String getMaprefUri() {
                return null;
            }

            public String getCommandType() {
                return CommandDesc.WORKFLOWCOMMAND_TYPE;
            }

            public String getErrorHandlerCommandURI() {
                return errorHandlerCommandURI;
            }

            public String getErrorHandlerReportMessage() {
                return errorHandlerReportMessage;
            }

            public boolean isErrorHandlerQuiet() {
                return errorHandlerQuiet;
            }

            public String getErrorHandlerNotifyEmail() {
                return errorHandlerNotifyEmail;
            }

            public String getErrorHandlerNotifySubject() {
                return errorHandlerNotifySubject;
            }

            public String getErrorHandlerNotifyMessagefile() {
                return errorHandlerNotifyMessagefile;
            }

            public String getErrorHandlerPrompt() {
                return errorHandlerPrompt;
            }

            public String getErrorHandlerType() {
                return errorHandlerType;
            }

            public Collection getWorkflowCommands() {
                return workflowCommands;
            }

            public String getSuccessHandlerNotifyEmail() {
                return successHandlerNotifyEmail;
            }

            public String getSuccessHandlerNotifySubject() {
                return successHandlerNotifySubject;
            }

            public String getSuccessHandlerNotifyMessagefile() {
                return successHandlerNotifyMessagefile;
            }
        };
    }

    /**
     * Create a CLIOption
     *
     * @param name         option name
     * @param desc         description
     * @param required     true if option is required
     * @param stringtype   true if option has arguments
     * @param defaultvalue default value for option, or null
     * @param defaultProperty default property name for option default value, or null
     * @return
     */
    public static CLIOption cliOption(final String name,
                                      final String desc,
                                      final boolean required,
                                      final boolean stringtype,
                                      final String defaultvalue,
                                      final String defaultProperty) {

        return new CLIOption() {
            public String getName() {
                return name;
            }

            public String getDescription() {
                return desc;
            }

            public boolean isRequired() {
                return required;
            }

            public boolean isStringType() {
                return stringtype;
            }

            public String getDefaultValue() {
                return defaultvalue;
            }

            public String getDefaultProperty() {
                return defaultProperty;
            }
        };
    }
}
