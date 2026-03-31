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
 * CastorMarshaller.java
 *
 * Created on December 18, 2003, 10:57 AM
 * $Id: CastorMarshaller.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.strategy;

import com.networkgps.itnav.colony.wrap.*;

import java.io.StringWriter;
import java.io.StringReader;
import java.io.IOException;
import java.io.Reader;

import org.exolab.castor.xml.Marshaller;
import org.exolab.castor.xml.Unmarshaller;
import org.exolab.castor.xml.MarshalException;
import org.exolab.castor.xml.ValidationException;
import org.exolab.castor.mapping.Mapping;
import org.exolab.castor.mapping.MappingException;
import org.apache.log4j.Logger;

import com.networkgps.itnav.colony.*;

import java.net.URL;


/**
 * MarshallerStrategy implementation using <a href="http://www.castor.org/">Castor</a>.
 * <BR>
 * IMPLEMENTATION NOTE:<br>
 * The castor configuration file is called "castor.xml" and must be included
 * with the compiled class file for this class in the same directory location.
 *
 * @author greg
 */
public class CastorMarshaller implements MarshallerStrategy{
    static Logger logger = Logger.getLogger(CastorMarshaller.class);
    
    private static final String mappingFileResourcePath=
        CastorMarshaller.class.getName()
        .replace('.','/')
        .substring(
            0,
            CastorMarshaller.class.getName().lastIndexOf('.')
        )
        +"/castor.xml";
    
    
    private Mapping xmlMapping;
    
    /** Creates a new instance of CastorMarshaller 
     * @throws RuntimeException if the "castor.xml" mapping file cannot be loaded
     */
    public CastorMarshaller() {
        logger.debug("loading mapping file: "+mappingFileResourcePath);
        xmlMapping = new Mapping();
        URL l = getClass().getClassLoader().getResource(mappingFileResourcePath);
        try{
            if(l!=null)
                xmlMapping.loadMapping(l);
            else{
                throw new RuntimeException("Castor mapping file not found: "+mappingFileResourcePath);
            }
        }catch (Exception exc){
            throw new RuntimeException("Unable to load castor mapping file: "+mappingFileResourcePath+": "+exc);
        }
    }
    
    private static String package2Path(String classname){
        String t = classname.replace('.','/');
        return t.substring(0,t.lastIndexOf('/'));
    }
    
    
    /**
     * Marshall a bean.
     * @param bean the Marshallable object
     * @return XML String
     * @throws MarshallException if the input is null,
     * if there was a Castor Exception, or if there was a problem using
     * the mapping file for Castor
     */
    public  String marshall(Marshallable bean) throws MarshallException{
        if(bean==null)
            throw new NullPointerException("Marshall argument cannot be null");
        StringWriter stw = new StringWriter();
        Marshaller marshaller=null;
        try{
            marshaller= new Marshaller(stw);
            if(marshaller==null)
                throw new MarshallException("Error creating Marshaller: null");
            marshaller.setMapping(xmlMapping);
            marshaller.marshal(bean);
        }catch (java.io.IOException exc){
            throw new MarshallException("IO Error creating Marshaller: " + exc, exc);
        }catch (MappingException exc){
            throw new MarshallException("Unable to use castor mapping file: "+exc,exc);
        }catch (Exception exc){
            throw new MarshallException("Unable to marshal bean: "+exc,exc);
        }
       
        return stw.getBuffer().toString();
    }

    /**
     * Unmarshall XML into a bean from a reader source.
     *
     * @throws MarshallException if input is null, if there was a Castor exception, or if the unmarshalled object was
     *                           null or not a Marshallable instance.
     */
    public Marshallable unmarshall(Reader reader) throws MarshallException {
        if (reader == null) {
            throw new NullPointerException("Unmarshall argument cannot be null");
        }
        try {
            Unmarshaller unmarshaller = new Unmarshaller(xmlMapping);
            Object o = unmarshaller.unmarshal(reader);
            if (o == null) {
                throw new MarshallException("Unmarshalled object was null");
            } else if (o instanceof Marshallable) {
                return (Marshallable) o;
            } else {
                throw new MarshallException("Unmarshalled object not of expected type: " + o.getClass());
            }
        } catch (MappingException exc) {
            throw new MarshallException("Unable to use castor mapping file: " + exc, exc);
        } catch (Exception exc) {
            throw new MarshallException("Unable to unmarshal serialized bean: " + exc, exc);
        }
    }
    /**
     * Unmarshall a XML String into a bean.
     * @throws MarshallException if input is null, if there was a Castor exception,
     * or if the unmarshalled object was null or not a Marshallable instance. 
     */
    public Marshallable unmarshall(String serialized) throws MarshallException{
        if(serialized==null)
            throw new NullPointerException("Unmarshall argument cannot be null");
        StringReader str = new StringReader(serialized);
        try{
            Unmarshaller unmarshaller = new Unmarshaller(xmlMapping);
            Object o = unmarshaller.unmarshal(str);
            if(o == null)
                throw new MarshallException("Unmarshalled object was null");
            else if(o instanceof Marshallable)
                return (Marshallable)o;
            else
                throw new MarshallException("Unmarshalled object not of expected type: "+o.getClass());
        }catch (MappingException exc){
            throw new MarshallException("Unable to use castor mapping file: "+exc, exc);
        }catch (Exception exc){
            throw new MarshallException("Unable to unmarshal serialized bean: "+exc, exc);
        }
    }
}
