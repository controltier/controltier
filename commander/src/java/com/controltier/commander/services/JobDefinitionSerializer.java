/*
 * Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * More information on this software can be found at: http://controltier.org
 *
 */

/*
* JobDefinitionSerializer.java
* 
* User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
* Created: Feb 17, 2010 3:10:23 PM
* $Id$
*/
package com.controltier.commander.services;

import com.controltier.ctl.Constants;
import com.controltier.ctl.cli.CLIUtils;
import com.controltier.ctl.common.context.IExecutionContext;
import com.controltier.ctl.dispatcher.IDispatchedScript;
import com.controltier.ctl.execution.ExecutionUtils;
import com.controltier.ctl.tasks.controller.node.NodeSet;
import org.dom4j.Document;
import org.dom4j.DocumentFactory;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;

import java.io.*;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JobDefinitionSerializer utility converts execution contexts to jobs.xml formatted XML.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class JobDefinitionSerializer {
    /**
     * Serialize a script dispatch into jobs.xml format
     *
     * @param dispatchdef the script dispatch descriptor
     *
     * @return the XML Document
     * @throws java.io.IOException if the input IDispatchedScript throws it when accessing script stream input.
     */
    public static Document serialize(final IDispatchedScript dispatchdef) throws IOException {
        if(null==dispatchdef) {
            throw new IllegalArgumentException("cannot be null");
        }
        final Document doc = DocumentFactory.getInstance().createDocument();
        final Element root = doc.addElement("joblist");
        final String loglevelstr = ExecutionUtils.getMessageLogLevel(dispatchdef.getLoglevel(), Constants.MSG_INFO)
            .toUpperCase();

        final Element job = addJobBasic(root, "ctl-exec commandline job", loglevelstr);

        addScriptDispatch(dispatchdef, job);

        addNodefilters(job, dispatchdef.getNodeSet());

        return doc;
    }

    private static Element addJobBasic(final Element root, final String jobName, final String loglevel) {
        final Element job = root.addElement("job");
        job.addElement("name").addText(jobName);
        job.addElement("description").addText(jobName);
        job.addElement("additional");
        job.addElement("loglevel").addText(loglevel);
        return job;
    }

    /**
     * Add script dispatch content to the job element
     *
     * @param dispatchdef dispatch definition
     * @param job         job element
     * @throws java.io.IOException if the input IDispatchedScript throws it when accessing script stream input.
     */
    private static void addScriptDispatch(final IDispatchedScript dispatchdef, final Element job) throws IOException {
        if(null== dispatchdef.getFrameworkProject()) {
            throw new IllegalArgumentException("No project is specified");
        }
        final Element ctx = job.addElement("context");
        ctx.addElement("project").addText(dispatchdef.getFrameworkProject());
        final InputStream stream = dispatchdef.getScriptAsStream();
        if (null != dispatchdef.getScript() || null != stream) {

            //full script
            final Element script = job.addElement("script");
            if(null!= dispatchdef.getScript()){
                script.addCDATA(dispatchdef.getScript());
            }else{
                //serialize script inputstream and add string to dom
                final StringWriter sw = new StringWriter();
                copyReader(new InputStreamReader(stream), sw, 10240);
                sw.flush();
                script.addCDATA(sw.toString());
            }
            if (null != dispatchdef.getArgs() && dispatchdef.getArgs().length > 0) {
                final Element argstring = job.addElement("scriptargs");
                argstring.addText(CLIUtils.generateArgline(null, dispatchdef.getArgs()));
            }
        } else if (null != dispatchdef.getServerScriptFilePath()) {
            //server-local script filepath
            final Element filepath = job.addElement("scriptfile");
            filepath.addText(dispatchdef.getServerScriptFilePath());
            if (null != dispatchdef.getArgs() && dispatchdef.getArgs().length>0) {
                final Element argstring = job.addElement("scriptargs");
                argstring.addText(CLIUtils.generateArgline(null, dispatchdef.getArgs()));
            }
        } else if (null != dispatchdef.getArgs() && dispatchdef.getArgs().length > 0) {
            //shell command
            final Element exec = job.addElement("exec");
            exec.addText(CLIUtils.generateArgline(null, dispatchdef.getArgs()));
        } else {
            throw new IllegalArgumentException("Dispatched script did not specify a command, script or filepath");
        }


    }

    /**
     * Serialize a command execution context into jobs.xml format
     *
     * @param context the execution context
     *
     * @return the XML document
     */
    public static Document serialize(final IExecutionContext context) {
        if (null == context) {
            throw new IllegalArgumentException("cannot be null");
        }
        final Document doc = DocumentFactory.getInstance().createDocument();
        final Element root = doc.addElement("joblist");
        final String loglevelstr = ExecutionUtils.getMessageLogLevel(context.getLoglevel(), Constants.MSG_INFO)
            .toUpperCase();
        final Element job = addJobBasic(root, "ctl commandline job", loglevelstr);

        addCommandExecution(context, job);

        addNodefilters(job, context.getNodeSet());

        return doc;
    }

    /**
     * Add nodefilter and dispatch element to job element for the nodeset, if not null
     *
     * @param job     job element
     * @param nodeset NodeSet, or null
     */
    private static void addNodefilters(final Element job, final NodeSet nodeset) {
        final int threadcount = (null != nodeset) && (nodeset.getThreadCount() > 1) ? nodeset.getThreadCount() : 1;
        final boolean keepgoing = null != nodeset && nodeset.isKeepgoing();

        if (null != nodeset && (null != nodeset.getInclude() && !nodeset.getInclude().isBlank()
                                || null != nodeset.getExclude() && !nodeset.getExclude().isBlank())) {
            final Element filters = job.addElement("nodefilters");
            filters.addAttribute("excludeprecedence", Boolean.toString(nodeset.getExclude().isDominant() || !nodeset
                .getInclude().isDominant()));
            if (!nodeset.getExclude().isBlank()) {
                final NodeSet.Exclude exclude = nodeset.getExclude();
                final Element exc = filters.addElement("exclude");
                for (final NodeSet.FILTER_ENUM fkey : NodeSet.FILTER_ENUM.values()) {
                    final String s = fkey.value(exclude);
                    if (null != s && !"".equals(s)) {
                        exc.addElement(fkey.getName()).addText(s);
                    }
                }
            }
            if (!nodeset.getInclude().isBlank()) {
                final NodeSet.Include include = nodeset.getInclude();
                final Element inc = filters.addElement("include");
                for (final NodeSet.FILTER_ENUM fkey : NodeSet.FILTER_ENUM.values()) {
                    final String s = fkey.value(include);
                    if (null != s && !"".equals(s)) {
                        inc.addElement(fkey.getName()).addText(s);
                    }
                }
            }
        }
        final Element dispatch = job.addElement("dispatch");
        dispatch.addElement("threadcount").addText(Integer.toString(threadcount));
        dispatch.addElement("keepgoing").addText(Boolean.toString(keepgoing));

    }

    /**
     * Add command context info for the job to the element
     *
     * @param context context info
     * @param job     job element
     */
    private static void addCommandExecution(final IExecutionContext context, final Element job) {
        if (context.isExecutableContext()) {
            final Element ctx = job.addElement("context");
            if (context.isObjectContext()) {
                ctx.addElement("project").addText(context.getObjectContext().getFrameworkProject());
                ctx.addElement("type").addText(context.getObjectContext().getResourceType());
                ctx.addElement("object").addText(context.getObjectContext().getResourceName());
            } else if (context.isCommandContext()) {
                ctx.addElement("project").addText(context.getCommandContext().getFrameworkProject());
                ctx.addElement("type").addText(context.getCommandContext().getType());
            }
            ctx.addElement("command").addText(context.getCommandContext().getCommand());
            if (null != context.getArgs() && 0 != context.getArgs().length) {
                final Element opts = ctx.addElement("options");
                final TreeMap<String, String> optsmap = new TreeMap<String, String>();
                final Pattern pat = Pattern.compile("^-(.*)$");
                boolean m1 = false;
                String buf = null;
                String key = null;
                for (final String arg : context.getArgs()) {
                    final Matcher m = pat.matcher(arg);
                    if (m.matches()) {
                        if (null != key) {
                            optsmap.put(key, null != buf ? buf : m1 ? "true" : "");
                            buf = null;
                        }
                        key = m.group(1);
                        m1 = true;
                    } else {
                        m1 = false;
                        if (null != buf) {
                            buf += " ";
                        }
                        buf = null != buf ? buf + arg : arg;
                    }
                }
                if (null != key) {
                    optsmap.put(key, null != buf ? buf : m1 ? "true" : "");
                }
                for (final String okey : optsmap.keySet()) {
                    final Element option = opts.addElement("option");
                    option.addAttribute("name", okey);
                    option.addAttribute("value", optsmap.get(okey));
                }

            }
        }
    }

    /**
     * Convert the input context to a Jobs.xml document and serialize it to the given file.
     *
     * @param context the input context
     * @param file    destination file
     *
     * @throws IOException if an error occurs
     */
    public static void serializeToFile(final IExecutionContext context, final File file) throws IOException {
        final Document doc = serialize(context);
        serializeDocToFile(file, doc);
    }
    /**
     * Convert the input script context to a Jobs.xml document and serialize it to the given file.
     *
     * @param script the input dispatch script
     * @param file    destination file
     *
     * @throws IOException if an error occurs
     */
    public static void serializeToFile(final IDispatchedScript script, final File file) throws IOException {
        final Document doc = serialize(script);
        serializeDocToFile(file, doc);
    }


    /**
     * Read the data from the Reader and writer it as text to the Writer
     *
     * @param in      inputstream
     * @param out     outpustream
     * @param bufSize size of the buffer
     *
     * @throws java.io.IOException if thrown by underlying io operations
     */
    private static void copyReader(final Reader in, final Writer out, final int bufSize) throws IOException {
        final char[] buffer = new char[bufSize];
        int c;
        c = in.read(buffer);
        while (c >= 0) {
            if (c > 0) {
                out.write(buffer, 0, c);
            }
            c = in.read(buffer);
        }
    }

    private static void serializeDocToFile(final File file, final Document doc) throws IOException {
        final OutputFormat format = OutputFormat.createPrettyPrint();
        final XMLWriter writer = new XMLWriter(new FileOutputStream(file), format);
        writer.write(doc);
        writer.flush();
    }
}
