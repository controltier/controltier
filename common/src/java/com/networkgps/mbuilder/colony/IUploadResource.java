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
 * IUploadResource.java
 * 
 * User: greg
 * Created: Feb 7, 2005 1:26:40 PM
 * $Id: IUploadResource.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.mbuilder.colony;


import com.networkgps.itnav.colony.Marshallable;


/**
 * IUploadResource is an interface for uploading a resource from commander to mbuilder.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public interface IUploadResource extends Marshallable{
    /** Name of the project */
    public String getProject();

    /** URI of the module */
    public String getMaprefUri();

    /** path of the resource */
    public String getExtResourcesPath();

    /** content of the resource */
    public byte[] getExtResourceContent();

    /**
     * true if a Restage should occurr after the resource is modified.
     */
    public boolean isDoRestage();
}
