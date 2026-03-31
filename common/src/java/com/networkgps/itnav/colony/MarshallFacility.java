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
 * MarshallFacility.java
 *
 * Created on December 16, 2003, 2:44 PM
 * $Id: MarshallFacility.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony;

import com.networkgps.itnav.colony.wrap.*;
import com.networkgps.itnav.colony.strategy.*;

import java.io.StringWriter;
import java.io.StringReader;
import java.io.IOException;
import java.io.Reader;

import java.lang.reflect.*;

import org.apache.log4j.Logger;


/**
 * Facility for obtaining a {@link com.networkgps.itnav.colony.strategy.MarshallerStrategy} instance,
 * or for using the default instance for performing marshalling.
 * @author greg
 */
public class MarshallFacility {
    static Logger logger = Logger.getLogger(MarshallFacility.class);
    public static final String defaultMarshallerClassProperty="com.networkgps.itnav.anttask.MarshallFacility.defaultMarshallerClass";
    private static MarshallerStrategy marshaller;
    private static Class defaultMarshallerClass=CastorMarshaller.class;
    static{
        //TODO: use DepoConstants not system properties
        if(System.getProperty(defaultMarshallerClassProperty)!=null){
            try{
                defaultMarshallerClass = Class.forName(System.getProperty(defaultMarshallerClassProperty));
            }catch (ClassNotFoundException exc){
                logger.warn("default Marshaller class property invalid: "+System.getProperty(defaultMarshallerClassProperty),
                    exc);
            }
        }
    }
    /**
     * Marshall a bean using the default MarshallerStrategy
     */
    public static String marshall(Marshallable bean) throws MarshallException{
        return getMarshaller().marshall(bean);
    }
    
    /**
     * Unmarshall into a bean  using the default MarshallerStrategy
     */
    public static Marshallable unmarshall(String serialized) throws MarshallException{
        return getMarshaller().unmarshall(serialized);
    }

    /**
     * Unmarshall into a bean  using the default MarshallerStrategy
     */
    public static Marshallable unmarshall(Reader reader) throws MarshallException {
        return getMarshaller().unmarshall(reader);
    }
    
    /**
     * return an instance of the default MarshallerStrategy
     */
    public static MarshallerStrategy getMarshaller() throws MarshallException{
        if(marshaller!=null)
            return marshaller;
        try{
            Constructor c = defaultMarshallerClass.getConstructor(new Class[]{});
            if(c!=null){
                Object o = c.newInstance(new Object[]{});
                if(MarshallerStrategy.class.isInstance(o)){
                    marshaller= (MarshallerStrategy)o;
                    return marshaller;
                }else{
                    throw new MarshallException("MarshallerStrategy class parameter is not a MarshallerStrategy implementation.");
                }
            }else{
               throw new MarshallException("MarshallerStrategy class parameter does not have a no-argument constructor.");
            }
        }catch (java.lang.reflect.InvocationTargetException exc){
            logger.debug(exc);
            exc.printStackTrace();
            if(exc.getCause()!=null)
                exc.getCause().printStackTrace();
            throw new MarshallException("Could not get Marshaller instance of class "+defaultMarshallerClass.getName()+": "+exc);
            
        }catch (Exception exc){
            logger.debug(exc);
            exc.printStackTrace();
            throw new MarshallException("Could not get Marshaller instance of class "+defaultMarshallerClass.getName()+": "+exc);
        }
    }
}
