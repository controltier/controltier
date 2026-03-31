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
 * Graph.java
 *
 * Created on October 30, 2002, 11:47 AM
 * $Id: Graph.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;


import java.io.OutputStream;
import java.io.Writer;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
/** 
 * (almost) drop-in replacement for att.grappa.Graph. Only useful for exporting to 'dot' format.
 *
 * @author greg
 */
public class Graph extends Subgraph{
    boolean directed;
    boolean strict;
    
    /** create new directed, non-strict graph with a name
     * @param name the name
     */
    public Graph(String name) {
        super((Subgraph)null,name);
        directed=true;
        strict=false;
    }
    
    /** create new graph with a name, and specifying whether it's directed and strict (no loops)
     * @param name the name
     * @param directed is the graph directed
     * @param strict is the graph strict
     */
    public Graph(String name, boolean directed, boolean strict){
        super((Subgraph)null,name);
        this.directed=directed;
        this.strict=strict;
    }
 
    /** print header for graph (different than subgraph)
     */
    private void printGraphHeader(PrintWriter output){
        output.println((strict?"strict ":"")+(directed?"di":"")+"graph \""+getName()+"\" {");
    }
    
    /** print graph to output stream
     */
    public void printGraph(OutputStream output){
        printGraph(new OutputStreamWriter(output));
    }
    
    /** print graph to writer
     */
    public void printGraph(Writer output){
        PrintWriter pw = new PrintWriter(output);
        printGraphHeader(pw);
        printSubgraphBody(pw);
        try{
            output.flush();
        }catch (java.io.IOException ex){
            ex.printStackTrace();
        }
    }
    
    /** return dot language of graph
     */
    public String toString(){
        StringWriter sw = new StringWriter();
        printGraph(sw);
        return sw.toString();
    }
}
