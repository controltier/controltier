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
 * GraphGenerator.java
 *
 * Created on September 17, 2003, 5:42 PM
 * $Id: GraphGenerator.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.services.servlet.depo.viewer;

/**
 * Interface for generating graph data, and rendering the data.
 *
 * @author  greg
 */
public interface GraphGenerator {
    /** generate graph data using cached data
     */
    public GraphData generate(GraphQueryParameters params, GraphData cached) throws GeneratorException;
    
    /** render graph data as an image map
     */
    public CMAPGraphData renderCMAP(GraphQueryParameters params, GraphData cached) throws GeneratorException;
    
    /** render graph data as an image
     */
    public ImageGraphData renderImage(GraphQueryParameters params, GraphImageParameters iParams, GraphData cached) throws GeneratorException;
}
