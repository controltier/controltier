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

/*
 * TaskInfo.java
 * 
 * User: greg
 * Created: Sep 17, 2004 1:59:17 PM
 * $Id: SettingInfo.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.tasks.task.TaskInfo;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.ITaskEnt;
import com.networkgps.itnav.colony.wrap.ISettingEnt;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.networkgps.itnav.colony.Marshallable;
import org.apache.log4j.Category;
import org.apache.tools.ant.types.Reference;
import com.controltier.ctl.CtlException;


/**
 * SettingInfo retrieves the value of a specific property of a setting entity previously retrieved with the SettingGet task.
 *   The
 * value of the field requested is placed into resultproperty.  The field requested is named by the "field" attribute.
 * <br> Possible Field requests: <ul> <li>maprefuri <li>name
 * <li>description <li>type <li>encrypted <li>value </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="setting-info"
 */
public class SettingInfo extends CommanderTaskBase {
    public static Category logger = Category.getInstance(SettingInfo.class);

    public static final String ITNAV_ACTION_PATH = "/instances/setting/DecryptValue.do";
    private Reference refid;
    private String field;
    private boolean decrypt;

    protected void validateAttributes() throws CtlException {
        if (null == getRefid() || null == getRefid().getReferencedObject(getProject())) {
            throw new CtlException("refid not specified");
        }else if(getRefid().getReferencedObject(getProject()) instanceof ISettingEnt ){
            ISettingEnt setting = (ISettingEnt) getRefid().getReferencedObject(getProject());
            setFrameworkProject(setting.getFrameworkProject());
        }

        if (null == getField()) {
            throw new CtlException("field not specified");
        }
        if (null == getResultproperty()) {
            throw new CtlException("resultproperty not specified");
        }
        super.validateAttributes();
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        Object o = getRefid().getReferencedObject(getProject());
        if (null == o) {
            throw new CtlException("refid doesn't point to an object");
        }
        if (o instanceof ISettingEnt) {
            ISettingEnt task = (ISettingEnt) o;
            if ("name".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getName());
            } else if ("maprefuri".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getMaprefUri());
            } else if ("description".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getDescription());
            } else if ("type".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getSettingType());
            } else if ("encrypted".equalsIgnoreCase(getField())) {
                setResultNotNull(Boolean.toString(task.isSettingValueEncrypted()));
            } else if ("value".equalsIgnoreCase(getField())) {
                if(task.isSettingValueEncrypted() && isDecrypt()){
                    ResourceEntImpl resent = new ResourceEntImpl();
                    resent.setFrameworkProject(task.getFrameworkProject());
                    resent.setMaprefUri(task.getMaprefUri());

                    Marshallable bean = this.makeCommanderRequest(ITNAV_ACTION_PATH, null, resent);
                    if (null != bean && bean instanceof Wrapper) {
                        Wrapper entity = (Wrapper) bean;
                        if(entity.stringType()){
                        setResultNotNull(entity.stringValue());
                        }else{
                            logger.warn("Response contained unexpected value: " + getResponseMessage() + ": "+entity.getValue());
                        }
                    } else {
                        logger.warn("Request failed or response was invalid: " + getResponseMessage());
                    }
                }else if(task.isSettingValueEncrypted() && !isDecrypt()){
                    logger.warn("Setting value is encrypted, not decrypting.");
                }else{
                    setResultNotNull(task.getSettingValue());
                }

            } else {
                logger.warn("unknown task field requested: " + getField());
            }

        } else {
            throw new CtlException("referenced object is wrong class: " + o);

        }
    }

    public void setResultNotNull(final String value) {
        if (null == value) {
        } else {
            setResult(value);
        }
    }

    public void setResult(String value) {
        getProject().setProperty(getResultproperty(), value);
    }

    public Reference getRefid() {
        return refid;
    }

    public void setRefid(Reference refid) {
        this.refid = refid;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public boolean isDecrypt() {
        return decrypt;
    }

    public void setDecrypt(boolean decrypt) {
        this.decrypt = decrypt;
    }
}
