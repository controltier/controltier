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
 * InheritanceQuery.java
 * 
 * User: greg
 * Created: Jun 28, 2004 4:14:47 PM
 * $Id: InheritedCommandsQuery.java 9418 2009-08-22 02:32:54Z gschueler $
 */
package org.opendepo.services.mbuilder.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.*;
import org.opendepo.services.mbuilder.utils.Utility;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.utils.ModelHelper;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.*;


/**
 * InheritedCommandsQuery gets the list of all commands that a certain module inherits or owns.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9418 $
 */
public class InheritedCommandsQuery extends RdfQuery {
    public static Logger logger = Logger.getLogger(InheritedCommandsQuery.class);
    private String moduleUri;
    private String searchCommandName;

    /**
     * Search for only commands that match the given command name.  This option will result in only one Command in the
     * definition, if there exists an inherited, overridden or defined command with that name.
     *
     * @param strat             module map strategy
     * @param model             the model
     * @param moduleUri         the owner module
     * @param searchCommandName the name of the command to search for
     */
    public InheritedCommandsQuery(ModuleMapStrategy strat, Model model, String moduleUri, String searchCommandName) {
        this(strat, model, moduleUri);
        this.searchCommandName = searchCommandName;
    }

    public InheritedCommandsQuery(ModuleMapStrategy strat, Model model, String moduleUri) {
        super(strat, model);
        this.moduleUri = moduleUri;
    }

    public QueryBuilder getQueryBuilder() {
        QueryBuilder qb = QueryBuilder.newQuery();

        qb.select("?uri")
                .where("?uri", RDF.type, RDFS.Class)
                .where("?uri", Types.order, Modules.Module)
                ;


        return qb;
    }

    // Get the queryString
    public String getQueryString() {
        return getQueryBuilder().toString();
    }

    /**
     * Return a collection of {@link org.opendepo.services.mbuilder.CommandMapRef CommandMapRef} instances
     *
     * @param model     the Model
     * @param moduleUri URI of the module
     * @param cached    a HashMap which contains name=>CommandMapRef of commands found at lower inheritance levels
     * @return a Collection of CommandMapRef instances.  each command will also be placed into the cached HashMap if the
     *         name is not already taken.  If it is taken and the command in the cache is not already marked as
     *         overriding a command, then it will be marked.
     */
    public static Collection getCommands(Model model, String moduleUri, HashMap cached, String targetModuleUri) {
        return getCommands(model, moduleUri, cached, new HashMap(), targetModuleUri, null);
    }

