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

//
// $Id: DepoProperty.java,v
//

package org.opendepo.services.property;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.StringTokenizer;


/**
 * DepoProperty is a wrapper of the Java Properties Class.  It attempts to give us functionality similar to ant property
 * files.  Ant allows references to variables to exist in a property setting. example property settings from a
 * hypothetical property file: foo = bar baz = ${foo}
 * <p/>
 * In java, properties.load() would assign "${foo}" to baz property in ant, baz property would be "bar" this class gives
 * us that functionality.
 *
 * @author Chuck Scott
 * @version %I%, %G%
 * @since JDK1.3
 */
public class DepoProperty {

    static Logger logger = Logger.getLogger(DepoProperty.class.getName());

    private Properties properties;

    /**
     * default constructor.
     *
     * @since JDK1.3
     */
    public DepoProperty() {
        this.properties = System.getProperties();
    }

    /**
     * constructor.
     *
     * @param propertyFile String representing property file to load
     *
     * @see String
     * @see DepoException
     *      <p/>
     *      <p/>
     *      loads <code>propertyFile</code> upon construction
     * @since JDK1.3
     */
    public DepoProperty(String propertyFile) {

        this.properties = System.getProperties();

        this.load(propertyFile);
    }

    /**
     * @param propertyFile String representing property file to load
     *
     * @see String
     * @since JDK1.3 return                          boolean
     *        <p/>
     *        <p/>
     *        loads additional property settings from <code>propertyFile</code> returns true if propertyFile was
     *        successfully read
     */
    public boolean load(String propertyFile) {
        try {
            this.properties.load(new FileInputStream(propertyFile));
        } catch (IOException e) {

            logger.error("error loading propertyFile, " + propertyFile + ", - " + e.getMessage());

            return false;
        }
        return true;
    }

    public boolean set(String keyString, String valueString) {
        if (null == valueString) {
            this.properties.setProperty(keyString, "");
        } else {
            this.properties.setProperty(keyString, valueString);
        }
        return true;
    }

    /**
     * returns the value of the property, expanding any property references embedded in the value.
     *
     * @param keyString Property key
     *
     * @return value string with property references expanded
     *
     * @see String
     * @since JDK1.3
     */
    public String get(final String keyString) {

        // 1st pass of expand, if no $'s then return value immediately,
        // otherwise go thru further passes of expand and resolve until not necessary.

        String rtnString = this.properties.getProperty(keyString);
        int dollarIndex = -1;
        if(null==rtnString) {
            return rtnString;
        }

        // call expand until no $'s left
        while (true) {
            String result=rtnString;
            result = this.expand(rtnString);
            if(null==result){
                break;
            }
            dollarIndex = result.indexOf('$');
            if (dollarIndex == -1) {
                rtnString = result;
                break;
            }
            if(result.equals(rtnString)){
                break;
            }
            rtnString=result;
        }
        return escapeBackslashes(rtnString);

    }

    /**
     * returns the expanded keyString containing potential embedded properties
     *
     * @param keyString String to expand
     * @param def       default String for keyString
     *
     * @return String
     *
     * @see String
     * @since JDK1.3
     */
    public String get(final String keyString, final String def) {
        final String rtnString = this.get(keyString);
        if(null==rtnString){
            return def;
        }
        return rtnString;
    }

    private String escapeBackslashes(String keyString){
        keyString = keyString.replaceAll("\\\\\\$", "\\$");
        keyString = keyString.replaceAll("\\\\\\{", "{");
        keyString = keyString.replaceAll("\\\\\\}", "}");
        keyString = keyString.replaceAll("\\\\\\\\", "\\\\");
        return keyString;
    }

    /** attempt to parse each property value to see if there are embedded property names to resolve.
     * Unresolved references are returned unexpanded (as-is).  Characters "${}\" can be escaped with backslash
     * to bypass expansion
     *
     */
    private String expand(final String keyString) {

        // look for ${<propName>}'s
        StringTokenizer keyStringTokenizer = new StringTokenizer(keyString, "${}\\", true);

        // return buffer
        StringBuffer sb = new StringBuffer();

        if (keyStringTokenizer.countTokens() == 1) {
            // we are done here since there is nothing but the final to be expanded string (no real
            // parsing necessary.

            return this.properties.getProperty(keyString);
        }


        // set all token indicators to false
        boolean dollar = false;
        boolean lp = false;
        boolean rp = false;
        boolean bs = false;

        String foundtoken = null;
        while (keyStringTokenizer.hasMoreTokens()) {

            // the token matching <propName> in ${<propName>}
            String expTok = null;

            // seen all tokens, so reset them for next occurrance
            if (dollar && lp && rp) {
                if (dollar) {
                    sb.append("$");
                }
                dollar = false;

                if (lp) {
                    sb.append("{");
                }
                lp = false;
                if (rp) {
                    sb.append("}");
                }
                rp = false;
            }

            // get next token based on any of $, {, } characters
            String tok = keyStringTokenizer.nextToken();
            logger.debug("token: " + tok);
            if (bs && ("$".equals(tok) || "{".equals(tok) || "}".equals(tok) || "\\".equals(tok))) {
                bs = false;
                sb.append("\\");
                sb.append(tok);
                continue;
            } else if (bs) {
                sb.append("\\");
                bs = false;
            }

            if ("\\".equals(tok)) {
                bs = true;
                continue;
            }

            // all token indicators false, means we have a passthru token, so just append to return buffer
//            if (!dollar && !lp && !rp) {
//                if (!tok.equals("$")) {
//                    sb.append(tok);
//                    continue;
//                }
//            }

            // seen ${, but not } => we should have a token here to expand
            if (dollar && lp && !rp) {
                // the prop to expand
                if (!tok.equals("}")) {
                    expTok = tok;
                    if (null != foundtoken) {
                        sb.append("$").append("{").append(foundtoken).append(expTok);
                        dollar = false;
                        lp = false;
                        foundtoken = null;
                        continue;
                    } else {
                        foundtoken = expTok;
                        continue;
                    }

                } else {
                    // the } token is now encountered
                    rp = true;
                    if (null != foundtoken) {
                        // append getProperty result of expTok
                        String expVal = this.properties.getProperty(foundtoken);
                        if (expVal == null) {
                            expVal = "${" + foundtoken + "}";
                            logger.error("No value found for property: "+expVal);
                        }
                        sb.append(expVal);
                        foundtoken = null;
                        dollar=false;
                        lp=false;
                        rp=false;
                    }
                    continue;
                }
            }

            // ensure we don't see $$, {$, }$
            if (tok.equals("$") && !dollar && !lp && !rp) {
                dollar = true;
            }

            // ensure $ is before {, and no {{ or }{
            else if (tok.equals("{") && dollar && !lp && !rp) {
                lp = true;
            }

            // ensure ${ is before }, and no }{
            else if (tok.equals("}") && dollar && lp && !rp) {
                rp = true;
            } else {
                if(dollar) {
                    sb.append("$");
                }
                dollar = false;

                if (lp) {
                    sb.append("{");
                }
                lp = false;
                if(rp) {
                    sb.append("}");
                }
                rp = false;
                sb.append(tok);
            }

        }
        if(dollar) {
            sb.append("$");
        }
        if(lp) {
            sb.append("{");
        }
        if(null!=foundtoken) {
            sb.append(foundtoken);
        }
        if (rp) {
            sb.append("}");
        }

        return sb.toString();

    }
}
