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

package com.controltier.commander.tasks.msg;

import org.apache.tools.ant.BuildException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.CharArrayWriter;
import java.io.IOException;

import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.DocumentException;

import org.apache.tools.ant.util.StringUtils;

import org.apache.log4j.Category;


/**
 * intermediary msg class between MsgSend and MsgRecv
 */
public class Msg {

   static Category logger = Category.getInstance(MsgRecv.class.getName());

   public static final String XML_HEADER =  "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
   public static final String ROOT_ELEMENT_NAME =  "admsg";

   public static final String NEWLINE = System.getProperty("line.separator");


   private String type;
   private String data;
   private String nonMsgData;

   public Msg(String data, String type) {
      this.setData(data);
      this.setType(type);
   }

   public Msg(String data, String nonMsgData, String type) {
      this.setData(data);
      this.setNonMsgData(nonMsgData);
      this.setType(type);
   }

   public String getData() { return this.data; }
   public String getType() { return this.type; }
   public String getNonMsgData() { return this.nonMsgData; }
   public void setData(String data) { this.data = data; }
   public void setNonMsgData(String nonMsgData) { 
      this.nonMsgData = nonMsgData; 
   }
   public void setType(String type) { this.type = type; }

   /** 
    * serialize the message to xml 
    */
   public String toXml() {

       StringBuffer sb = new StringBuffer();

       //sb.append(XML_HEADER);
       sb.append(StringUtils.LINE_SEP);
       sb.append("<"+ROOT_ELEMENT_NAME+">");
          sb.append(StringUtils.LINE_SEP);
          sb.append("<type>");
             sb.append(StringUtils.LINE_SEP);
             sb.append(this.getType());
             sb.append(StringUtils.LINE_SEP);
          sb.append("</type>");
          sb.append(StringUtils.LINE_SEP);
          sb.append("<data>");
             sb.append(StringUtils.LINE_SEP);
             sb.append(this.getData());
             sb.append(StringUtils.LINE_SEP);
          sb.append("</data>");
          sb.append(StringUtils.LINE_SEP);
       sb.append("</"+ROOT_ELEMENT_NAME+">");

       return sb.toString();
   }

   public static Msg deserializeInputStream(InputStream in) throws BuildException {
      return Msg.deserializeInputStream(in, false);
   }

   /**
    * additional squelch parameter which allows input stream to be "squelched"
    * for recognized xml <ROOT_ELEMENT_NAME>...</ROOT_ELEMENT_NAME>
    */
   public static Msg deserializeInputStream(InputStream in, boolean squelchInput) throws BuildException {
      logger.debug("deserializeInputStream(), Entering");

      InputStreamReader isr = new InputStreamReader(in);

      StringBuffer sb = null;
      logger.debug("deserializeInputStream(), reading");
      try {
         CharArrayWriter caw = new CharArrayWriter();

         int bytesRead = 0;
         while (isr.ready()) {
            char[] dataIn = new char[1024];
            bytesRead = isr.read(dataIn, 0, 1024);
            if (bytesRead != 0) {
               if (bytesRead == -1) {
                  isr.close();
                  break;
               }
               caw.write(dataIn, 0, bytesRead);
            }
         }
         sb = new StringBuffer(
            new String(caw.toCharArray()) 
         );
         caw.close();
      } catch (IOException e) {
         throw new BuildException("IOError received: " + e.getMessage());
      }


      logger.debug("deserializeInputStream(), done reading");

      if (sb.length() == 0) {
         throw new BuildException("no standard input, bailing");
      }

      logger.debug("deserializeInputStream(), decoding data: " + "\""+sb.toString()+"\"");

      // convert input to only contain the recognized xml portion of it
      String xmlString = null;
      String nonMsgData = null;
      if (squelchInput) {
         xmlString = squelchForMsgData(sb.toString());
         nonMsgData = squelchForNonMsgData(sb.toString());
      } else {
         xmlString = sb.toString();
      }


      Document document = null;
      try {
         logger.debug("deserializeInputStream(), parsing data");
         document = DocumentHelper.parseText(xmlString);
         logger.debug("deserializeInputStream(), parsing data DONE");
      } catch (DocumentException e) {
         logger.debug("DocumentException received: " + e.getMessage());
         throw new BuildException("Cannot parse the following input: \n"+sb.toString());         
   
      }

      String typeNL = document.valueOf("/"+ROOT_ELEMENT_NAME+"/type");
      String typeSP = typeNL.replaceAll(NEWLINE, " ");
      String type = typeSP.trim();
      String data = document.valueOf("/"+ROOT_ELEMENT_NAME+"/data");

      if (null == type || "".equals(type)) {
         throw new BuildException("Invalid input, type not set");
      }

      if (null == data || "".equals(data)) {
         throw new BuildException("Invalid input, data not set");
      }

      logger.debug("deserializeInputStream(), returning msg");
      if (null == nonMsgData) {
         return new Msg(data, type);
      }
      return new Msg(data, nonMsgData, type);

   }

   // return only the <ROOT_ELEMENT_NAME>...</ROOT_ELEMENT_NAME> only
   private static String squelchForMsgData(String inputString) {
      int beginLoc = inputString.indexOf("<"+ROOT_ELEMENT_NAME+">");
      int endLoc = inputString.indexOf("</"+ROOT_ELEMENT_NAME+">");

      return inputString.substring(beginLoc, endLoc + 
                            ROOT_ELEMENT_NAME.length() + 3);
      
   }
   private static String squelchForNonMsgData(String inputString) {
      int beginLoc = inputString.indexOf("<"+ROOT_ELEMENT_NAME+">");
      int endLoc = inputString.indexOf("</"+ROOT_ELEMENT_NAME+">");
      return inputString.substring(0, beginLoc) + "\n" + 
             inputString.substring(endLoc + ROOT_ELEMENT_NAME.length() + 3);

   }

}
