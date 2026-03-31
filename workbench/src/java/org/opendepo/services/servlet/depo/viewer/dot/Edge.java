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
 * Edge.java
 *
 * Created on October 30, 2002, 11:48 AM
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;


import java.io.PrintWriter;


/**
 * $Id: Edge.java 8007 2008-03-29 01:06:19Z gschueler $ (almost) drop-in replacement for att.grappa.Edge, for 'dot'
 * output purposes.
 *
 * @author greg
 */
public class Edge extends Element {
    private Node head;
    private Node tail;
    private String headPort;
    private String tailPort;
    private String name;

    /**
     * Creates a new instance of Edge
     *
     * @param g        the subgraph parent of the edge
     * @param tail     the tail Node (source)
     * @param tailPort port on the tail Node to attach to
     * @param head     the head Node (sink)
     * @param headPort port on the head Node to attach to
     * @param key      identifying key (unused)
     * @param name     name of the node
     */
    public Edge(Subgraph g, Node tail, String tailPort, Node head, String headPort, String key, String name) {
        super();
        this.tail = tail;
        this.head = head;
        this.tailPort = tailPort;
        this.headPort = headPort;
        this.name = name;
        g.addEdge(this);
    }

    /**
     * Creates a new instance of Edge with a default name
     *
     * @param g        the subgraph parent of the edge
     * @param tail     the tail Node (source)
     * @param tailPort port on the tail Node to attach to
     * @param head     the head Node (sink)
     * @param headPort port on the head Node to attach to
     * @param key      identifying key (unused)
     */
    public Edge(Subgraph g, Node tail, String tailPort, Node head, String headPort, String key) {
        this(g, tail, tailPort, head, headPort, key, g.newEdgeCounterName());
    }

    /**
     * Creates a new instance of Edge with a default name
     *
     * @param g        the subgraph parent of the edge
     * @param tail     the tail Node (source)
     * @param tailPort port on the tail Node to attach to
     * @param head     the head Node (sink)
     * @param headPort port on the head Node to attach to
     */
    public Edge(Subgraph g, Node tail, String tailPort, Node head, String headPort) {
        this(g, tail, tailPort, head, headPort, null, g.newEdgeCounterName());
    }

    /**
     * Creates a new instance of Edge
     *
     * @param g    the subgraph parent of the edge
     * @param tail the tail Node (source)
     * @param head the head Node (sink)
     * @param name name of the node
     */
    public Edge(Subgraph g, Node tail, Node head, String name) {
        this(g, tail, null, head, null, null, name);
    }

    /**
     * Creates a new instance of Edge with default name
     *
     * @param g    the subgraph parent of the edge
     * @param tail the tail Node (source)
     * @param head the head Node (sink)
     */
    public Edge(Subgraph g, Node tail, Node head) {
        this(g, tail, null, head, null, null, g.newEdgeCounterName());
    }

    /**
     * return the head node of this edge
     */
    public Node getHead() {
        return head;
    }

    /**
     * return the tail node of this edge
     */
    public Node getTail() {
        return tail;
    }

    /**
     * return the name of this edge
     */
    public String getName() {
        return name;
    }

    /**
     * print the edge in dot format to the PrintWriter
     */
    public void printEdge(PrintWriter output) {
        output.print("\"" + tail.getName() + "\"" + (tailPort != null ? ":\"" + tailPort + "\"" : "") + " -> \""
                     + head.getName()
                     + "\""
                     + (headPort
                        != null
                        ? ":\""
                          + headPort + "\""
                        : "")
                     + " ");
        printAttributeList(output, getAttrs());
    }

}
