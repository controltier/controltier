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

import java.io.ByteArrayInputStream;


         
/**
 * MsgRecv colony task to receive an xml message sent by a MsgSend object
 * @ant.task name="msg-recv"
 * @version $Revision: 5690 $
 */
public class MsgRecv extends CommanderTaskBase {

   static Category logger = Category.getInstance(MsgRecv.class.getName());

   private String inputValue;
   public void setInputValue(String inputValue) { this.inputValue = inputValue; }
   public String getInputValue() { return this.inputValue; }

   private String typeProperty;
   public void setTypeProperty(String typeProperty) { this.typeProperty = typeProperty; }
   public String getTypeProperty() { return this.typeProperty; }

   private String dataProperty;
   public void setDataProperty(String dataProperty) { this.dataProperty = dataProperty; }
   public String getDataProperty() { return this.dataProperty; }

   private String nonMsgDataProperty;
   public void setNonMsgDataProperty(String nonMsgDataProperty) { 
      this.nonMsgDataProperty = nonMsgDataProperty; 
   }
   public String getNonMsgDataProperty() { return this.nonMsgDataProperty; }

    /**
     * let Ant process this task
     */
    public void executeTask() throws BuildException {

       logger.debug("Entering");

       Msg msg = null;

       // deserialize data from the inputValue or stdin if not provided and
       // create a Msg object
       if (null == inputValue) {
          logger.debug("inputValue null, using stdin");
          msg = Msg.deserializeInputStream(System.in, true);
       } else {
          if ("".equals(inputValue))
             throw new BuildException("inputValue contains no data");
          ByteArrayInputStream bais = new ByteArrayInputStream(inputValue.getBytes());
          logger.debug("deserializing input from inputValue");
          msg = Msg.deserializeInputStream(bais, true);
       }

       // check for dataProperty and typeProperty attributes
       if (null == this.dataProperty || "".equals(this.dataProperty)) {
          throw new BuildException("dataProperty not set");
       }
       if (null == this.typeProperty || "".equals(this.typeProperty)) {
          throw new BuildException("typeProperty not set");
       }
       boolean nonMsgDataSet = true;
       if (null == this.nonMsgDataProperty || "".equals(this.nonMsgDataProperty)) {
          logger.debug("nonMsgDataProperty not set");
          nonMsgDataSet = false;
       } else {
          logger.debug("nonMsgDataProperty set to: " + this.nonMsgDataProperty);
       }

       // set property typeProperty to msg.getType()
       // set property dataProperty to msg.getData()
       String type = msg.getType();
       String data = msg.getData();

       getProject().setProperty(this.typeProperty, type);
       getProject().setProperty(this.dataProperty, data);
       String nonMsgData = null;
       if (nonMsgDataSet) {
          nonMsgData = msg.getNonMsgData();
          getProject().setProperty(this.nonMsgDataProperty, nonMsgData);
       }

    }

}
