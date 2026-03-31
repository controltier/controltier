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
 * GraphVizDataGenerator.java
 *
 * Created on September 18, 2003, 1:32 PM
 * $Id: GraphVizDataGenerator.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.services.servlet.depo.viewer;

/**
 * Interface for generator of graphViz graph data
 * @author  greg
 */
public interface GraphVizDataGenerator {
    /** generate graphViz data */
    public GraphVizData generate(GraphQueryParameters params, GraphVizData cached) throws GeneratorException;
}
