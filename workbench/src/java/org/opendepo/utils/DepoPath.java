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

package org.opendepo.utils;
import java.util.StringTokenizer;

public class DepoPath {
   static public String getBaseName(String path) {
      String pathFix = fixPath(path);

      String baseName = null;
      int slashId = pathFix.lastIndexOf('/');
      if (slashId == 0) {
         if (pathFix.equals("/")) {
            baseName = "/";
         } else {
            baseName = pathFix.substring(slashId + 1);
         }
      } else {
         baseName = pathFix.substring(slashId + 1);
      }

      return baseName;
   }

   static public String getDirName(String path) {
      String pathFix = fixPath(path);

      String dirName = null;

      int slashId = pathFix.lastIndexOf('/');
      if (slashId == 0) {
         dirName = "/";
      } else {
         dirName = pathFix.substring(0,slashId);
      }

      return dirName;
   }

   static public String fixPath(String path) {

      String pathFix = trimEndSlash(path);
      pathFix = addBeginSlash(pathFix);
   
      return pathFix;
   }
   /**
    * removes trailing slash from string
    */
   static public String trimEndSlash(String path) {
      String pathTrim = path;
      if (pathTrim.endsWith("/")) {
         int trimid = pathTrim.lastIndexOf('/');
         pathTrim = pathTrim.substring(0,trimid);
      }
      return pathTrim;
   }
   static public String addBeginSlash(String path) {
      String pathPre = path;
      if (! pathPre.startsWith("/")) {
         pathPre = "/" + pathPre;
      }
      return pathPre;
   }

   static public String OSPath(String path) {
      return OSPath(path, "/");
   }

   /**
    * A helper method that will enable us to deal with paths for cross platform support.
    * A path with front slash (/) will get converted to the native path for the platform.
    */
   static public String OSPath(String path, String pathSep) {
      String fileSeparator = System.getProperty("file.separator");
      StringTokenizer pathTokenizer = new StringTokenizer(path, pathSep, false);
      StringBuffer pathBuffer = new StringBuffer();

      String pathPre = null;
      String pathPost = null;
      if (path.startsWith(pathSep)) {
         pathPre = pathSep;
      } else {
         pathPre = "";
      }
      if (path.endsWith(pathSep)) {
         pathPost = pathSep;
      } else {
         pathPost = "";
      }

      while (pathTokenizer.hasMoreTokens()) {
         String pathToken = pathTokenizer.nextToken();
         System.out.println("pathToken is " + pathToken);
         if (pathTokenizer.hasMoreTokens()) {
            pathBuffer.append(pathToken + fileSeparator);
         } else {
            pathBuffer.append(pathToken);
         }
      }
      return pathPre + pathBuffer.toString() + pathPost;
   }

}
