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

package org.opendepo.services.expansion;
import javax.xml.transform.URIResolver;
import javax.xml.transform.TransformerException;
import javax.xml.transform.stream.StreamSource;

import java.io.IOException;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;

import javax.xml.transform.Source;

import org.apache.log4j.Logger;

/**     
 * WBURIResolver implementation of URIResolver, which
 * maps the ServletContext (DocumentRoot) of the application
 * so stylesheet (xsl) statements that use xsl:import or xsl:include
 * do not have to use full paths.  This allows / = DocumentRoot
 * @author      Chuck Scott
 * @version     %I%, %G%
 * @since       JDK1.4
 */

public class WBURIResolver implements URIResolver {

   static Logger logger = Logger.getLogger(WBURIResolver.class.getName());

   String documentRoot;

   /**
    * initialize the documentRoot
    */
   public WBURIResolver(String documentRoot) {
      logger.debug("WBURIResolver: setting documentRoot to " + documentRoot);
      this.documentRoot = documentRoot;
   }

   
   /**
    * map the href to documentRoot + href
    */
   public Source resolve(String href, String base) throws
      TransformerException {

      logger.debug("WBURIResolver: returning StreamSource for " + 
         this.documentRoot + href);
      return new StreamSource(this.documentRoot + href);
   }


}
