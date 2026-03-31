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

import com.controltier.commander.tasks.CommanderTaskBase;


import org.apache.log4j.Category;

         
/**
 * MsgSend colony task 
 * @ant.task name="msg-send"
 * @version $Revision: 5690 $
 */
public class MsgSend extends CommanderTaskBase {

   static Category logger = Category.getInstance(MsgSend.class.getName());

   public static final String XML_HEADER =  "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";

   private String type;
   public void setType(String type) { this.type = type; }
   public String getType() { return this.type; } 

   private String data;
   public void setData(String data) { this.data = data; }
   public String getData() { return this.data; } 

   private String nonMsgData;
   public void setNonMsgData(String nonMsgData) { 
      this.nonMsgData = nonMsgData; 
   }
   public String getNonMsgData() { return this.nonMsgData; } 

    /**
     * let Ant process this task
     */
    public void executeTask() throws BuildException {

       // throw BuildException if missing attr
       this.validateAttributes();

       String type = this.getType();
       String data = this.getData();

       // contruct a Msg object and serialize it
       Msg msg = new Msg(data, type);
       log(msg.toXml());

    }

   protected void validateAttributes() throws BuildException {
      if (null == this.data) throw new BuildException("data attribtute not specified");
      if (null == this.type) throw new BuildException("type attribute not specified");
   }

}
