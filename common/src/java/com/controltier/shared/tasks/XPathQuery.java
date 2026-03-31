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
* XPathQuery.java
* 
* User: greg
* Created: Mar 6, 2007 12:45:56 PM
* $Id: XPathQuery.java 9314 2009-07-04 01:01:45Z gschueler $
*/
package com.controltier.shared.tasks;

import org.apache.tools.ant.Task;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.dom4j.io.SAXReader;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Node;
import org.dom4j.Attribute;
import org.dom4j.Element;

import java.io.File;
import java.util.List;
import java.util.Iterator;


/**
 * XPathQuery is a basic xpath query task.
 *
 * &lt;xpathquery xmldocument="filepath" xpath="query" resultproperty="propertyname" failIfMultipleMatches="true/false"&gt;
 *
 * The xpath is performed on the document. The first node's string value is set as the result property.
 * If multiple nodes match and failIfMultipleMatches=true then a buildexception is thrown.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9314 $
 */
public class XPathQuery extends Task {
    private File xmldocument;
    private String xpath;
    private String resultproperty;
    private boolean failIfMultipleMatches;
    private boolean failIfUnmatched=true;
    private boolean listMultipleMatches=false;
    private String delimiter=",";

    public void execute() throws BuildException {
        validate();
        try {
            SAXReader reader = new SAXReader();
            Document doc = reader.read(getXmldocument());
            List l = doc.selectNodes(getXpath());
            if((null==l || l.size()<1) && isFailIfUnmatched()) {
                throw new BuildException("Xpath query had no matches: " + getXpath()+": "+getXmldocument().getAbsolutePath());
            }else if ((null == l || l.size() < 1) && !isFailIfUnmatched()) {
                getProject().log("Xpath query had no matches: " + getXpath() + ": " + getXmldocument().getAbsolutePath(), Project.MSG_DEBUG);
                return;
            }

            if(isFailIfMultipleMatches() && l.size()>1) {
                throw new BuildException("Xpath query matched multiple nodes: " + l.size() + ": " + getXpath());
            }
            if(!listMultipleMatches){
                Node n = doc.selectSingleNode(getXpath());
                if(n instanceof Attribute) {
                    Attribute a = (Attribute) n;
                    getProject().setProperty(getResultproperty(), a.getValue());
                }else if(n instanceof Element) {
                    Element e = (Element) n;
                    getProject().setProperty(getResultproperty(), e.getStringValue());
                }else {
                    throw new BuildException("Unexpected node type: " + n.getClass().getName());
                }
            }else{
                StringBuffer sb = new StringBuffer();
                for (Iterator i = l.iterator(); i.hasNext() ;) {
                    Node n = (Node) i.next();
                    if(sb.length()>0) {
                        sb.append(getDelimiter());
                    }
                    if(n instanceof Attribute) {
                        Attribute a = (Attribute) n;
                        sb.append(a.getValue());
                    }else if(n instanceof Element) {
                        Element e = (Element) n;
                        sb.append(e.getStringValue());
                    }else {
                        throw new BuildException("Unexpected node type: " + n.getClass().getName());
                    }
                }
                getProject().setProperty(getResultproperty(), sb.toString());
            }
        } catch (DocumentException e) {
            throw new BuildException("Error parsing XML: " + e.getMessage(), e);
        }
    }

    private void validate() {
        if(null==getXmldocument()||!getXmldocument().exists()) {
            throw new BuildException("xmldocument is missing or the file does not exist");
        }
        if(null==getXpath()) {
            throw new BuildException("xpath is missing");
        }
        if(null==getResultproperty()) {
            throw new BuildException("resultproperty is missing");
        }
    }

    public File getXmldocument() {
        return xmldocument;
    }

    public void setXmldocument(File xmldocument) {
        this.xmldocument = xmldocument;
    }

    public String getXpath() {
        return xpath;
    }

    public void setXpath(String xpath) {
        this.xpath = xpath;
    }

    public String getResultproperty() {
        return resultproperty;
    }

    public void setResultproperty(String resultproperty) {
        this.resultproperty = resultproperty;
    }

    public boolean isFailIfMultipleMatches() {
        return failIfMultipleMatches;
    }

    public void setFailIfMultipleMatches(boolean failIfMultipleMatches) {
        this.failIfMultipleMatches = failIfMultipleMatches;
    }
    public boolean isListMultipleMatches() {
        return listMultipleMatches;
    }

    public void setListMultipleMatches(boolean listMultipleMatches) {
        this.listMultipleMatches = listMultipleMatches;
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public boolean isFailIfUnmatched() {
        return failIfUnmatched;
    }

    public void setFailIfUnmatched(boolean failIfUnmatched) {
        this.failIfUnmatched = failIfUnmatched;
    }
}
