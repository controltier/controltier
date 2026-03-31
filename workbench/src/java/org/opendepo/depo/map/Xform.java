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
 * Xform.java
 *
 * Created on January 29, 2004, 4:09 PM
 * $Id: Xform.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Date;


/**
 * @author greg
 */
public interface Xform extends XformDesc, MapRef {

    /*
     * @return the revision of the Template doc used in this Transform.
    public RevNum getTemplateRevNum();
    */

    /**
     * @return the revision number of the Instance target the last time this Transform was generated
     */
    public RevNum getTargetRevNum();

    /**
     * @return the Instance for the target
     */
    public Instance getTargetInstance() throws DepoException;

    /**
     * @return the ExtMap associated with this Xform
     */
    public ExtMap getKnowledgeMap();

    /**
     * @return the Doc instance for the output file
     */
    public Doc getOutput() throws DepoException;

    /**
     * @return the Doc instance for the template file
     */
    public Doc getTemplate() throws DepoException;

    public String getAuthor();
    public Date getCreationDate();
}
