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
 * Created on October 30, 2002, 11:46 AM
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;


import java.util.Hashtable;
import java.util.Enumeration;
import java.io.PrintWriter;
/** $Id: Element.java 5688 2006-01-14 20:00:28Z connary_scott $
 * abstract base class for Node, Graph, Edge, and Subgraph.
 * @author greg
 */
public abstract class Element {
    private Hashtable attrs;
    private String name;
    /** Creates a new instance of Element */
    public Element() {
        attrs = new Hashtable();
    }
    
    /** set the value of attribute k to v
     * @param k the name of the attribute
     * @param v the value for the attribute
     */
    public void setAttribute(String k, Object v){
        attrs.put(k,v);
    }
    
    /** return the attributes Hashtable */
    protected Hashtable getAttrs(){
        return attrs;
    }
    
    /** counter for automatically named elements */
    private static int counter=0;
    
    /** get a new automatic name for an element with a default name */
    protected synchronized static String newName(){
        return "x"+(counter++);
    }
    
    /** print closing bracket to PrintWriter */
    protected void printClose(PrintWriter output){
        output.println("}");
    }
    
    /** print a list of attributes to a PrintWriter
     * @param output the PrintWriter
     * @param ht the Hashtable of attributes
     */
    protected void printAttributeList(PrintWriter output, Hashtable ht){
        if(ht.size()>0){
            output.println("[");
            for(Enumeration e = ht.keys();e.hasMoreElements();){
                String k = (String) e.nextElement();
                Object o = ht.get(k);
                output.println("\t \""+k+"\" = \""+o+"\""+(e.hasMoreElements()?",":""));
            }
            output.print("]");
        }
        output.println(";");
    }
}
