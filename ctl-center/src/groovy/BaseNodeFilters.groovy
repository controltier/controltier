import com.controltier.ctl.tasks.controller.node.NodeSet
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
* NodesQuery.java
*
* User: greg
* Created: Jan 20, 2010 11:48:26 AM
* $Id$
*/

/**
 * Represents a query corresponding to the filters available for a {@link com.controltier.ctl.tasks.controller.node.NodeSet}
 */
public class BaseNodeFilters {

    String nodeInclude
    String nodeExclude
    String nodeIncludeName
    String nodeExcludeName
    String nodeIncludeType
    String nodeExcludeType
    String nodeIncludeTags
    String nodeExcludeTags
    String nodeIncludeOsName
    String nodeExcludeOsName
    String nodeIncludeOsFamily
    String nodeExcludeOsFamily
    String nodeIncludeOsArch
    String nodeExcludeOsArch
    String nodeIncludeOsVersion
    String nodeExcludeOsVersion
    Boolean nodeExcludePrecedence=true

    static constraints = {
        nodeInclude(nullable: true)
        nodeExclude(nullable: true)
        nodeIncludeName(nullable: true)
        nodeExcludeName(nullable: true)
        nodeIncludeType(nullable: true)
        nodeExcludeType(nullable: true)
        nodeIncludeTags(nullable: true)
        nodeExcludeTags(nullable: true)
        nodeIncludeOsName(nullable: true)
        nodeExcludeOsName(nullable: true)
        nodeIncludeOsFamily(nullable: true)
        nodeExcludeOsFamily(nullable: true)
        nodeIncludeOsArch(nullable: true)
        nodeExcludeOsArch(nullable: true)
        nodeIncludeOsVersion(nullable: true)
        nodeExcludeOsVersion(nullable: true)
        nodeExcludePrecedence(nullable: true)
    }

    public boolean nodeFilterIsEmpty(){
        return !(nodeInclude||nodeExclude||nodeIncludeName||nodeExcludeName||nodeIncludeType||nodeExcludeType||
               nodeIncludeTags || nodeExcludeTags|| nodeIncludeOsName || nodeExcludeOsName || nodeIncludeOsFamily ||
            nodeExcludeOsFamily || nodeIncludeOsArch||nodeExcludeOsArch || nodeIncludeOsVersion||nodeExcludeOsVersion)
    }
}