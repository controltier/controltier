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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import org.apache.regexp.RE;
import org.apache.regexp.RESyntaxException;
import org.apache.regexp.REProgram;
import org.apache.regexp.RECompiler;

import org.apache.log4j.Logger;

import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;

public class Util {

   static Logger logger = Logger.getLogger(Util.class.getName());

   /**
    * encodes input string by doing the following mapping:
    * { &, <, >, ', "} => { "&amp", "&lt;", "&gt;", "&apos;", "&quot;" }
    */
   static public String xmlEncode(String inString) throws DepoException {

      HashMap map = new HashMap();
      map.put("<", "&lt;");
      map.put(">", "&gt;");
      map.put("'", "&apos;");
      map.put("\"", "&quot;");

      String tmpString = inString;
      RE r = new RE();
      Set keySet = map.keySet();
      Iterator keyIter = keySet.iterator();

      // ensure that the ampersand (&) is processed 1st since if it is not, it will mess up the encoding since
      // the & character is embedded in the encoding itself.
      REProgram rep = Util.compile("&");
      r.setProgram(rep);
      String newString = r.subst(tmpString, "&amp;");
      tmpString = newString;

      while (keyIter.hasNext()) {
         String key = (String)keyIter.next();
         rep = Util.compile(key);
         r.setProgram(rep);
         newString = r.subst(tmpString, (String)map.get(key));
         tmpString = newString;
      }

      return tmpString;
   }

   /**
    * compiles a regular expression and returns a jakarta regexp program object
    */
   static public REProgram compile(String regex) throws DepoException {
      REProgram re = null;
      RECompiler rc = new RECompiler();
      try {
         re = rc.compile(regex);
      } catch (RESyntaxException e) {
         String msg = e.getMessage();
         logger.error("org.opendepo.services.expansion.Util.compile(), caught RESyntaxException, throwing DepoException , error: " + 
                       msg);
         throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0, msg);
      }
      return re;
   }
}
