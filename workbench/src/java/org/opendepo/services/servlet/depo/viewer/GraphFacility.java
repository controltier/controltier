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
 * GraphFacility.java
 *
 * Created on September 18, 2003, 1:43 PM
 * $Id: GraphFacility.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.services.servlet.depo.viewer;

import org.opendepo.services.AbstractFacility;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * Factory for acquiring GraphGenerator instance.
 *
 * @author greg
 */
public final class GraphFacility extends AbstractFacility{
    
    private GraphFacility() {
    }
    
    /**
     * Returns an instance of GraphGenerator
     *
     * @return a GraphGenerator instance
     * @param params Query parameters for the generator
     *
     */
    public static GraphGenerator graphGeneratorInstance(){
        return new GraphVizGraphGeneratorImpl();
    }

    /**
     * Returns a map of valid image format identifiers
     * and the associated mime type.
     * @return map of supported image formats and mime types.
     */
    public static Map supportedImageFormatsMap(){
        return GraphVizGraphGeneratorImpl.supportedImageFormatsMap();
    }
    

    /**
     * Returns the list of entity orders.
     */
    public static List resourceOrders() {
        return java.util.Arrays.asList(
            new String[]{
                /*RES_ORDER,*/ MapUtil2.ASM_ORDER,
                MapUtil2.SET_ORDER,
                MapUtil2.STA_ORDER,
                MapUtil2.COM_ORDER,
                MapUtil2.PAC_ORDER,
                MapUtil2.DEP_ORDER
            });
    }



}
