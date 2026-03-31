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
 * $Id: ObjectGetAllowedTypes.java 9657 2010-01-09 23:08:48Z ahonor $
 *
 */
package com.controltier.commander.types;

import com.controltier.commander.ExtensionLookup;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.EntityResultSet;
import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.types.BaseFunctionMapperInput;
import com.controltier.ctl.types.FunctionMapperInput;
import com.controltier.ctl.types.FunctionMapperInputGenerator;
import com.controltier.ctl.types.ResultBinding;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Category;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.ProjectComponent;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Queries the map and lists the allowed types for the given property.  Optionally, types can be
 * exclude if no instances of them exist (the checkObjects attribute).
 *
 * @ant.type name="objectgetallowedtypes"
 */
public class ObjectGetAllowedTypes extends ProjectComponent implements FunctionMapperInputGenerator, CanValidate {

    static Category logger = Category.getInstance(ObjectGetAllowedTypes.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/cmdr/GetAllowedTypes";

    private String maprefuri=null;
    private String project=null;
    private String serverUrl=null;
    private String select=null;
    private String property=null;
    private boolean checkObjects=false;
    private String subclassOf=null;

    public ObjectGetAllowedTypes() {

    }


    /**
     * validate the attributes of this task
     */
    public void validate() throws CtlException {
        if (null == this.maprefuri || "".equals(this.maprefuri.trim())) {
            throw new CtlException("No maprefuri supplied.");
        }
        if (null == getServerUrl()) {
            setServerUrl(ExtensionLookup.lookupServerUrl(Framework.getInstanceOrCreate(getProject())));
            getProject().log("configured serverurl from extension lookup: " + serverUrl, Project.MSG_DEBUG);
        }
        if (null == this.serverUrl || "".equals(this.serverUrl.trim())) {
            throw new CtlException("No serverUrl supplied.");
        }
        if (null == this.project || "".equals(this.project.trim())) {
            throw new CtlException("No project supplied.");
        }
        if (null == this.select || "".equals(this.select.trim())) {
            throw new CtlException("No select supplied.");
        }

        if(!"resources".equals(this.property) && !"referrers".equals(this.property)){
            throw new CtlException("'property' attribute must equal 'resources' or 'referrers'.");
        }
    }


    public FunctionMapperInput exec() {


        ResourceEntImpl rei = new ResourceEntImpl();
        rei.setFrameworkProject(getFrameworkProject());
        rei.setMaprefUri(getMaprefuri());

        HashMap params = new HashMap();
        params.put("resources", Boolean.toString("resources".equals(this.property)));
        params.put("checkObjects", Boolean.toString(isCheckObjects()));
        if(null!=subclassOf){
            params.put("restrictToSubclass", getSubclassOf());
        }
        Marshallable mm = CommanderTaskBase.makeCommanderRequest(getServerUrl(),ITNAV_ACTION_PATH, params, rei,getProject());
        if (mm instanceof EntityResultSet) {
            EntityResultSet w = (EntityResultSet) mm;
            Map m = w.getResultSet();
            String[] selectTokens = getSelect().split(",");
            BaseFunctionMapperInput qm = new BaseFunctionMapperInput();

            //convert result map into set of rows.
            ArrayList l = new ArrayList();
            Pattern regex = Pattern.compile("^result\\.(\\d+)\\.(.*)$");
            for (Iterator i = m.keySet().iterator(); i.hasNext();) {
                String key = (String) i.next();
                Matcher match = regex.matcher(key);
                if (match.matches()) {
                    int resultNum = Integer.parseInt(match.group(1));
                    String subkey = match.group(2);
                    while (l.size() < (resultNum + 1)) {
                        l.add(new HashMap());
                    }
                    HashMap resmap = (HashMap) l.get(resultNum);
                    resmap.put(subkey, m.get(key));
                } else {
                    logger.warn("Didn't match result key: " + key);
                }
            }

            int rescount = 0;
            Pattern regex2 = Pattern.compile("^(.*?)\\.(.*?)$");

            for (Iterator i = l.iterator(); i.hasNext(); rescount++) {
                Object o = i.next();
                Map map = (Map) o;

                ResultBinding bind = ResultBinding.create("result" + rescount);
                for (Iterator p = map.keySet().iterator(); p.hasNext();) {
                    String matchkey = (String) p.next();
                    IResourceEnt ire = (IResourceEnt) map.get(matchkey);
                    String maprefUri = ire.getMaprefUri();
                    for (int j = 0; j < selectTokens.length; j++) {
                        String token = selectTokens[j];
                        Matcher match = regex2.matcher(token);
                        if (match.matches()) {
                            String akey = match.group(1);
                            String propkey = match.group(2);
                            if (akey.equals(matchkey)) {
                                try {
                                    String value = BeanUtils.getSimpleProperty(ire, propkey);
                                    bind.add(matchkey + "." + propkey, value);
                                } catch (IllegalAccessException e) {
                                    e.printStackTrace();
                                } catch (InvocationTargetException e) {
                                    e.printStackTrace();
                                } catch (NoSuchMethodException e) {
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            try {
                                String value = BeanUtils.getSimpleProperty(ire, token);
                                if (map.keySet().size() == 1 && map.containsKey("default")) {
                                    bind.add(token, value);
                                } else {
                                    bind.add(matchkey + "." + token, value);
                                }
                            } catch (IllegalAccessException e) {
                                e.printStackTrace();
                            } catch (InvocationTargetException e) {
                                e.printStackTrace();
                            } catch (NoSuchMethodException e) {
                                e.printStackTrace();
                            }
                        }

                    }
                }
                qm.add("result" + rescount, bind);
            }

//            return null == sortBy ? qm : qm.sort(sortBy);
            return qm;
        } else {


            throw new CtlException("Query result was unexpected format: " + mm.getClass().getName());
        }
    }

    public String getMaprefuri() {
        return maprefuri;
    }

    public void setMaprefuri(String maprefuri) {
        this.maprefuri = maprefuri;
    }

    public String getFrameworkProject() {
        return project;
    }

    public void setFrameworkProject(String project) {
        this.project = project;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getSelect() {
        return select;
    }

    public void setSelect(String select) {
        this.select = select;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public boolean isCheckObjects() {
        return checkObjects;
    }

    public void setCheckObjects(boolean checkObjects) {
        this.checkObjects = checkObjects;
    }

    public String getSubclassOf() {
        return subclassOf;
    }

    public void setSubclassOf(String subclassOf) {
        this.subclassOf = subclassOf;
    }
}
