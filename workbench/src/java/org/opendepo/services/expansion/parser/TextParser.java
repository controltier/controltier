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

import org.opendepo.services.expansion.ExpansionTokenCollection;
import org.opendepo.depo.DepoException;

import java.io.IOException;


/**
  * Interface to various text parsers.  SimpleTextParser is the typical
  */
public abstract class TextParser {

   /**
     * set/get start and end tags regexp's to look for
     */
   private String startTag = null;
   private String endTag = null;
   public String getStartTag() {
      return this.startTag;
   }
   public String getEndTag() {
      return this.endTag;
   }
   public void setStartTag(String tagExp) {
      this.startTag = "<" + tagExp + " ";
   }
   public void setEndTag(String tagExp) {
      this.endTag = "</" + tagExp + ">";
   }

   /**
     * parse the data which is implemented in a subclass of this class
     */
   public abstract ExpansionTokenCollection parse() throws IOException, DepoException;

   /**
     * get the desired expanded data as a String to be implemented in subclass of this class
   public abstract String getExpandedString();
     */

   /**
     * factory method to return correct text parser
     */
   public static TextParser instance(String URI, String parserType) 
      throws DepoException, IOException
   {
      if (parserType.equals("simple")) {
         return (org.opendepo.services.expansion.parser.TextParser) new SimpleTextParser(URI);
      }
      return null;
   }

    /**
     * factory method to return correct text parser
     */
    public static TextParser stringParserInstance(String contents, String parserType)
            throws DepoException, IOException {
        if (parserType.equals("simple")) {
            return (org.opendepo.services.expansion.parser.TextParser) new SimpleStringTextParser(contents);
        }
        return null;
    }
}
