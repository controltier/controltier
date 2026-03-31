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

package com.controltier.commander;

import com.controltier.ctl.common.Extension;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.utils.IPropertyLookup;

import java.util.Map;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Aug 16, 2005
 * Time: 9:40:37 AM
 */
public class ExtensionLookup implements IPropertyLookup {
    static String SERVER_URI_PROPERTY = CommanderConstants.FRAMEWORK_SERVER_URI_PROPERTY;
    static String EXTENSION_NAME = CommanderConstants.EXTENSION_NAME;

    final IPropertyLookup lookup;

    public ExtensionLookup(final Framework framework) {
        final Extension extension = framework.getExtensionMgr().getExtension(EXTENSION_NAME);
        lookup = extension.getPropertyLookup();
    }

    public static ExtensionLookup create(final Framework framework) {
        return new ExtensionLookup(framework);
    }


    public String getProperty(final String propName) {
        return lookup.getProperty(propName);
    }

    public boolean hasProperty(final String propName) {
        return lookup.hasProperty(propName);
    }

    public Map getPropertiesMap() {
        return lookup.getPropertiesMap();
    }

    /**
     * Looks up the server url from the extension properties
     *
     * @param framework the {@link Framework} instance to use to make lookup
     * @return url string
     */
    public static String lookupServerUrl(final Framework framework) {
        return create(framework).getProperty(SERVER_URI_PROPERTY);
    }

}
