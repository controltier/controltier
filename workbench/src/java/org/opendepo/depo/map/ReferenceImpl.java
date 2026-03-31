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

package org.opendepo.depo.map;


import org.opendepo.depo.map.vocabulary.Types;


/**
 * ControlTier Software Inc. User: alexh Date: Sep 17, 2004 Time: 9:27:54 AM
 */
public class ReferenceImpl implements Reference {

    private String maprefUri;

    private ExtMap knowledgeMap;
    private String name;
    private String referenceMaprefUri;

    public ReferenceImpl(final ExtMap kmap,
                         final String maprefUri,
                         final String referenceMaprefUri,
                         final String name) {
        setKnowledgeMap(kmap);
        setMaprefUri(maprefUri);
        setName(name);
        setReferenceMaprefUri(referenceMaprefUri);

    }

    public String getDescription() {
        return getKnowledgeMap().getDocumentation(Utility.instanceRef(getReferenceMaprefUri()));
    }


    public String getResourceProject() {
        return getKnowledgeMap().getLiteralPropertyValue(Utility.instanceRef(getReferenceMaprefUri()),
                                                         Types.resource_project);
    }

    public String getResourceType() {
        return getKnowledgeMap().getLiteralPropertyValue(Utility.instanceRef(getReferenceMaprefUri()),
                                                         Types.resource_classname);
    }

    public String getResourceName() {
        return getKnowledgeMap().getLiteralPropertyValue(Utility.instanceRef(getReferenceMaprefUri()),
                                                         Types.resource_name);
    }

    public String getResourceExists() {
        return getKnowledgeMap().getLiteralPropertyValue(Utility.instanceRef(getReferenceMaprefUri()),
                                                         Types.resource_exists);
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }

    public void setKnowledgeMap(ExtMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getReferenceMaprefUri() {
        return referenceMaprefUri;
    }

    public void setReferenceMaprefUri(String referenceMaprefUri) {
        this.referenceMaprefUri = referenceMaprefUri;
    }
}
