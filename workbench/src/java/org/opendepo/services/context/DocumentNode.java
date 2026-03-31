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
// $Id: DocumentNode.java 9659 2010-01-09 23:24:18Z ahonor $
//

package org.opendepo.services.context;


import org.dom4j.Element;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.Revis;
import org.opendepo.services.version.VersionFacility;

import java.util.Collection;
import java.util.Iterator;


public abstract class DocumentNode {
    // instance
    private Instance instance = null;

    public Instance getInstance() {return this.instance;}

    public void setInstance(Instance instance) {this.instance = instance;}

    // element
    private Element element = null;

    public Element getElement() {return this.element;}

    public void setElement(Element element) {this.element = element;}

    // revision
    public String getRevisionString() throws DepoException {
        // default version number
        Integer version = new Integer(0);
        // get project name
        String project = getInstance().getKnowledgeMap().getProject().getName();
        // lookup last revision for this instance
        Collection versions = VersionFacility.instance().getLastObjectRevisions(project,
                                                                                getInstance().getMaprefUri(),
                                                                                1);
        // check if any versions exist
        if (versions.size() > 0) {
            Iterator iter = versions.iterator();
            Revis rv = (Revis) iter.next();
            // set it
            version = new Integer(rv.getRevisionNumber().toInt());
        }
        return version.toString();

    }


    /*
     * writeToElement
     */
    public abstract void writeToElement(Element element) throws DepoException;


    /*
     * default constructor
     */
    public DocumentNode(Instance instance, Element element) throws DepoException {
        setInstance(instance);
        setElement(element);
        System.out.println("Created new DocumentNode instance for :" + instance.getName());
    }

}
