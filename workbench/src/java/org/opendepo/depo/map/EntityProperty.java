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

//
// $Id: EntityProperty.java 8702 2008-09-12 00:14:59Z gschueler $
//
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Collection;


/**
 * Default implementation of Property interface.  Forwards all method calls to its KnowledgeMap.
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class EntityProperty implements Property {

    private String name;
    private ExtMap knowledgeMap;
    private String maprefUri;
    private String domainName;

    public EntityProperty(ExtMap map, String maprefUri, String name) {
        setKnowledgeMap(map);
        setMaprefUri(maprefUri);
        setName(name);
    }

    public Cls getDomain() throws DepoException {
        return getKnowledgeMap().getDomain(this);
    }

    public PropertyRange getRange() throws DepoException {
        return getKnowledgeMap().getRange(this);
    }

    public Collection getAllowedClses(ClsRef cls) throws DepoException {
        return getKnowledgeMap().getAllowedClses(this, cls);
    }

    public Collection getSingletonAllowedClses(ClsRef cls) throws DepoException {
        return getKnowledgeMap().getSingletonAllowedClses(this, cls);
    }

    public Collection getAllowedParents(ClsRef cls) throws DepoException {
        return getKnowledgeMap().getAllowedParents(this, cls);
    }

    public Collection getAllowedParents() {
        return getKnowledgeMap().getAllowedParents(this);
    }

    public Collection getAllowedValues() {
        return getKnowledgeMap().getAllowedValues(this);
    }

    public void setDomain(Cls cls) throws DepoException {
        getKnowledgeMap().setDomain(this, cls);
    }

    public void setRange(Cls cls) {
        getKnowledgeMap().setRange(this, cls);
    }

    public void setAllowedClses(Cls domain, Collection c) throws DepoException {
        getKnowledgeMap().setAllowedClses(this, domain, c);
    }

    public void setSingletonAllowedClses(Cls domain, Collection c) throws DepoException {
        getKnowledgeMap().setSingletonAllowedClses(this, domain, c);
    }

    public boolean hasSingletonAllowedCls(Cls parentCls, ClsRef childClsRef) throws DepoException {
        return getKnowledgeMap().hasSingletonAllowedCls(this,parentCls,childClsRef);
    }

    public void setAllowedParents(Cls domain, Collection c) throws DepoException {
        getKnowledgeMap().setAllowedParents(this, domain, c);
    }

    public void setAllowedValues(Cls domain, String[] values) throws DepoException {
        getKnowledgeMap().setAllowedValues(this, domain, values);
    }

    public void setDefaultValues(Cls domain, String[] values) throws DepoException {
        getKnowledgeMap().setDefaultValues(this, domain, values);
    }

    public void setEnforceConstrainedValues(Cls domain, boolean b) throws DepoException {
        getKnowledgeMap().setEnforceConstrainedValues(this, domain, b);
    }

    public boolean isEnforceConstrainedValues(Cls domain) throws DepoException {
        return getKnowledgeMap().isEnforceConstrainedValues(this, domain);
    }


    /**
     * Return the URI of the type that defines the property override for this property in the given domain
     * @param domain the domain class
     * @return URI of type defining property override for the given domain class and this property, or null if not found
     * @throws DepoException
     */
    public String findInheritedPropertyOverride(Cls domain) throws DepoException {
        return getKnowledgeMap().findInheritedPropertyOverride(this, domain);
    }

    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("Property(");
        buffer.append(getName());
        buffer.append(")");
        return buffer.toString();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }

    public void setKnowledgeMap(ExtMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }
}