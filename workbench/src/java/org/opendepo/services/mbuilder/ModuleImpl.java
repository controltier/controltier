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
 * ModuleImpl.java
 * 
 * User: greg
 * Created: Jun 28, 2004 12:17:53 PM
 * $Id: ModuleImpl.java 8790 2008-10-23 20:38:14Z gschueler $
 */
package org.opendepo.services.mbuilder;


import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.DepoException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import com.controltier.shared.core.ICommandCore;


/**
 * ModuleImpl is a basic implementation of Module.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8790 $
 */
public class ModuleImpl implements Module {
    private String name;
    private String description;
    private String xformsDir;
    private boolean notifyOnFailure;
    private String notifyEmail;
    private Collection commands = new ArrayList();
    private String maprefUri;
    private ModuleMapStrategy map;
    private Collection superModules;
    private Collection subModules;
    private Revis headRevision;
    private String directionConstraint;
    private int proximityConstraint;
    private String loggerName;
    private HashMap cmdUriMap;
    private HashMap cmdNameMap;
    private boolean stagingDirty;
    private String orderName;

    public ModuleImpl(ModuleDesc desc,
                      String URI,
                      ModuleMapStrategy map,
                      Collection superModules,
                      Collection subModules,
                      Collection commands) {
        this(desc.getName(), desc.getDescription(), desc.getXformsDir(), desc.isNotifyOnFailure(), desc.getNotifyEmail(),
             URI, map, superModules, subModules, commands);

    }

    public ModuleImpl(ModuleDesc desc,
                      String URI,
                      ModuleMapStrategy map,
                      Collection superModules,
                      Collection subModules) {
        this(desc, URI, map, superModules, subModules, new ArrayList());
    }

    public ModuleImpl(String name,
                      String desc,
                      String dir,
                      boolean isNotify,
                      String notifyEmail,
                      String URI,
                      ModuleMapStrategy map,
                      Collection superModules,
                      Collection subModules) {
        this(name, desc, dir, isNotify, notifyEmail, URI, map, superModules, subModules, new ArrayList());
    }

    public ModuleImpl(String name,
                      String desc,
                      String dir,
                      boolean isNotify,
                      String notifyEmail,
                      String URI,
                      ModuleMapStrategy map,
                      Collection superModules,
                      Collection subModules,
                      Collection commands) {
        setName(name);
        setDescription(desc);
        setXformsDir(dir);
        setNotifyOnFailure(isNotify);
        setNotifyEmail(notifyEmail);
        setCommands(commands);
        setMaprefUri(URI);
        setMap(map);
        setSuperModules(superModules);
        setSubModules(subModules);
        buildMaps();
    }

    private void buildMaps() {
        cmdUriMap = new HashMap();
        cmdNameMap = new HashMap();
        for (Iterator i = commands.iterator(); i.hasNext();) {
            Command command = (Command) i.next();
            cmdUriMap.put(command.getMaprefUri(), command);
            cmdNameMap.put(command.getName(), command);
        }
    }

    public Command getCommand(String name) {
        if (!cmdNameMap.containsKey(name)) {
            return null;
        }
        return (Command) cmdNameMap.get(name);
    }

    public Command getCommandByURI(String commandUri) {
        if (!cmdUriMap.containsKey(commandUri)) {
            return null;
        }
        return (Command) cmdUriMap.get(commandUri);
    }

    public void addCommand(CommandMapRef cmd) {
        if (commands == null) {
            commands = new ArrayList();
        }
        CommandImpl nCmd = new CommandImpl(cmd, this);
        commands.add(nCmd);
        cmdNameMap.put(cmd.getName(), nCmd);
        cmdUriMap.put(cmd.getMaprefUri(), nCmd);
    }

    public String getName() {
        return name;
    }

    public String getOrderName() throws DepoException {
        return getMap().getKnowledgeMap().getOrder(Utility.clsRef(getName())).getName();
    }

    public String getXformsDir() {
        return xformsDir;
    }

    public boolean isNotifyOnFailure() {
        return notifyOnFailure;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setXformsDir(String xformsDir) {
        this.xformsDir = xformsDir;
    }

    public void setNotifyOnFailure(boolean notifyOnFailure) {
        this.notifyOnFailure = notifyOnFailure;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Collection getCommands() {
        return commands;
    }

    public void setCommands(Collection commands) {
        this.commands = commands;
    }

    public ModuleMapStrategy getMap() {
        return map;
    }

    public void setMap(ModuleMapStrategy map) {
        this.map = map;
    }

    public Collection getSuperModules() {
        return superModules;
    }

    public ModuleMapStrategy getModuleMap() {
        return getMap();
    }


    public void setSuperModules(Collection superModules) {
        this.superModules = superModules;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public Collection getSubModules() {
        return subModules;
    }

    public Revis getHeadRevision() {
        return headRevision;
    }

    public void setSubModules(Collection subModules) {
        this.subModules = subModules;
    }

    public void setHeadRevision(Revis headRevision) {
        this.headRevision = headRevision;
    }

    public String getDirectionConstraint() {
        return directionConstraint;
    }

    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint = directionConstraint;
    }

    public int getProximityConstraint() {
        return proximityConstraint;
    }

    public void setProximityConstraint(int proximityConstraint) {
        this.proximityConstraint = proximityConstraint;
    }

    public String getLoggerName() {
        return loggerName;
    }

    public String getCommandNameForUri(String cmdUri) {
        ICommandCore cmd = getCommandCoreByURI(cmdUri);
        if(null!=cmd){
            return cmd.getName();
        }else{
            return null;
        }
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    public boolean isStagingDirty() {
        return stagingDirty;
    }

    public void setStagingDirty(boolean stagingDirty) {
        this.stagingDirty = stagingDirty;
    }

    public String getNotifyEmail() {
        return notifyEmail;
    }

    public void setNotifyEmail(String notifyEmail) {
        this.notifyEmail = notifyEmail;
    }

    public ICommandCore getCommandCore(String name) {
        return getCommand(name);
    }


    public ICommandCore getCommandCoreByURI(String commandUri) {
        return getCommandByURI(commandUri);
    }
}
