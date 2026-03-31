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
 * QParser.java
 * 
 * User: greg
 * Created: Jun 22, 2005 3:39:04 PM
 * $Id: QParser.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.DepoQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.Format;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * QParser is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class QParser {
    static Logger log = Logger.getLogger(QParser.class);

    public static class ParserException extends Exception {
        public ParserException() {
            super();
        }

        public ParserException(String s) {
            super(s);
        }

        public ParserException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public ParserException(Throwable throwable) {
            super(throwable);
        }
    }

    private static HashMap shortcutURIs = new HashMap();

    static {
        shortcutURIs.put("Node", Types.Node.getURI());
        shortcutURIs.put("Assembly", Types.Assembly.getURI());
        shortcutURIs.put("Package", Types.Package.getURI());
        shortcutURIs.put("Deployment", Types.Deployment.getURI());
        shortcutURIs.put("Resource", Types.Resource.getURI());
        shortcutURIs.put("Setting", Types.Setting.getURI());
        shortcutURIs.put("Statistic", Types.Statistic.getURI());
        shortcutURIs.put("Service", Types.Service.getURI());
        shortcutURIs.put("Mediator", Types.Mediator.getURI());
    }

    /**
     * Parse a string query, splitting at newlines, commas, and ^ to
     * get the clauses.
     * @param input
     * @return
     * @throws ParserException
     */
    public static Model parseModel(String input) throws ParserException {
        return parseModel(input.split("(\\r|\\n|,|\\^)+"));

    }
    /**
     * Parse a query based on the input array.  Starts at the beginning of the
     * array.
     * @param input
     * @return
     * @throws ParserException
     */
    public static Model parseModel(String[] input) throws ParserException {
        return parseModel(input, 0);
    }

    /**
     * Parses a query based on a simple query language.<br>
     * Each array entry is a "clause" in the query, or a marker for closing an enclosing clause.<br>
     * The first clause is found in position <i>start</i>.<br>
     * The format of each clause can be:<br>
     * <ul>
     * <li><i>restrictionName</i>:(-,&lt;,&gt;,~)value</li>
     * <li>! (Negate next text/resource clause)</li>
     * <li>NOT (same as !)</li>
     * <li><i>relationName</i>:(-)(<i>resultKey</i>){</li>
     * <li>} (close current relation clause)</li>
     * <li>. (close all enclosing relation clauses and end query)</li>
     * </ul>
     * For the normal restrictions, the operators have these uses:
     * <dl>
     * <dt>-</dt>
     * <dd>Reverse the direction of this resource restriction</dd>
     * <dt>&lt;</dt>
     * <dd>LESS-THAN operator for numeric restriction</dd>
     * <dt>&gt;</dt>
     * <dd>GREATER-THAN operator for numeric restriction</dd>
     * <dt>~</dt>
     * <dd>REGEX operator for text restriction</dd>
     * </dl>
     * The <i>resultKey</i> on a relationship restriction defines a key used to get the URI
     * of the matching resource in the result set.
     * @param input
     * @param start
     * @return
     * @throws ParserException
     */
    public static Model parseModel(String[] input, int start) throws ParserException {
        Model m = ModelFactory.createDefaultModel();
        m.setNsPrefix("d", Types.getURI());
        m.setNsPrefix("dq", DepoQuery.getURI());
        m.setNsPrefix("rdf", RDF.getURI());
        m.setNsPrefix("rdfs", RDFS.getURI());
        m.setNsPrefix("ds", KM.getURI());
        Resource currentclause = m.createResource(DepoQuery.Query);
        Pattern relpat = Pattern.compile("^(.*?):\\s*(-)?([^\\{\\s]*)?\\{\\s*$");
        Pattern linepat = Pattern.compile("^(.*?):(.*)$");
        Pattern uripat = Pattern.compile("^<(.*)>$");
        Pattern stringpat = Pattern.compile("^\"(.*)\"$");
        ArrayList clauses = new ArrayList();
        boolean pushedNegative = false;

        for (int i = start; i < input.length; i++) {
            String line = input[i];
            if ("".equals(line.trim())) {
                continue;
            } else if ("!".equals(line.trim()) || "NOT".equalsIgnoreCase(line.trim())) {
                pushedNegative = !pushedNegative;
                continue;
            } else if ("}".equals(line.trim())) {
                if (clauses.size() > 0) {
                    currentclause = (Resource) clauses.remove(clauses.size() - 1);
                } else {
                    throw new ParserException("'}' token was unexpected");
                }
                continue;
            } else if (".".equals(line.trim())) {
                if (clauses.size() > 0) {
                    currentclause = (Resource) clauses.get(0);
                    clauses.clear();
                }
                break;
            }
            String name = null;
            String value = null;
            Resource valres = null;
            boolean negate = pushedNegative;
            pushedNegative = false;
            boolean reverse = false;
            int operator = 0;
            boolean regex = false;
            Matcher match = linepat.matcher(line);
            Matcher m1 = relpat.matcher(line);
            if (m1.matches()) {
                //a relation restriction
                name = m1.group(1).trim();
                reverse = m1.group(2) != null;
                String key = m1.group(3);
                Resource relres = m.createResource(DepoQuery.RelationRestriction);
                Property p = QueryConstants.relationPropertyForName(name);
                if(null==p){
                    throw new ParserException("Unrecognized relation property name: " + name);
                }
                relres.addProperty(DepoQuery.restriction_property, p);
                if (reverse) {
                    relres.addProperty(DepoQuery.restriction_reverse, reverse);
                }
                if(null!=key){
                    relres.addProperty(RDFS.label, key);
                }
                currentclause.addProperty(DepoQuery.restriction, relres);
                clauses.add(currentclause);
                currentclause = relres;

            } else if (match.matches()) {
                name = match.group(1).trim();
                value = match.group(2).trim();
                if (value.charAt(0) == '-' && value.length() > 1) {
                    reverse = true;
                    value = value.substring(1);
                }
                Matcher m2 = uripat.matcher(value);
                if (m2.matches()) {
                    String uri = m2.group(1);
                    uri = resolveURIWithPrefix(uri);
                    if (shortcutURIs.containsKey(uri)) {
                        uri = (String) shortcutURIs.get(uri);
                    }

                    valres = ResourceFactory.createResource(uri);
                } else {
                    if (value.charAt(0) == '<' && value.length() > 1) {
                        operator = -1;
                        value = value.substring(1);
                    } else if (value.charAt(0) == '>' && value.length() > 1) {
                        operator = 1;
                        value = value.substring(1);
                    } else if (value.charAt(0) == '~' && value.length() > 1) {
                        regex = true;
                        value = value.substring(1);
                    }
                    Matcher m3 = stringpat.matcher(value);

                    if (m3.matches()) {
                        value = m3.group(1);
                    }
                }

                Resource res = m.createResource(DepoQuery.Restriction);
                if (null != valres) {
                    //resource restriction
                    Property p = QueryConstants.resourcePropertyForName(name);
                    if (null == p) {
                        throw new ParserException("Unrecognized property name: " + name);
                    }
                    res.addProperty(DepoQuery.restriction_property, p);
                    res.addProperty(DepoQuery.restriction_value, valres);
                    if (reverse) {
                        res.addProperty(DepoQuery.restriction_reverse, reverse);
                    }
                    if (negate) {
                        res.addProperty(DepoQuery.restriction_negate, negate);
                    }
                } else {
                    Property dateprop = QueryConstants.datePropertyForName(name);
                    if (null != dateprop) {
                        res.addProperty(DepoQuery.restriction_property, dateprop);
                        boolean read = false;
                        try {
                            Date valdate = new SimpleDateFormat(Format.stampFormatString).parse(value);
                            res.addProperty(DepoQuery.restriction_value,
                                            valdate.getTime());
                            read = true;
                        } catch (ParseException e) {

                        }
                        if (!read) {
                            try {
                                res.addProperty(DepoQuery.restriction_value,
                                                Long.parseLong(value));
                                read = true;
                            } catch (NumberFormatException e) {

                            }

                        }
                        if (!read) {
                            throw new ParserException("[line \"+i+\"] value for date query parameter not parseable as date: "
                                                      + value);
                        }
                        res.addProperty(DepoQuery.restriction_operator,
                                        operator == 0 ? "=" : operator < 0 ? "<" : ">");
                    } else {
                        Property prop = QueryConstants.textPropertyForName(name);
                        if (null == prop) {
                            throw new ParserException("[line " + i + "] property name not recognized: " + name);
                        }
                        res.addProperty(DepoQuery.restriction_property, prop);
                        res.addProperty(DepoQuery.restriction_value, value);
                        if (negate) {
                            res.addProperty(DepoQuery.restriction_negate, negate);
                        }
                        res.addProperty(DepoQuery.restriction_operator, regex ? "~" : "=");
                    }
                }
                currentclause.addProperty(DepoQuery.restriction, res);


            } else {
                log.warn("Unrecognized input: '" + line + "'");
            }
        }
        if (clauses.size() > 0) {
            throw new ParserException("[line EOF] incomplete clause group");
        }
        return m;
    }

    private static String resolveURIWithPrefix(String in) {
        if (in.startsWith("depo:") && in.length() > 5) {
            return Types.getURI() + in.substring(5);
        } else if (in.startsWith("dsys:") && in.length() > 5) {
            return KM.getURI() + in.substring(5);
        } else if (in.startsWith("rdf:") && in.length() > 4) {
            return RDF.getURI() + in.substring(4);
        } else if (in.startsWith("rdfs:") && in.length() > 5) {
            return RDFS.getURI() + in.substring(5);
        }
        return in;
    }

    public static Query parse(String input) throws ParserException, QueryService.InvalidQueryException {
        return QueryService.getQuery(parseModel(input));
    }

    public static void main(String[] args) throws IOException, ParserException {
        StringBuffer sb = new StringBuffer();
        if (args.length > 1) {
            for (int i = 1; i < args.length; i++) {
                String arg = args[i];
                sb.append(arg).append("\n");
            }

        } else {
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            String input = br.readLine();
            while (input != null && !".".equals(input.trim())) {

                sb.append(input).append("\n");
                input = br.readLine();
            }
        }
        log.warn("input: " + sb.toString());
        Model m = parseModel(sb.toString());
        m.write(System.out, args.length > 0 ? args[0] : "RDF/XML");
    }
}
