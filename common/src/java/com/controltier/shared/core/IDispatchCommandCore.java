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
* IDispatchCommandCore.java
* 
* User: greg
* Created: Sep 17, 2008 4:01:45 PM
* $Id$
*/
package com.controltier.shared.core;

/**
 * IDispatchCommandCore defines a common core interface for the DispatcCommand schema object.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface IDispatchCommandCore extends ICommandCore {
    /**
     * Return name of dispatched command.
     *
     * @return name of dispatched command.
     */
    String getDispatchCommand();

    /**
     * Return true if a match is required.
     *
     * @return Return true if a match is required.
     */
    boolean isRequireMatch();

    /**
     * Return name of attribute to supply the value for requireMatch
     *
     * @return name of attribute to supply the value for requireMatch
     */
    String getRequireMatchAttribute();

    /**
     * Return the sort order
     *
     * @return the sort order
     */
    String getSortOrder();

    /**
     * Return name of attribute to supply the value for sortOrder
     *
     * @return name of attribute to supply the value for sortOrder
     */
    String getSortOrderAttribute();

    /**
     * Return the sort key
     *
     * @return the sort key
     */
    String getSortKey();

    /**
     * Return name of attribute to supply the value for sortKey
     *
     * @return name of attribute to supply the value for sortKey
     */
    String getSortKeyAttribute();

    /**
     * Return the dispatch strategy (nodedispatch/localdispatch)
     *
     * @return the dispatch strategy (nodedispatch/localdispatch)
     */
    String getDispatchStrategy();
   
    /**
     * Return name of attribute to supply the value for dispatchStrategy
     *
     * @return name of attribute to supply the value for dispatchStrategy
     */
    String getDispatchStrategyAttribute();

    /**
     * Return the dispatch options.
     *
     * @return the dispatch options.
     */
    String getDispatchOptions();

    /**
     * Return name of attribute to supply the value for dispatchOptions
     *
     * @return name of attribute to supply the value for dispatchOptions
     */
    String getDispatchOptionsAttribute();

    /**
     * return the dispatch target type.
     *
     * @return the dispatch target type.
     */
    String getDispatchTargetType();

    /**
     * Return the resource name value/pattern.
     *
     * @return the resource name value/pattern.
     */
    String getResourceName();

    /**
     * Return name of attribute to supply the value for resourceName
     *
     * @return name of attribute to supply the value for resourceName
     */
    String getResourceNameAttribute();

    /**
     * return the resource type value/pattern.
     *
     * @return the resource type value/pattern.
     */
    String getResourceType();

    /**
     * Return name of attribute to supply the value for resourceType
     *
     * @return name of attribute to supply the value for resourceType
     */
    String getResourceTypeAttribute();

    /**
     * Return the resource order value/pattern.
     *
     * @return the resource order value/pattern.
     */
    String getResourceOrder();

    /**
     * Return name of attribute to supply the value for resourceOrder
     *
     * @return name of attribute to supply the value for resourceOder
     */
    String getResourceOrderAttribute();

    /**
     * Return name of attribute to supply the value for threadCount
     *
     * @return name of attribute to supply the value for threadCount
     */
    String getThreadCountAttribute();


    /** dispatch target type: depdendencies constant value {@value} */
    public final String DISPATCH_DEPENDENCIES = "dependencies";
    /** dispatch target type: deployments constant value {@value } */
    public final String DISPATCH_DEPLOYMENTS = "deployments";
    /** dispatch target type: object constant value {@value } */
    public final String DISPATCH_OBJECT = "object";
    /** dispatch strategy: nodedispatch constant value {@value} */
    public final String STRATEGY_NODEDISPATCH = "nodedispatch";
    /** dispatch strategy: localdispatch constant value {@value} */
    public final String STRATEGY_LOCALDISPATCH = "localdispatch";
}
