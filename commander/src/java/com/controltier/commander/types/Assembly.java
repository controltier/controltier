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

package com.controltier.commander.types;

import com.networkgps.itnav.colony.wrap.AssemblyEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import org.apache.log4j.Category;

import java.util.*;


public class Assembly extends Resource {

    static Category logger = Category.getInstance(Assembly.class.getName());

    private boolean includeExistingResources = true;

    public boolean getIncludeExistingResources() {
        return this.includeExistingResources;
    }

    public void setIncludeExistingResources(boolean b) {
        this.includeExistingResources = b;
    }

    public String usage() {
        return "<assembly name=\"aName\"\n" +
                "   type=\"aType\"\n" +
                "   description=\"a description\"\n" +
                "   includeExistingResources=\"true|false\"\n" +
                "   maprefUri=\"aMaprefUri\">\n" +
                "       <entityreference maprefUri=\"aMaprefUri1\"/>\n" +
                "         ... \n" +
                "       <entityreference maprefUri=\"aMaprefUriN\">\n" +
                "   </assembly>\n";
    }

    protected List entityRefs = new ArrayList();

    public EntityReference createEntityReference() {
        EntityReference er = new EntityReference();
        entityRefs.add(er);
        return er;
    }

    public boolean validate() {
        super.validate();
        return true;
    }


    public ResourceEntImpl populateEnt() {
        AssemblyEntImpl sei = new AssemblyEntImpl();
        sei.setFrameworkProject(this.getFrameworkProject());
        sei.setComment(this.getComment());
        sei.setAuthor(this.getAuthor());
        sei.setMaprefUri(this.getMaprefUri());
        sei.setName(this.getName());
        sei.setType(this.getType());
        sei.setDescription(this.getDescription());
        sei.setIncludeExistingResources(this.getIncludeExistingResources());

        if (getTags().size()>0) {
            List list = new ArrayList();
            list.addAll(getTags());
            sei.setSelectedResourceTags(list);
        }

        List refUris = new ArrayList();
        for (Iterator iter = entityRefs.iterator(); iter.hasNext();) {
            EntityReference er = (EntityReference) iter.next();
            er.validAttributes();
            refUris.add(er.getMaprefUri());
            logger.info("added entityreference with mapref-uri:" + er.getMaprefUri());
        }
        sei.setSelectedResources(refUris);

        return sei;
    }
}

