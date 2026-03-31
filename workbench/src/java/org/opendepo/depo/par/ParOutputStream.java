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

package org.opendepo.depo.par;

import java.util.jar.JarOutputStream;
import java.util.jar.JarEntry;
import java.util.Iterator;

import java.io.OutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;

import org.apache.log4j.*;

import com.hp.hpl.jena.rdf.model.Model;

import org.opendepo.depo.DepoConstants;

//import org.opendepo.depo.storedresource.StoredResourceSet;
import org.opendepo.depo.storedresource.StoredCollection;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.storedresource.StoredResourceIterator;
import org.opendepo.depo.DepoException;


/**
 * subclass of JarOutputStream
 * extra functionality to place contents of a StoredResourceSet into outputStream
 */
public class ParOutputStream extends JarOutputStream {

   static Logger logger = Logger.getLogger(ParOutputStream.class.getName());
   OutputStream rawOutputStream = null;


   public ParOutputStream(OutputStream out) throws IOException {
      super(out);
      this.rawOutputStream = out;
   }
   
   public ParOutputStream(OutputStream out, java.util.jar.Manifest manifest) throws IOException{
        super(out,manifest);
        this.rawOutputStream=out;
   }
   public void putNextEntry(ParEntry pe) throws IOException {
      super.putNextEntry((JarEntry)pe);
   }
   
   //public void putNextEntry(String parRoot, StoredResourceSet srs) 
   public void putNextEntry(String name, Model jenaModel, String uriBase, String language) throws IOException {
	  // create a parEntry and place the name and then its raw data onto stream
	   ParEntry parEntry = new ParEntry(name);
	   this.putNextEntry(parEntry);
	   jenaModel.write(this, language, uriBase);
	}
   

   public OutputStream getRawOutputStream() {
      return this.rawOutputStream;
   }

}