    /**
     * Return a collection of {@link org.opendepo.services.mbuilder.CommandMapRef CommandMapRef} instances
     *
     * @param model       the Model
     * @param moduleUri   URI of the module
     * @param cached      a HashMap which contains name=>CommandMapRef of commands found at lower inheritance levels
     * @param commandName name of a command. only this command is found in the search.
     * @return a Collection of CommandMapRef instances.  each command will also be placed into the cached HashMap if the
     *         name is not already taken.  If it is taken and the command in the cache is not already marked as
     *         overriding a command, then it will be marked.
     */
    public static Collection getCommands(Model model,
                                         String moduleUri,
                                         HashMap cached,
                                         HashMap overrides,
                                         String targetModuleUri,
                                         String commandName) {

        QueryBuilder qb = QueryBuilder.newQuery();

        qb.select("?curi", "?cname", "?desc", "?exec", "?args", "?ctype")
                .where(moduleUri, RDF.type, RDFS.Class)
                .where(moduleUri, Types.order, Modules.Module)
                .where(moduleUri, Modules.commands, "?curi")
                .where("?curi", RDFS.label, "?cname")
                .where("?curi", RDFS.comment, "?desc")
                .where("?curi", RDF.type, "?ctype")
//            .where("?curi", Types.executionString, "?exec")
//            .where("?curi", Types.argumentString, "?args")
                ;
        if (null != commandName) {
            qb.where("?curi", RDFS.label, "\"" + commandName + "\"");
        }
        String qstring = qb.toString();
        logger.debug("template query string set to:\n" + qstring);
        Query query = new Query(qstring);
        query.setSource(model);
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        ArrayList l = new ArrayList();
        ModelHelper help = new ModelHelper(model);
        while (results.hasNext()) {
            ResultBinding rb = (ResultBinding) results.next();
            Resource cmdres = ((Resource) ((RDFNode) rb.get("curi")).as(Resource.class));
            boolean privateAccess = cmdres.hasProperty(Modules.access_level, "private");
            if (!moduleUri.equals(targetModuleUri) && privateAccess) {
                //skip private commands.
                continue;
            }
            final boolean staticAccess = cmdres.hasProperty(Modules.is_static, "true");

            String uri = cmdres.getURI();
            String cname = ((Literal) ((RDFNode) rb.get("cname")).as(Literal.class)).getString();
            Resource ctype = ((Resource) ((RDFNode) rb.get("ctype")).as(Resource.class));
            Date lastHandlerGen = help.getDateOr(cmdres, Modules.last_handler_generated, new Date(0));
            boolean optionsEnabled = cmdres.hasProperty(Modules.uses_options, true);
            ArrayList<CLIOption> options = null;
            if (cmdres.hasProperty(Modules.cli_options)) {
                Seq opts = cmdres.getProperty(Modules.cli_options).getSeq();
                options = new ArrayList<CLIOption>();
                for (NodeIterator i = opts.iterator(); i.hasNext();) {
                    RDFNode node = i.nextNode();
                    if (!node.canAs(Resource.class)) {
                        continue;
                    }
                    Resource optres = (Resource) node.as(Resource.class);
                    final String optname = optres.getRequiredProperty(RDFS.label).getString();
                    final String optdesc = optres.getRequiredProperty(RDFS.comment).getString();
                    final boolean optrequired = optres.hasProperty(Modules.option_required, true);
                    final boolean optstrtype = optres.hasProperty(Modules.option_type, "string");
                    final String optdefault = optres.hasProperty(Modules.option_default_value)
                            ? optres.getProperty(Modules.option_default_value).getString() : null;
                    final String optdefaultprop = optres.hasProperty(Modules.option_default_property)
                                                  ? optres.getProperty(Modules.option_default_property).getString()
                                                  : null;
                    options.add(new CLIOption() {
                        public String getName() {
                            return optname;
                        }

                        public String getDescription() {
                            return optdesc;
                        }

                        public boolean isRequired() {
                            return optrequired;
                        }

                        public boolean isStringType() {
                            return optstrtype;
                        }

                        public String getDefaultValue() {
                            return optdefault;
                        }

                        public String getDefaultProperty() {
                            return optdefaultprop;
                        }
                    });

                }
            }
            final CommandMapRef cmr;
            if (ctype.equals(Modules.Command)) {
                String exec = cmdres.hasProperty(Types.executionString)
                        ? cmdres.getProperty(Types.executionString).getString() : "";
                String args = cmdres.hasProperty(Types.argumentString)
                        ? cmdres.getProperty(Types.argumentString).getString() : "";
                boolean daemon = cmdres.hasProperty(Modules.daemonize_execution, true);
                cmr = Utility.commandMapRef(cname,
                        ((Literal) ((RDFNode) rb.get("desc")).as(Literal.class)).getString(),
                        exec,
                        args,
                        daemon,
                        uri,
                        moduleUri,
                        null,
                        privateAccess,
                        staticAccess,
                        lastHandlerGen, options, optionsEnabled);
            } else if (ctype.equals(Modules.AntCommand)) {
                cmr = Utility.antCommandMapRef(cname,
                        ((Literal) ((RDFNode) rb.get("desc")).as(Literal.class)).getString(),
                        uri,
                        moduleUri,
                        null,
                        privateAccess,
                        staticAccess,
                        lastHandlerGen, options, optionsEnabled);
            } else if (ctype.equals(Modules.BsfCommand)) {
                            cmr = Utility.bsfCommandMapRef(cname,
                                    ((Literal) ((RDFNode) rb.get("desc")).as(Literal.class)).getString(),
                                    uri,
                                    moduleUri,
                                    null,
                                    privateAccess,
                                    staticAccess,
                                    lastHandlerGen, options, optionsEnabled);

            } else if (ctype.equals(Modules.WorkflowCommand)) {
                ArrayList cmdUris = new ArrayList();
                if (cmdres.hasProperty(Modules.workflow_commands)) {
                    Seq cmds = cmdres.getProperty(Modules.workflow_commands).getSeq();
                    for (NodeIterator i = cmds.iterator(); i.hasNext();) {
                        RDFNode n = i.nextNode();
                        if (n.canAs(Resource.class)) {
                            Resource nr = (Resource) n.as(Resource.class);
                            cmdUris.add(nr.getURI());
                        }
                    }
                }
                String ehtype = cmdres.hasProperty(Modules.error_handler_type)
                        ? cmdres.getProperty(Modules.error_handler_type).getString()
                        : CommandDesc.ERROR_HANDLER_IGNORE;
                String ehprompt = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_prompt_message)
                        ? cmdres.getProperty(Modules.error_handler_prompt_message).getString()
                        : null;
                String ehemail = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_email)
                        ? cmdres.getProperty(Modules.error_handler_notify_email).getString()
                        : null;
                final String ehsubject = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_subject)
                        ? cmdres.getProperty(Modules.error_handler_notify_subject).getString()
                        : null;
                final String ehmessagefile = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_messagefile)
                        ? cmdres.getProperty(Modules.error_handler_notify_messagefile).getString()
                        : null;
                String ehcmduri = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                                  && cmdres.hasProperty(Modules.error_handler_command)
                                  && cmdres.getProperty(Modules.error_handler_command).getObject().isResource()
                                  ? cmdres.getProperty(Modules.error_handler_command).getResource().getURI()
                                  : null;
                int threadCount = cmdres.hasProperty(Modules.thread_count)
                        ? cmdres.getProperty(Modules.thread_count).getInt()
                        : 0;
                String ehreportmsg = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_report_message)
                        ? cmdres.getProperty(Modules.error_handler_report_message).getString()
                        : null;
                String ehquiet = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_quiet)
                        ? cmdres.getProperty(Modules.error_handler_quiet).getString()
                        : String.valueOf(false);

                String shemail = cmdres.hasProperty(Modules.success_handler_notify_email)
                        ? cmdres.getProperty(Modules.success_handler_notify_email).getString()
                        : null;
                String shsubject = cmdres.hasProperty(Modules.success_handler_notify_subject)
                        ? cmdres.getProperty(Modules.success_handler_notify_subject).getString()
                        : null;
                String shmessagefile = cmdres.hasProperty(Modules.success_handler_notify_messagefile)
                        ? cmdres.getProperty(Modules.success_handler_notify_messagefile).getString()
                        : null;
                cmr = Utility.workflowCommandMapRef(cname,
                        ((Literal) ((RDFNode) rb.get("desc")).as(Literal.class)).getString(),
                        cmdUris,
                        ehtype,
                        ehprompt,
                        ehemail,
                        ehsubject,
                        ehmessagefile,
                        ehcmduri,
                        ehreportmsg,
                        Boolean.valueOf(ehquiet).booleanValue(),
                        shemail, shsubject, shmessagefile,
                        threadCount,
                        uri,
                        moduleUri,
                        null,
                        privateAccess,
                        staticAccess,
                        lastHandlerGen, options, optionsEnabled);

            } else if (ctype.equals(Modules.DispatchCommand)) {
                String ehtype = cmdres.hasProperty(Modules.error_handler_type)
                        ? cmdres.getProperty(Modules.error_handler_type).getString()
                        : CommandDesc.ERROR_HANDLER_IGNORE;
                String ehprompt = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_prompt_message)
                        ? cmdres.getProperty(Modules.error_handler_prompt_message).getString()
                        : null;
                String ehemail = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_email)
                        ? cmdres.getProperty(Modules.error_handler_notify_email).getString()
                        : null;
                final String ehsubject = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_subject)
                        ? cmdres.getProperty(Modules.error_handler_notify_subject).getString()
                        : null;
                final String ehmessagefile = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_notify_messagefile)
                        ? cmdres.getProperty(Modules.error_handler_notify_messagefile).getString()
                        : null;
                String ehcmduri = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                                  && cmdres.hasProperty(Modules.error_handler_command)
                                  && cmdres.getProperty(Modules.error_handler_command).getObject().isResource()
                                  ? cmdres.getProperty(Modules.error_handler_command).getResource().getURI()
                                  : null;
                int threadCount = cmdres.hasProperty(Modules.thread_count)
                        ? cmdres.getProperty(Modules.thread_count).getInt()
                        : 0;
                String threadCountAttr = cmdres.hasProperty(Modules.dispatch_thread_count_attribute)
                                     ? cmdres.getProperty(Modules.dispatch_thread_count_attribute).getString()
                                     : null;
                String ehreportmsg = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_report_message)
                        ? cmdres.getProperty(Modules.error_handler_report_message).getString()
                        : null;
                String ehquiet = CommandDesc.ERROR_HANDLER_HANDLER.equals(ehtype)
                        && cmdres.hasProperty(Modules.error_handler_quiet)
                        ? cmdres.getProperty(Modules.error_handler_quiet).getString()
                        : String.valueOf(false);

                String shemail = cmdres.hasProperty(Modules.success_handler_notify_email)
                        ? cmdres.getProperty(Modules.success_handler_notify_email).getString()
                        : null;
                String shsubject = cmdres.hasProperty(Modules.success_handler_notify_subject)
                        ? cmdres.getProperty(Modules.success_handler_notify_subject).getString()
                        : null;
                String shmessagefile = cmdres.hasProperty(Modules.success_handler_notify_messagefile)
                        ? cmdres.getProperty(Modules.success_handler_notify_messagefile).getString()
                        : null;
                String dispatchCommand = cmdres.hasProperty(Modules.dispatch_command)
                                         ? cmdres.getProperty(Modules.dispatch_command).getString() : null;

                String requireMatch = cmdres.hasProperty(Modules.dispatch_require_match)
                                 ? cmdres.getProperty(Modules.dispatch_require_match).getString()
                                 : String.valueOf(false);
                String requireMatchAttr = cmdres.hasProperty(Modules.dispatch_require_match_attribute)
                                 ? cmdres.getProperty(Modules.dispatch_require_match_attribute).getString()
                                 : null;
                String sortOrder = cmdres.hasProperty(Modules.dispatch_sortorder)
                                         ? cmdres.getProperty(Modules.dispatch_sortorder).getString() : null;
                String sortOrderAttr = cmdres.hasProperty(Modules.dispatch_sortorder_attribute)
                                         ? cmdres.getProperty(Modules.dispatch_sortorder_attribute).getString() : null;
                String sortkey = cmdres.hasProperty(Modules.dispatch_sortkey)
                                         ? cmdres.getProperty(Modules.dispatch_sortkey).getString() : null;
                String sortkeyAttr = cmdres.hasProperty(Modules.dispatch_sortkey_attribute)
                                         ? cmdres.getProperty(Modules.dispatch_sortkey_attribute).getString() : null;
                String strategy = cmdres.hasProperty(Modules.dispatch_strategy)
                                  ? cmdres.getProperty(Modules.dispatch_strategy).getString() : null;
                String strategyAttr = cmdres.hasProperty(Modules.dispatch_strategy_attribute)
                                  ? cmdres.getProperty(Modules.dispatch_strategy_attribute).getString() : null;
                String dispatchOptions = cmdres.hasProperty(Modules.dispatch_options)
                                  ? cmdres.getProperty(Modules.dispatch_options).getString() : null;
                String dispatchOptionsAttr = cmdres.hasProperty(Modules.dispatch_options_attribute)
                                  ? cmdres.getProperty(Modules.dispatch_options_attribute).getString() : null;
                String targetType = cmdres.hasProperty(Modules.dispatch_target_type)
                                  ? cmdres.getProperty(Modules.dispatch_target_type).getString() : null;
                String resourceName = cmdres.hasProperty(Modules.dispatch_resource_name)
                                  ? cmdres.getProperty(Modules.dispatch_resource_name).getString() : null;
                String resourceNameAttr = cmdres.hasProperty(Modules.dispatch_resource_name_attribute)
                                  ? cmdres.getProperty(Modules.dispatch_resource_name_attribute).getString() : null;
                String resourceType = cmdres.hasProperty(Modules.dispatch_resource_type)
                                  ? cmdres.getProperty(Modules.dispatch_resource_type).getString() : null;
                String resourceTypeAttr = cmdres.hasProperty(Modules.dispatch_resource_type_attribute)
                                  ? cmdres.getProperty(Modules.dispatch_resource_type_attribute).getString() : null;
                String resourceOrder = cmdres.hasProperty(Modules.dispatch_resource_order)
                                  ? cmdres.getProperty(Modules.dispatch_resource_order).getString() : null;
                String resourceOrderAttr = cmdres.hasProperty(Modules.dispatch_resource_order_attribute)
                                  ? cmdres.getProperty(Modules.dispatch_resource_order_attribute).getString() : null;

                cmr = Utility.dispatchCommandMapRef(cname,
                        ((Literal) ((RDFNode) rb.get("desc")).as(Literal.class)).getString(),
                        ehtype,
                        ehprompt,
                        ehemail,
                        ehsubject,
                        ehmessagefile,
                        ehcmduri,
                        ehreportmsg,
                        Boolean.valueOf(ehquiet).booleanValue(),
                        shemail,
                        shsubject,
                        shmessagefile,
                        threadCount,
                        uri,
                        moduleUri,
                        null,
                        privateAccess,
                        staticAccess,
                        lastHandlerGen,
                        options,
                        optionsEnabled,
                        dispatchCommand,
                        Boolean.valueOf(requireMatch).booleanValue(),
                        sortOrder,
                        sortkey,
                        strategy,
                        dispatchOptions,
                        targetType,
                        resourceName,
                        resourceType,
                        resourceOrder, requireMatchAttr, sortOrderAttr, sortkeyAttr, strategyAttr, dispatchOptionsAttr,
                        resourceNameAttr, resourceTypeAttr, resourceOrderAttr, threadCountAttr);

            } else {
                logger.warn("Unknown command class found: " + ctype + " attached to module " + moduleUri);
                continue;
            }

            // if the cache already has a command by that name, then
            if (cached.containsKey(cname.toLowerCase())) {
                CommandMapRef lower = (CommandMapRef) cached.get(cname.toLowerCase());

                //if it is not marked as overriding another command then
                if (null == lower.getOverriddenModuleURI()) {

                    //set the overridden module to this module
                    cached.put(cname.toLowerCase(),
                            Utility.commandMapRef(lower,
                                    lower.getMaprefUri(),
                                    lower.getOwnerModuleURI(),
                                    moduleUri,
                                    privateAccess,
                                    staticAccess));

                    logger.debug("set command :" + cname + " owned by " + lower.getOwnerModuleURI() + " to override "
                            + moduleUri);
                }
                //make note that this uri is overridden by the other command, to use when resolving workflows' commands
                overrides.put(uri, cached.get(cname.toLowerCase()));

                //skip the overridden command
                continue;
            }
            logger.debug("add command :" + cname + " owned by " + moduleUri);
            l.add(cmr);
            cached.put(cname.toLowerCase(), cmr);
        }
        return l;
    }

    /**
     * @return Collection of CommandMapRef instances.
     * @throws MbuilderException
     */
    public Collection exec() throws MbuilderException {
        HashMap cmds = new HashMap();
        HashMap overs = new HashMap();
        Resource start = getModel().getResource(moduleUri);
        ArrayList mods = new ArrayList();
        mods.add(start);
        for (int i = 0; i < mods.size(); i++) {
            Resource res = (Resource) mods.get(i);
            getCommands(getModel(), res.getURI(), cmds, overs, moduleUri, searchCommandName);
            NodeIterator ni = getModel().listObjectsOfProperty(res, RDFS.subClassOf);
            while (ni.hasNext()) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource n = (Resource) node.as(Resource.class);
                    mods.add(n);
                }
            }
        }

        //now resolve all workflows' commands, so that they use the correct command if
        //the original member of the workflow has been overridden.

        ArrayList l = new ArrayList();
        //iterate through the commands
        for (Iterator i = cmds.values().iterator(); i.hasNext();) {
            CommandMapRef ref = (CommandMapRef) i.next();
            if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(ref.getCommandType())) {
                //if it is a workflow , then see if any of its commands are overridden
                ArrayList uris = new ArrayList();
                for (Iterator j = ref.getWorkflowCommands().iterator(); j.hasNext();) {
                    String cmdUri = (String) j.next();
                    if (overs.containsKey(cmdUri)) {
                        CommandMapRef ov = (CommandMapRef) overs.get(cmdUri);
                        //replace the command with the command that overrides it
                        uris.add(ov.getMaprefUri());
                    } else {
                        uris.add(cmdUri);
                    }
                }
                //also see if the error handler command was overridden.
                String errUri = ref.getErrorHandlerCommandURI();
                if (null != errUri && overs.containsKey(errUri)) {
                    CommandMapRef errcmd = (CommandMapRef) overs.get(errUri);
                    errUri = errcmd.getMaprefUri();
                }
                //make the new CommandMapRef
                CommandMapRef n = Utility.workflowCommandMapRef(ref.getName(),
                        ref.getDescription(),
                        uris,
                        ref.getErrorHandlerType(),
                        ref.getErrorHandlerPrompt(),
                        ref.getErrorHandlerNotifyEmail(),
                        ref.getErrorHandlerNotifySubject(),
                        ref.getErrorHandlerNotifyMessagefile(),
                        errUri,
                        ref.getErrorHandlerReportMessage(),
                        ref.isErrorHandlerQuiet(),
                        ref.getSuccessHandlerNotifyEmail(),
                        ref.getSuccessHandlerNotifySubject(),
                        ref.getSuccessHandlerNotifyMessagefile(),
                        ref.getThreadCount(),
                        ref.getMaprefUri(),
                        ref.getOwnerModuleURI(),
                        ref.getOverriddenModuleURI(),
                        ref.isPrivateAccess(),
                        ref.isStaticAccess(),
                        ref.getLastHandlerGenerationDate(),
                        ref.getCommandlineOptions(),
                        ref.isCommandlineOptionsEnabled());
                l.add(n);
            } else {
                l.add(ref);
            }

        }


        return l;
    }
}
