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

package org.opendepo.services.expansion.parser;
 


import java.io.IOException;

import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.services.expansion.ExpansionTokenCollection;
import org.opendepo.services.expansion.ExpansionToken;

import org.apache.log4j.Logger;


/**
  * SimpleTextParser extends TextParser abstract class
  */

public class SimpleTextParser extends TextParser {

   static Logger logger = Logger.getLogger(SimpleTextParser.class.getName());

    /**
     * serialized string containing data associated with the parserURI
     */
   private String parserBuffer = null;
    protected SimpleTextParser(){
    }

   /**
     * constructor takes a URI referencing the data to parse
     */
   public SimpleTextParser(String parserURI) 
      throws DepoException, IOException
   {

      /**
        * convert templateURI to string data. JDK 1.4 understands URI objects < 1.4 does not
        */
      DAVMgr davMgr = DAVFacility.instance();
      logger.debug("getting StoredResource " + parserURI);
      StoredResource dataResource = davMgr.getStoredResource(parserURI,
                                    "TEXT");
      this.parserBuffer = (String)dataResource.getContents();
      logger.debug("expansion.parser.SimpleTextParser.constructor(), parserBuffer is " + parserBuffer);
   }

   /**
     * process input source (parserBuffer)
     */
   public ExpansionTokenCollection parse() 
      throws IOException, DepoException
   {

      /** 
        * create temporary working copy of template buffer
        */
      String tmpParserBuffer = this.parserBuffer;

      /** 
        * get location of the 1st pair of start and end tags
        */
      int start = tmpParserBuffer.indexOf(this.getStartTag());
      int end = tmpParserBuffer.indexOf(this.getEndTag());

      /**
        * Create a collection of ExpansionToken's
        */ 
      ExpansionTokenCollection tokenCollection = new ExpansionTokenCollection();

         /**
           * keep parsing as long as there's a start tag
           */
         while (start != -1) {
            /**
              * Ensure there's a corresponding end tag
              */ 
            if (end == -1) {
		throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR,0,
					"Failed parsing template. No matching end tag");
            }


            /**
              * Shift to end of tag since we found beginning of it
              */
            end = end + this.getEndTag().length();

	    if (end < -1) {
		throw new DepoException(DepoErrorCodes.EXPAND_TOKEN_PARSING_ERROR,0,
					"Failed parsing template. Improper end tag.");
	    }

            /** 
              * Create an ExpansionToken that needs no expansion since this token is just
              * "passthru" data (no identified xml relevent to this application)
              * ExpansionToken constructor param false => not expandable
              */
            ExpansionToken textToken = 
               new ExpansionToken(tmpParserBuffer.substring(0,start), false); 

            /**
              * add passthru token to the collection
              */
            tokenCollection.add(textToken);

            /** 
              * take relevent xml data and create templateToken, then add to 
              * collection (true =>  expandable)
              */
            ExpansionToken xmlTemplateToken = null;
	    try {
               xmlTemplateToken = new ExpansionToken(tmpParserBuffer.substring(start,end), true); 
	    } catch (StringIndexOutOfBoundsException e) {
		throw new DepoException(DepoErrorCodes.EXPAND_TOKEN_PARSING_ERROR,0,
					"Failed parsing template. unexpected end token.");
	    }

            /**
              * add expandable token to the collection
              */
            tokenCollection.add(xmlTemplateToken);

            /** 
              * shift past the already processed data and prepare for next 
              * pair of tags (if any)
              */
            tmpParserBuffer = tmpParserBuffer.substring(end);

            /** 
              * reset start and end for further tags
              */
            start = tmpParserBuffer.indexOf(this.getStartTag());
            end = tmpParserBuffer.indexOf(this.getEndTag());


      }

      /** 
        * save the rest of the unprocessed data up to eof.  
        * This will not be expandable
        */
      ExpansionToken endTextToken = 
         new ExpansionToken(tmpParserBuffer, false);

      /** 
        * add passthru data to the collection
        */
      tokenCollection.add(endTextToken);

      /**
        * return the collection
        */
      return tokenCollection;

   }

    void setParserBuffer(String contents){
        this.parserBuffer = contents;
    }

}
