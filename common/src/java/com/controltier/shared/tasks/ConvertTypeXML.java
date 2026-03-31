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
* ConverTypeXML.java
* 
* User: greg
* Created: Feb 26, 2007 11:20:30 AM
* $Id: ConvertTypeXML.java 7769 2008-02-07 00:50:23Z gschueler $
*/
package com.controltier.shared.tasks;

import com.controltier.shared.convert.TypeXMLGeneratorException;
import com.controltier.shared.convert.TypeXMLProcessorException;
import com.controltier.shared.convert.TypeXMLUtility;
import com.controltier.shared.types.ConvertTypeXMLTo;
import com.controltier.shared.types.RDFFormat;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Task;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;


/**
 * ConverTypeXML task converts type.xml to RDF or vice-versa.
 * <br>
 * Usage:
 * Convert to XML:
 * <pre>
 * &lt;converttypexml
    to="xml"
    typerdf="${DIR}/type.rdf"
    modulerdf="${DIR}/module.rdf"
    outfile="${DIR}/type.xml"
    rdfformat="RDF/XML"
    /&gt;
 * </pre>
 * Convert to RDF:
 * <pre>
 * &lt;converttypexml
     to="rdf"
     typexml="${DIR}/type.xml"
     outmodulerdf="${DIR}/outmodule.rdf"
     outtyperdf="${DIR}/outtype.rdf"
     rdfformat="RDF/XML-ABBREV"
     /&gt;
 *</pre>
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class ConvertTypeXML extends Task {
    private File typeXml;
    private File outmoduleRdf;
    private File outtypeRdf;
    private File typeRdf;
    private File moduleRdf;
    private File outfile;
    private ConvertTypeXMLTo to;
    private RDFFormat rdfformat;

    private String commandNamespace;
    private String typeNamespace;
    private String moduleNamespace;


    public ConvertTypeXML() {
        super();
        rdfformat = new RDFFormat();
        rdfformat.setValue("N3");
    }

    public void validate() throws BuildException {
        if(null==getTo()) {
            throw new BuildException("to attribute required");
        }
        if("rdf".equals(getTo().getValue())){
            if(null==getTypeXml()) {
                throw new BuildException("typeXml attribute required");
            }
            if(null==getOutmoduleRdf() || null==getOuttypeRdf()) {
                throw new BuildException("outmoduleRdf and outtypeRdf attributes are required");
            }
        }else if("xml".equals(getTo().getValue())){
            if (null == getTypeRdf()) {
                throw new BuildException("typeRdf attribute required");
            }
            if (null == getModuleRdf()) {
                throw new BuildException("moduleRdf attribute required");
            }
            if (null == getOutfile()) {
                throw new BuildException("outfile attribute required");
            }
        }
        if(null!=typeNamespace){
            if(typeNamespace.equals(moduleNamespace)||typeNamespace.equals(commandNamespace)) {
                throw new BuildException("namespaces must be unique");
            }
        }
        if (null != moduleNamespace) {
            if (moduleNamespace.equals(typeNamespace) || moduleNamespace.equals(commandNamespace)) {
                throw new BuildException("namespaces must be unique");
            }
        }
        if (null != commandNamespace) {
            if (commandNamespace.equals(moduleNamespace) || commandNamespace.equals(typeNamespace)) {
                throw new BuildException("namespaces must be unique");
            }
        }
        
    }
    public void execute() throws BuildException {
        validate();
        if("rdf".equals(getTo().getValue())){

            try {
                SAXReader reader = new SAXReader();
                Document doc = reader.read(getTypeXml());
                Model typem = ModelFactory.createDefaultModel();
                Model modm = ModelFactory.createDefaultModel();
                TypeXMLUtility xmlUtility = new TypeXMLUtility(getModuleNamespace(),
                                                               getTypeNamespace(),
                                                               getCommandNamespace());
                xmlUtility.convertDocument(doc, typem, modm);
                typem.write(new FileOutputStream(outtypeRdf), getRdfformat().getValue());
                modm.write(new FileOutputStream(outmoduleRdf), getRdfformat().getValue());
            } catch (DocumentException e) {
                throw new BuildException("Unable to parse xml document: " + e.getMessage(), e);
            } catch (TypeXMLProcessorException e) {
                throw new BuildException("Unable to convert type XML: " + e.getMessage(), e);
            } catch (FileNotFoundException e) {
                throw new BuildException("Unable to write RDF: " + e.getMessage(), e);
            }

        }else{

            try {
                Model types = ModelFactory.createDefaultModel();
                Model modules = ModelFactory.createDefaultModel();
                types.read(new FileInputStream(getTypeRdf()), getRdfformat().getValue());
                modules.read(new FileInputStream(getModuleRdf()), getRdfformat().getValue());
                TypeXMLUtility xmlUtility = new TypeXMLUtility(getModuleNamespace(),
                                                               getTypeNamespace(),
                                                               getCommandNamespace());
                Document doc = xmlUtility.convertTypeModel(types, modules);

                OutputFormat format = OutputFormat.createPrettyPrint();
                XMLWriter writer = new XMLWriter(new FileOutputStream(getOutfile()), format);
                writer.write(doc);
                writer.flush();
            } catch (FileNotFoundException e) {
                throw new BuildException("Unable to write XML: " + e.getMessage(), e);
            } catch (IOException e) {
                throw new BuildException("Unable to write XML: " + e.getMessage(), e);
            } catch (TypeXMLGeneratorException e) {
                throw new BuildException("Error generating XML: " + e.getMessage(), e);
            }
        }
    }

    public File getTypeXml() {
        return typeXml;
    }

    public void setTypeXml(File typeXml) {
        this.typeXml = typeXml;
    }

    public File getOutmoduleRdf() {
        return outmoduleRdf;
    }

    public void setOutmoduleRdf(File outmoduleRdf) {
        this.outmoduleRdf = outmoduleRdf;
    }

    public File getTypeRdf() {
        return typeRdf;
    }

    public void setTypeRdf(File typeRdf) {
        this.typeRdf = typeRdf;
    }

    public File getModuleRdf() {
        return moduleRdf;
    }

    public void setModuleRdf(File moduleRdf) {
        this.moduleRdf = moduleRdf;
    }

    public File getOutfile() {
        return outfile;
    }

    public void setOutfile(File outfile) {
        this.outfile = outfile;
    }

    public String getCommandNamespace() {
        return commandNamespace;
    }

    public void setCommandNamespace(String commandNamespace) {
        this.commandNamespace = commandNamespace;
    }

    public String getTypeNamespace() {
        return typeNamespace;
    }

    public void setTypeNamespace(String typeNamespace) {
        this.typeNamespace = typeNamespace;
    }

    public String getModuleNamespace() {
        return moduleNamespace;
    }

    public void setModuleNamespace(String moduleNamespace) {
        this.moduleNamespace = moduleNamespace;
    }

    public ConvertTypeXMLTo getTo() {
        return to;
    }

    public void setTo(ConvertTypeXMLTo to) {
        this.to = to;
    }

    public File getOuttypeRdf() {
        return outtypeRdf;
    }

    public void setOuttypeRdf(File outtypeRdf) {
        this.outtypeRdf = outtypeRdf;
    }

    public RDFFormat getRdfformat() {
        return rdfformat;
    }

    public void setRdfformat(RDFFormat rdfformat) {
        this.rdfformat = rdfformat;
    }
}
