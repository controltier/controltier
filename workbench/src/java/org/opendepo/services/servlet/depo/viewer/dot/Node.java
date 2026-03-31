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
 * Node.java
 *
 * Created on October 30, 2002, 11:48 AM
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;


import java.util.Hashtable;
import java.io.PrintWriter;
/** $Id: Node.java 5688 2006-01-14 20:00:28Z connary_scott $
 * (almost) drop-in replacement for att.grappa.Node class, at least for purposes of 'dot' exporting.
 * @author greg
 */
public class Node extends Element implements Constants {
    String name;
    /** Creates a new instance of Node in the specificed Subgraph and with the specified name
     * @param g the subgraph to place the node in
     * @param name the name of the node
     */
    public Node(Subgraph g, String name) {
        super();
        this.name=name;
        g.addNode(this);
    }
    
    /** Creates a new instance of Node in a specified subgraph with a default name
     * @param g parent subgraph for the node
     */
    public Node(Subgraph g){
        this(g,newName());
    }
    
    /** return the node's name
     */
    public String getName(){
        return name;
    }
    
    /** print the node to a printwriter
     */
    public void printNode(PrintWriter output){
        output.print("\""+getName()+"\" ");
        printAttributeList(output,getAttrs());
    }
}
