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
 * Subgraph.java
 *
 * Created on October 30, 2002, 11:47 AM
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;


import java.util.Hashtable;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.Iterator;
import java.io.PrintWriter;
/** $Id: Subgraph.java 8007 2008-03-29 01:06:19Z gschueler $
 * (almost) drop-in replacement for att.grappa.Subgraph
 * @author greg
 */
public class Subgraph extends Element {
    private Hashtable nodeAttrs;
    private Hashtable edgeAttrs;
    private Hashtable nodes;
    private Hashtable edges;
    private Hashtable subgraphs;
    private String name;
    int edgeCounter=0;
    /** Creates a new instance of Subgraph as a child of another Subgraph, with a given name
     * @param sub the parent subgraph
     * @param name the name of the graph
     */
    public Subgraph(Subgraph sub, String name) {
        super();
        this.name=name.intern();
        nodeAttrs=new Hashtable();
        edgeAttrs=new Hashtable();
        nodes=new Hashtable();
        edges=new Hashtable();
        subgraphs=new Hashtable();
        if(sub!=null)
            sub.addSubgraph(this);
    }
    
    String newEdgeCounterName(){
        return "edge"+(edgeCounter++);
    }
    
    /** Creates a new instance of Subgraph as a child of another Subgraph, with a default name
     * @param sub the parent subgraph
     */
    public Subgraph(Subgraph sub){
        this(sub, newName());
    }
    
    /** set the name of the subgraph */
    private void setName(String name){
        this.name=name;
    }
    
    /** get the name of the subgraph */
    public String getName(){
        return name;
    }
    
    /** set a default attribute for Nodes */
    public void setNodeAttribute(String key, Object value){
        nodeAttrs.put(key,value);
    }
    
    /** set a default attribute for Edges */
    public void setEdgeAttribute(String key, Object value){
        edgeAttrs.put(key,value);
    }
    
    /** add a node to the subgraph */
    public void addNode(Node n){
        nodes.put(n.getName(),n);
    }
    
    /** add an edge to the subgraph */
    public void addEdge(Edge e){
        edges.put(e.getName(),e);
    }
    
    /** add a subgraph to the subgraph */
    public void addSubgraph(Subgraph s){
        subgraphs.put(s.getName(),s);
    }
    
    
    //printing
    
    /** print specific header for subgraph*/
    private void printGraphHeader(PrintWriter output){
        output.println("subgraph \""+getName()+"\" {");
    }
    
    /** print all graph attributes */
    private void printGraphAttributes(PrintWriter output){
        if(getAttrs().size()>0){
            output.print("graph ");
            printAttributeList(output, getAttrs());
        }
    }
    
    /** print all node attributes */
    private void printNodeAttributes(PrintWriter output){
        if(nodeAttrs.size()>0){
            output.print("node ");
            printAttributeList(output, nodeAttrs);
        }
    }
    
    /** print all edge attributes */
    private void printEdgeAttributes(PrintWriter output){
        if(edgeAttrs.size()>0){
            output.print("edge ");
            printAttributeList(output, edgeAttrs);
        }
    }
    
    /** Print all nodes.
     *  The Nodes must be sorted to canonicalize the graph generated
     */
    private void printNodes(PrintWriter output){
        Node nodelist[] = new Node[nodes.size()];
        int i=0;
        for(Enumeration e = nodes.keys();e.hasMoreElements();){
            String k = (String)e.nextElement();
            Node node = (Node)nodes.get(k);
            nodelist[i++]=node;
        }
        java.util.Arrays.sort(nodelist,new java.util.Comparator(){
            public int compare(Object a, Object b){
                if(!(a instanceof Node) || !(b instanceof Node))
                    throw new ClassCastException();
                return ((Node)a).getName().compareTo(((Node)b).getName());
            }
        });
        for(int x=0;x<nodelist.length;x++){
            nodelist[x].printNode(output);
        }
    }
    
    /** print all edges */
    private void printEdges(PrintWriter output){
        ArrayList l = new ArrayList(edges.keySet());
        java.util.Collections.sort(l);
        for(Iterator i = l.iterator(); i.hasNext();){
            String k = (String)i.next();
            Edge edge = (Edge)edges.get(k);
            edge.printEdge(output);
        }
    }
    
    /** print all subgraphs */
    private void printSubgraphs(PrintWriter output){
        for(Enumeration e = subgraphs.keys();e.hasMoreElements();){
            String k = (String)e.nextElement();
            Subgraph sub = (Subgraph)subgraphs.get(k);
            sub.printSubgraph(output);
        }
    }
    
    /** print the subgraph to the PrintWriter in dot format */
    public void printSubgraph(PrintWriter output){
        printGraphHeader(output);
        printSubgraphBody(output);
        
    }
    
    /** print the Subgraph in 'dot' format to the output writer */
    protected void printSubgraphBody(PrintWriter output){
        printGraphAttributes(output);
        printNodeAttributes(output);
        printEdgeAttributes(output);
        printNodes(output);
        printEdges(output);
        printSubgraphs(output);
        
        printClose(output);
    }
}
