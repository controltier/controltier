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
 * XformDesc.java
 * 
 * User: greg
 * Created: Mar 11, 2004 11:54:56 AM
 * $Id: XformDesc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;

/**
 * XformDesc is a full description of a Transform definition.
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface XformDesc extends XformMapRef {


    /**
     * @return a String defining the MIME type of the output. e.g. "text/xml"
     */
    public String getOutputType();

    /**
     * @return the template doc reference
     */
    public DocRef getTemplateDoc();

    /**
     * @return a String defining the type of the output: either "simple" or "xsl"
     */
    public String getTemplateType();

    /**
     * @return the constraints on the context for this Transform.
     */
    public Constraint getConstraint();

    /**
     *
     * @return description of this Transform document
     */
    public String getDescription();


    /**
     * specifies if this transform is managed via a module
     * @return
     */
    boolean isManagementView();    
}
