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

import java.util.jar.JarInputStream;
import java.util.jar.JarEntry;
import java.io.InputStream;
import java.io.IOException;

/**
 * subClass of JarInputStream
 * Takes additional method getNextParEntry() which wraps getNextJarEntry()
 */
public class ParInputStream extends JarInputStream {


   public ParInputStream(InputStream in) throws IOException {
      super(in);
   }

   public Manifest getParManifest() {
      if(getManifest()!=null)
          return new Manifest(getManifest());
      else{
          org.apache.log4j.Logger.getLogger(ParInputStream.class)
            .debug("Manifest from underlying JarInputStream is null, returning empty PAR Manifest");
          return new Manifest();
      }
   }

   public ParEntry getNextParEntry() throws IOException {
      JarEntry je = this.getNextJarEntry();
      if (null == je) return null;
      return new ParEntry(je);
   }
}
