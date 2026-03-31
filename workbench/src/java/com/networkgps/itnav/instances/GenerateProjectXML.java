/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* GenerateYAWL.java
* 
* User: greg
* Created: Sep 23, 2008 10:56:23 AM
* $Id$
*/
package com.networkgps.itnav.instances;

import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.dom4j.Document;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.opendepo.services.context.ContextView;
import org.opendepo.services.document.ProjectDocumentOptions;

import java.util.*;
import java.util.List;
import java.io.StringWriter;

import com.controltier.model.gen.IModel;
import com.networkgps.itnav.autodoc.PassThruRenderAction;


/**
 * GenerateProjectXML generates the project.xml document for a particular resource with given proximityConstraint and directionConstraint.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class GenerateProjectXML extends Bean implements ProjectDocumentOptions {
    private int proximityConstraint;
    private String directionConstraint;
    private boolean includeDeploymentNodeReferrers;
    public Object go() throws Exception {
        validProject();
        String resourceType = getResourceType();
        String resourceName = getResourceName();
        if (null == getMaprefUri() && null != getResourceName() && null != getResourceType() && null != getFrameworkProject()) {
            if (Access.existsInstance(resourceName, resourceType, getFrameworkProject())) {
                setMaprefUri(Access.getMaprefUri(resourceName, resourceType, getFrameworkProject()));
            }else {
                throw new ResourceException(
                        "Could not find instance for resourceType,resourceName: " + resourceType + ", " + resourceName);
            }
        }
        validMaprefUri();

        Document contentDocument = Access.generateProjectXML(this);
        StringWriter sw = new StringWriter();
        OutputFormat of = OutputFormat.createPrettyPrint();

        XMLWriter writer = new XMLWriter(sw, of);

        writer.write(contentDocument);

        String content = sw.toString();

        List l = new ArrayList();
        ProcessResult aggregate = new ProcessResultBase(l);
        aggregate.setAggregate(true);
        ProcessResult rend = new ProcessResultBase();
        rend.setName(PassThruRenderAction.RENDER_CONTENT_STRING);
        rend.setScope("request");
        rend.setData(content);
        l.add(rend);

        ProcessResult rend2 = new ProcessResultBase();
        rend2.setName(PassThruRenderAction.RENDER_CONTENT_MIME_TYPE);
        rend2.setScope("request");
        rend2.setData("text/xml");
        l.add(rend2);


        return aggregate;
    }


    public int getProximityConstraint() {
        return proximityConstraint;
    }

    public void setProximityConstraint(int proximityConstraint) {
        this.proximityConstraint = proximityConstraint;
    }

    public String getDirectionConstraint() {
        return directionConstraint;
    }

    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint = directionConstraint;
    }

    public boolean isIncludeDeploymentNodeReferrers() {
        return includeDeploymentNodeReferrers;
    }

    public void setIncludeDeploymentNodeReferrers(boolean includeDeploymentNodeReferrers) {
        this.includeDeploymentNodeReferrers = includeDeploymentNodeReferrers;
    }
}
