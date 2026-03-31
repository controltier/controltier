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
 * Created on Sep 11, 2003
 * by greg
 * $Id: GraphVizDataGeneratorImpl.java 9659 2010-01-09 23:24:18Z ahonor $
 */
package org.opendepo.services.servlet.depo.viewer;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Revis;
import org.opendepo.services.mbuilder.*;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.servlet.depo.viewer.dot.*;

import java.util.*;


/**
 * GraphVizDataGeneratorImpl implements GraphVizDataGenerator, and is the default implementation for generating "dot"
 * data from the KnowledgeMap
 *
 * @author greg
 */
class GraphVizDataGeneratorImpl implements GraphVizDataGenerator {
    static Logger logger = Logger.getLogger(GraphVizDataGeneratorImpl.class);

    private String graphBGColor = "#ffffff";
    private String textColor = "#000000";
    private String nodeBGColor = "#ffffff";
    private String graphName = "Graph";

    private boolean showAllSettings = false;

    String baseURL;
    String maprefUri;
    String fontPath;
    String fontName;
    String fontSize;
    boolean internalView = true;
    int scope = GraphConstants.ASM_SCOPE;


    /**
     * Create new instance
     *
     * @param fontPath font path to pass to 'dot'
     * @param fontSize size of font to use
     * @param fontName name of font to use
     */
    public GraphVizDataGeneratorImpl(String fontPath, String fontSize, String fontName) {
        super();
        this.fontPath = fontPath;
        this.fontSize = fontSize;
        this.fontName = fontName;
    }


    /**
     * Generate the "dot" language data from the KnowledgeMap data for an instance.
     *
     * @param params   a GraphQueryParameters value
     * @param original Any cached graph data.  May be null. If it is not null and the {@link GraphData#getData()} method
     *                 doesn't return null, then this data is returned.
     *
     * @return GraphData instance containing the rendered "dot" data.
     */
    public GraphVizData generate(GraphQueryParameters params, GraphVizData original) throws GeneratorException {
        if (null != params.getModuleUri()) {
            return generateModuleView(params, original);
        } else if (params.isInternalView()) {
            return generateInternalView(params, original);
        } else {
            return generateExternalView(params, original);
        }
    }


    /**
     * create and initialize new graph
     */
    private Graph initGraph() {
        Graph graph = new Graph(graphName);
        graph.setAttribute(Constants.CLUSTERRANK_ATTR, "local");
        graph.setAttribute(Constants.BACKGROUND_ATTR, graphBGColor);
        graph.setAttribute("remincross", "true");
        graph.setAttribute("compound", "true");
        if (fontPath != null) {
            graph.setAttribute(Constants.FONTPATH_ATTR, fontPath);
        }
        if (fontName != null) {
            graph.setAttribute(Constants.FONTNAME_ATTR, fontName);
            graph.setNodeAttribute(Constants.FONTNAME_ATTR, fontName);
            graph.setEdgeAttribute(Constants.FONTNAME_ATTR, fontName);
            //System.err.println("fontName set to "+fontName);
        }
        if (fontSize != null) {
            graph.setAttribute(Constants.FONTSIZE_ATTR, fontSize);
            graph.setNodeAttribute(Constants.FONTSIZE_ATTR, fontSize);
            graph.setEdgeAttribute(Constants.FONTSIZE_ATTR, fontSize);
            //System.err.println("fontSize set to "+fontSize);
        }

        graph.setNodeAttribute(Constants.SHAPE_ATTR, Constants.ELLIPSE_SHAPE);
        graph.setNodeAttribute(Constants.FILLCOLOR_ATTR, nodeBGColor);
        graph.setNodeAttribute(Constants.STYLE_ATTR, "filled");
        graph.setNodeAttribute(Constants.FONTCOLOR_ATTR, textColor);

        graph.setEdgeAttribute("labelfontcolor", "#444444");
        graph.setEdgeAttribute(Constants.FONTCOLOR_ATTR, "#444444");
        graph.setEdgeAttribute(Constants.FONTNAME_ATTR, "ariali");
//        graph.setEdgeAttribute("decorate", "true");
        return graph;
    }


    /**
     * get graph name
     *
     * @return graph name
     */
    public String getGraphName() {
        return graphName;
    }

    /**
     * set graph name
     *
     * @param name graph name
     */
    public void setGraphName(String name) {
        graphName = name;
    }

    /**
     * get font size in points
     *
     * @return font size
     */
    public String getFontSize() {
        return fontSize;
    }

    /**
     * set font size in points
     *
     * @param size font size
     */
    public void setFontSize(String size) {
        fontSize = size;
    }

    /**
     * get graph BG color ("#XXXXXX" six hex digits)
     *
     * @return the color
     */
    public String getGraphBGColor() {
        return graphBGColor;
    }

    /**
     * set graph BG color ("#XXXXXX" six hex digits)
     *
     * @param bgcolor the color
     */
    public void setgraphBGColor(String bgcolor) {
        graphBGColor = bgcolor;
    }


    /**
     * get node BG color ("#XXXXXX" six hex digits)
     *
     * @return the color
     */
    public String getNodeBGColor() {
        return nodeBGColor;
    }

    /**
     * set node BG color ("#XXXXXX" six hex digits)
     *
     * @param bgcolor the color
     */
    public void setNodeBGColor(String bgcolor) {
        nodeBGColor = bgcolor;
    }


    /**
     * get text color ("#XXXXXX" six hex digits)
     *
     * @return the color
     */
    public String getTextColor() {
        return textColor;
    }

    /**
     * set text color ("#XXXXXX" six hex digits)
     *
     * @param color the color
     */
    public void setTextColor(String color) {
        textColor = color;
    }

    public void setShowAllSettings(boolean show) {
        showAllSettings = show;
    }

    public boolean getShowAllSettings() {
        return showAllSettings;
    }

    private void setupModuleNode(Node n, String label, String url, int vers) {
        n.setAttribute(Constants.LABEL_ATTR, escapeRecordValues(label) + " (v"+vers+")");
        n.setAttribute(Constants.TOOLTIP_ATTR, escapeRecordValues(label) + " &lt;Module&gt; (v"+vers+")");
        n.setAttribute(Constants.SHAPE_ATTR, "Mrecord");
        n.setAttribute(Constants.COLOR_ATTR, "#dddddd");
        n.setAttribute(Constants.FILLCOLOR_ATTR, "#ffffee");
        n.setAttribute(Constants.STYLE_ATTR, "filled");

        if (url != null) {
            n.setAttribute(Constants.URL_ATTR, url);
        }

    }

    private void setupModuleEdge(Edge e) {
        e.setAttribute(Constants.COLOR_ATTR, "#dddddd");
        e.setAttribute(Constants.ARROWHEAD_ATTR, "box");
    }

    private void setupManagerEdge(Edge e) {
        e.setAttribute(Constants.COLOR_ATTR, "#0033cc");
    }

    /**
     * sets graphical attributes of node to correspond to ManagedEntity settings
     *
     * @param n      the Node object
     * @param label  the primary label (name) of the node
     * @param label2 secondary label of the node (or null)
     * @param order  Order URI string
     * @param url    link url for the node (or null)
     */
    private void setupNode(Node n, String label, String label2, String order, String url, boolean manager) {
        n.setAttribute(Constants.LABEL_ATTR,
                       escapeRecordValues(label) + (null != label2 ? "\\n(" + escapeRecordValues(label2) + ")" : ""));
        if (label2 != null) {
            n.setAttribute(Constants.TOOLTIP_ATTR,
                           escapeRecordValues(label) + " <" + escapeRecordValues(label2) + ">");
        } else {
            n.setAttribute(Constants.TOOLTIP_ATTR, escapeRecordValues(label));
        }
        if (order.equalsIgnoreCase(GraphConstants.RES_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "ellipse");
        } else if (order.equalsIgnoreCase(GraphConstants.COM_ORDER)) {
            //n.setAttribute(Constants.SHAPE_ATTR, "box");
            n.setAttribute(Constants.SHAPE_ATTR, "Mrecord");
            String lbl = escapeRecordValues(label);
            n.setAttribute(Constants.LABEL_ATTR, lbl);
            n.setAttribute(Constants.COLOR_ATTR, "#0033cc");
        } else if (order.equalsIgnoreCase(GraphConstants.STA_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "parallelogram");
            n.setAttribute(Constants.COLOR_ATTR, "#cc0033");
        } else if (order.equalsIgnoreCase(GraphConstants.SET_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "box");
        } else if (order.equalsIgnoreCase(GraphConstants.ASM_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "octagon");
            n.setAttribute(Constants.COLOR_ATTR, "#33cc00");
        } else if (order.equalsIgnoreCase(GraphConstants.REF_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "ellipse");
            n.setAttribute(Constants.FONTNAME_ATTR, "ariali");
        } else if (order.equalsIgnoreCase(GraphConstants.NOD_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "house");
            n.setAttribute(Constants.COLOR_ATTR, "#cc3300");
        } else if (order.equalsIgnoreCase(GraphConstants.PAC_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "box");
            n.setAttribute(Constants.COLOR_ATTR, "#CF4800");
        } else if (order.equalsIgnoreCase(GraphConstants.DEP_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "hexagon");
            n.setAttribute(Constants.COLOR_ATTR, "#A37200");
        } else if (order.equalsIgnoreCase(GraphConstants.SVC_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "hexagon");
            n.setAttribute(Constants.COLOR_ATTR, "#A37200");
            n.setAttribute(Constants.FILLCOLOR_ATTR, "#F3F798"); //pale yellow
        } else if (order.equalsIgnoreCase(GraphConstants.MED_ORDER)) {
            n.setAttribute(Constants.SHAPE_ATTR, "hexagon");
            n.setAttribute(Constants.COLOR_ATTR, "#0033cc");
            n.setAttribute(Constants.FILLCOLOR_ATTR, "#C4D0F7"); //pale blue
        }
        if (manager) {
            n.setAttribute(Constants.COLOR_ATTR, "#0033cc");
        }
        if (url != null) {
            n.setAttribute(Constants.URL_ATTR, url);
        }
    }

    private void setupSelectedSettingNode(ManagedEntity me, Node n, String url) {
        String label = "{ " + escapeRecordValues(me.getName()) + " | " + escapeRecordValues(me.getSettingType())
                       + " | "
                       + escapeRecordValues(me.getSettingValue())
                       + " }";
        n.setAttribute(Constants.LABEL_ATTR, label);
        n.setAttribute(Constants.SHAPE_ATTR, "record");
        n.setAttribute(Constants.TOOLTIP_ATTR, escapeRecordValues("\"" + me.getName() + "\""));

        if (url != null) {
            n.setAttribute(Constants.URL_ATTR, url);
        }
    }

    /**
     * set node attributes.  Change color to blue.
     *
     * @param n the selected node
     */
    private void setupSelectedNode(Node n, String label, boolean internal) {

        n.setAttribute(Constants.COLOR_ATTR, "#000000");
        n.setAttribute(Constants.FILLCOLOR_ATTR, "#88FF88");
        //n.setAttribute(Constants.TOOLTIP_ATTR,(internal?"graph external: ":"internal graph: ")+escapeRecordValues(label));
    }

    /**
     * finds the known included elements for the query, then adds them as Nodes to the graph, and inserts them into the
     * hashtable 'found' keyed by the URI of the node.  This separate query is to include entities which are not
     * resources of any others and so wouldn't be discovered by the normal queries (including the selected entity if it
     * has no internal or external dependencies).
     *
     * @param graph     the Grappa graph for the Nodes
     * @param found     Hashtable to store Nodes created for entities
     * @param params    query parameters
     * @param selection URI of selected entity, or null
     */
    private void initEntities(Hashtable ents,
                              Subgraph graph,
                              Hashtable found,
                              GraphQueryParameters params,
                              String selection) {
        //get all entities to be shown
        
        //add them as nodes to the graph
        for (Enumeration e = ents.keys(); e.hasMoreElements();) {
            String k = (String) e.nextElement();
            ManagedEntity me = (ManagedEntity) ents.get(k);
            if(null==selection && GraphConstants.SET_ORDER.equals(me.getOrder())){
                continue;
            }
            Node a = new Node(graph, me.getURI());

            if (selection != null && MapUtil2.SET_ORDER.equals(me.getOrder())) {
                //draw settings as records with name, type, and value
                setupSelectedSettingNode(me, a, params.getLinkForKey(me.getURI(),me.getClassName()));
            } else{
                //set style and details for node
                setupNode(a,
                          me.getName(),
                          (selection != null ? me.getClassName() : null),
                          me.getOrder(),
                          params.getLinkForKey(me.getURI(), me.getClassName()), me.isManagesDeployments());
            }
            if (selection != null) {
                setupSelectedNode(a, me.getName(), params.isInternalView()); //change display of selected node

            }
            //cache created node
            found.put(me.getURI(), a);
        }
    }

    /**
     * generate the external view data
     */
    public GraphVizData generateExternalView(GraphQueryParameters params, GraphVizData original)
        throws GeneratorException {

        String selection = params.getMaprefUri();
        String scope = params.getScope();
        Hashtable ht = new Hashtable();
        Hashtable seenSettings = new Hashtable();
        boolean isSelection = (selection != null);
        MapUtil2 mutil = new MapUtil2(params);
        int counter = 0;
        
        //create and initialize graph
        Graph graph = initGraph();
        
        
        //find details about all nodes that correspond to selection + scope
        Hashtable entHt = mutil.getManagedEntities(selection, scope, params.getExcludeOptions());
        
        //initialize the nodes in the graph corresponding to these entities
        initEntities(entHt, graph, ht, params, selection);
        
        //get the settings and the resources for the entities
        //mutil.getSettings(entHt, selection, scope);
        //get the settings and the resources for the entities
        //mutil.getSettings(entHt, selection, scope);
        Collection get = new ArrayList(entHt.keySet());
        for (int i = 0; i < params.getProximity() && get.size() > 0; i++) {
            get = mutil.getResources(entHt, selection, scope, false, get, params.getExcludeOptions());
        }
        //mutil.getResources(entHt,selection, scope,false);
        
        ArrayList l = new ArrayList(entHt.keySet());
        java.util.Collections.sort(l);
        //add the settings and resources to the graph, where appropriate
        for (Iterator i = l.iterator(); i.hasNext();) {
            String k = (String) i.next();
            ManagedEntity me = (ManagedEntity) entHt.get(k);
            Node a = null;
            Node b = null;
            Edge e;
            Object o;
            o = ht.get(me.getURI());

            if (o != null) {
                a = (Node) o;
            } else {
                a = new Node(graph, me.getURI());
                //params.tempSet(GraphUtil.SELECTPARAM,me.getURI());
                setupNode(a,
                          me.getName(),
                          (isSelection ? me.getClassName() : null),
                          me.getOrder(),
                          params.getLinkForKey(me.getURI(), me.getClassName()), me.isManagesDeployments());
                ht.put(me.getURI(), a);

            }

            //add resources to graph
            for (Iterator it = me.getReferers(); it.hasNext();) {
                ManagedEntity res = (ManagedEntity) it.next();
                o = ht.get(res.getURI());
                if (o != null) {
                    b = (Node) o;
                } else {
                    b = new Node(graph, res.getURI());//"NODE_"+(counter++));
                    //params.tempSet(GraphUtil.SELECTPARAM,res.getURI());
                    setupNode(b,
                              res.getName(),
                              (isSelection ? res.getClassName() : null),
                              res.getOrder(),
                              params.getLinkForKey(res.getURI(), res.getClassName()),
                              res.isManagesDeployments());
                    ht.put(res.getURI(), b);
                }
                
                //create edge from a (entity) to b (resource)
                e = new Edge(graph, a, b);
                if(res.isManagesDeployments()){
                    setupManagerEdge(e);
                }

                //set direction for arrow to point back up the screen
                e.setAttribute(Constants.DIR_ATTR, "back");
            }
        }

        //print the graph to a String..then return Reader for the String
        return new GraphDataImpl(null, graph.toString(), null, null);
    }

    /**
     * escapes special characters, and cleans up weird whitespace chars for strings which will become part of "record"
     * shaped nodes
     *
     * @param input input string
     *
     * @return escaped string
     */
    private String escapeRecordValues(String input) {
        if (input == null) {
            return null;
        }
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '{':
                case '}':
                case '|':
                case '"':
                case '\'':
                    sb.append("\\" + c);
                    break;
                case '\n':
                case '\r':
                    sb.append("\\n");
                    break;
                case '\t':
                    sb.append(" ");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * create nodes for settings of a certain entity.
     */
    private void formatSettings(Node a, ManagedEntity me, Subgraph g, GraphQueryParameters params) {
        logger.debug("evaluating settings for " + me.getURI());
        int style = 1;
        switch (style) {
            case 0:
                {
                    //collate all settings into one record shape.
                    ArrayList v = new ArrayList();
                    Enumeration setEn = me.getSettingURIs();
                    if (!setEn.hasMoreElements()) {
                        return;
                    }
                    while (setEn.hasMoreElements()) {
                        String settingURI = (String) setEn.nextElement();
                        String settingName = me.getSettingName(settingURI);
                        String settingValue = me.getSettingValue(settingURI);
                        if (settingName == null || settingValue == null) {
                            continue;
                        }

                        logger.debug("setting: " + settingURI + " name:" + settingName + " value:" + settingValue);

                        //sanitize the output values
                        settingName = escapeRecordValues(settingName);
                        settingValue = escapeRecordValues(settingValue);

                        v.add(" { " + settingName + " | " + settingValue + " } ");


                    }
                    StringBuffer sb = new StringBuffer();
                    for (Iterator i = v.iterator(); i.hasNext();) {
                        sb.append((String) i.next());
                        if (i.hasNext()) {
                            sb.append(" | ");
                        }
                    }
                    //sb.append(" } ");
                    Node b = new Node(g, "settings:" + me.getURI());//unique-enough name
                    //params.tempSet(GraphUtil.SELECTPARAM,me.getURI());
                    b.setAttribute(Constants.SHAPE_ATTR, "record");
                    b.setAttribute(Constants.LABEL_ATTR, sb.toString());
                    //b.setAttribute(Constants.URL_ATTR, params.getLinkForKey(me.getURI()));
                    b.setAttribute(Constants.COLOR_ATTR, "#5555ff");
                    b.setAttribute(Constants.FONTCOLOR_ATTR, "#5555ff");
                    Edge e = new Edge(g, a, b);
                    formatSettingEdge(e);
                    break;
                }
            case 1:
            default:
                {
                    //each setting is put in its own record node
                    //all of them are put inside the cluster with the entity
                    //so they are all on the same row effectively

                    Subgraph sg = new Subgraph(g, "cluster_settings_" + me.getURI());
                    sg.setAttribute("pack", "1");
                    //attach each setting as a new node
                    for (Enumeration setEn = me.getSettingURIs(); setEn.hasMoreElements();) {
                        String settingURI = (String) setEn.nextElement();
                        String settingName = me.getSettingName(settingURI);
                        String settingValue = me.getSettingValue(settingURI);
                        String settingType = me.getSettingType(settingURI);
                        if (settingName == null || settingValue == null) {
                            continue;
                        }

                        logger.debug("setting: " + settingURI + " name:" + settingName + " value:" + settingValue);
                        Node b = new Node(sg, settingURI);//"NODE_"+(counter++));

                        //sanitize the output values
                        settingName = escapeRecordValues(settingName);
                        settingValue = escapeRecordValues(settingValue);
                        settingType = escapeRecordValues(settingType);

                        b.setAttribute(Constants.SHAPE_ATTR, Constants.RECORD_SHAPE);
                        b.setAttribute(Constants.LABEL_ATTR, "{ " + settingName + " | " + settingValue + " }");

                        b.setAttribute(Constants.URL_ATTR, params.getLinkForKey(settingURI, settingType));
                        b.setAttribute(Constants.TOOLTIP_ATTR, settingName + " <" + settingType + ">");
                        b.setAttribute(Constants.COLOR_ATTR, "#5555ff");
                        b.setAttribute(Constants.FONTCOLOR_ATTR, "#5555ff");
                        Edge e = new Edge(g, a, b);
                        formatSettingEdge(e);
//                    if(prev!=a)
//                        e.setAttribute(Constants.CONSTRAINT_ATTR,"true");
//                    prev=b;
                    }
                }
        }
    }

    /**
     * visual formatting for edges between an entity and its settings.
     */
    private void formatSettingEdge(Edge e) {
        e.setAttribute(Constants.COLOR_ATTR, "#5555ff");
        e.setAttribute(Constants.ARROWHEAD_ATTR, "none");//no arrowhead
        e.setAttribute(Constants.CONSTRAINT_ATTR, "false");//don't constrain layout with the node
        e.setAttribute(Constants.STYLE_ATTR, "invis");
        //e.setAttribute(Constants.WEIGHT_ATTR, "1");
        //settings.put(settingURI, b);
    }

    static class Stopwatch {
        Vector times;

        public Stopwatch() {
            times = new Vector();
        }

        public void start(String name) {
            times.removeAllElements();
            logger.debug("MARK STARTED: " + name);
            times.add(new Long(System.currentTimeMillis()));
        }

        public void mark(String name) {
            long time = System.currentTimeMillis();
            if (times.size() > 0) {
                long last = ((Long) times.lastElement()).longValue();
                logger.debug("MARK: " + name + ": " + (time - last) + "ms");
            } else {
                logger.debug("MARK START: " + name);
            }
            times.add(new Long(time));
        }
    }

    private Node addModuleCommand(Command c, Subgraph graph, Module m, Node parent, Map commands) {
        Node n = new Node(graph, parent == null ? "n0" + c.getName() : parent.getName() + "_" + c.getName());
        n.setAttribute(Node.LABEL_ATTR, c.getName());
        n.setAttribute(Node.STYLE_ATTR, "filled");
        if (CommandDesc.COMMAND_TYPE.equals(c.getCommandType())) {
            n.setAttribute(Node.SHAPE_ATTR, "Mrecord");
            n.setAttribute(Node.COLOR_ATTR, "#000000");
            n.setAttribute(Node.FILLCOLOR_ATTR, "#dddddd");
        } else if (CommandDesc.ANTCOMMAND_TYPE.equals(c.getCommandType())
                || CommandDesc.BSFCOMMAND_TYPE.equals(c.getCommandType())) {
            n.setAttribute(Node.SHAPE_ATTR, "Mrecord");
            n.setAttribute(Node.COLOR_ATTR, "#B57AA3");
            n.setAttribute(Node.FILLCOLOR_ATTR, "#E4C4E1");
            n.setAttribute(Node.STYLE_ATTR, "filled");
        } else if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(c.getCommandType())) {

            n.setAttribute(Node.SHAPE_ATTR, "Mrecord");
            //n.setAttribute("shapefile", "mbuilder/assets/images/icon-WorkflowCommand.png");
            n.setAttribute(Node.COLOR_ATTR, "#B55A00");
            n.setAttribute(Node.FILLCOLOR_ATTR, "#EABE6F");
            Set recurs = new HashSet();
            recurs.add(c.getName());
            addModuleWorkflowCommand(c, graph, m, n, null, "", commands, recurs, 0);
        } else if (CommandDesc.DISPATCHCOMMAND_TYPE.equals(c.getCommandType())) {

            n.setAttribute(Node.SHAPE_ATTR, "Mrecord");
            //n.setAttribute("shapefile", "mbuilder/assets/images/icon-WorkflowCommand.png");
            n.setAttribute(Node.COLOR_ATTR, "#B55A00");
            n.setAttribute(Node.FILLCOLOR_ATTR, "#EABE6F");
//            Set recurs = new HashSet();
//            recurs.add(c.getName());
//            addModuleWorkflowCommand(c, graph, m, n, null, "", commands, recurs, 0);
        }
        return n;
    }

    private Node addModuleWorkflowCommand(Command c,
                                          Subgraph graph,
                                          Module m,
                                          Node parent,
                                          String parentPort,
                                          String prefix,
                                          Map commands,
                                          Set recurs,
                                          int alt) {
        Node n = new Node(graph,
                          parent == null ? "n" + (alt + 1) + c.getName() : parent.getName() + "_n" + (alt + 1)
                                                                           + c.getName());
        n.setAttribute(Node.LABEL_ATTR, c.getName());

        n.setAttribute(Node.SHAPE_ATTR, "record");
        n.setAttribute(Node.COLOR_ATTR, "#B55A00");
        //n.setAttribute(Node.FONTNAME_ATTR, "courier");
        if (1 == 1) {
            StringBuffer sb = new StringBuffer();
            int num = 1;
            int foundcount=0;
            Iterator i = c.getWorkflowCommands().iterator();
            if (!i.hasNext()) {
                sb.append("(no commands)");
                n.setAttribute(Constants.LABEL_ATTR, sb.toString());
            } else {
                int llen = 0;
                while (i.hasNext()) {
                    String uri = (String) i.next();
                    Command c2 = (Command) commands.get(uri);
                    if (null == c2) {
                        logger.error("found a null command object for: " + c.getName());
                    } else {

                        sb.append(" <").append(num).append(">");
                        sb.append(prefix).append(num).append(". ").append(c2.getName());
                        if (recurs.contains(c2.getName())) {
                            sb.append("(*)");
                        }
                        if (i.hasNext()) {
                            sb.append(" |");
                        }
                        num++;
                        foundcount++;
                    }
                }
                n.setAttribute(Constants.LABEL_ATTR, sb.toString());
                num = 1;
                for (i = c.getWorkflowCommands().iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    Command c2 = (Command) commands.get(uri);
                    if (null != c2) {
                        if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(c2.getCommandType())
                            && !recurs.contains(c2.getName())) {
                            recurs.add(c2.getName());
                            Node newNode = addModuleWorkflowCommand(c2,
                                                                    graph,
                                                                    m,
                                                                    n,
                                                                    "" + num,
                                                                    prefix + num + ".",
                                                                    commands,
                                                                    recurs,
                                                                    alt + 1);

                        }
                        num++;
                    }
                }
            }
            if(0==foundcount){

                sb.append("(no commands)");
                n.setAttribute(Constants.LABEL_ATTR, sb.toString());
            }
            if (parent != null) {
                Edge e = new Edge(graph, parent, parentPort, n, "1");
                e.setAttribute(Node.COLOR_ATTR, "#B55A00");
            }
        }


        return n;
    }

    /**
     * build the graph of internal dependencies
     *
     * @param params the parameter data
     */
    public GraphVizData generateModuleView(GraphQueryParameters params, GraphVizData original)
        throws GeneratorException {
//create and initialize graph
        Subgraph graph = initGraph();
        Subgraph sgraph;
        if (Workbench.getPlugin("Modules") != null) {
            MbuilderPlugin plugin = MbuilderPlugin.get();
            try {
                ModuleMapStrategy map = plugin.getModuleMapStrategy(params.getFrameworkProject(), null);
                Module m = map.getModule(params.getModuleUri());

                if(params.isInternalView()){
                    sgraph = new Subgraph(graph, "cluster" + params.getModuleUri());
                    sgraph.setAttribute(Constants.COLOR_ATTR, "#eeeeee");
                    Revis mRev = m.getHeadRevision();
                    sgraph.setAttribute(Constants.LABEL_ATTR,
                                        "Module: " + m.getName() + " (v"
                                        + (null != mRev ? mRev.getRevisionNumber().toString() : "0")
                                        + ")");
                    graph.setAttribute("rankdir", "LR");
                    graph.setAttribute("ordering", "out");
                    sgraph.setAttribute(Constants.URL_ATTR, params.getLinkForModule(params.getModuleUri()));
                    HashMap commands = new HashMap();
                    for (Iterator i = m.getCommands().iterator(); i.hasNext();) {
                        Command c = (Command) i.next();
                        commands.put(c.getMaprefUri(), c);
                    }
                    for (Iterator i = m.getCommands().iterator(); i.hasNext();) {
                        Command c = (Command) i.next();
                        addModuleCommand(c, sgraph, m, null, commands);
                    }
                }else{

                    Node b = new Node(graph, params.getModuleUri());//"NODE_"+(counter++));
                    Revis mHeadRev = m.getHeadRevision();
                    setupModuleNode(b,
                                    m.getName(),
                                    params.getLinkForModule(params.getModuleUri()),
                                    null != mHeadRev ? mHeadRev.getRevisionNumber().toInt() : 0);
                    HashMap entities = new HashMap();

                    MapUtil2 mutil = new MapUtil2(params);
                    mutil.getModuleReferrers(entities, params.getModuleUri(), params.getExcludeOptions());
                    for (Iterator i = entities.keySet().iterator(); i.hasNext();) {
                        String uri = (String) i.next();
                        ManagedEntity me = (ManagedEntity) entities.get(uri);

                        Node a = new Node(graph, me.getURI());
                        setupNode(a,
                                  me.getName(),
                                  me.getClassName(),
                                  me.getOrder(),
                                  params.getLinkForKey(me.getURI(), me.getClassName()),
                                  me.isManagesDeployments());
                        Edge e = new Edge(graph, a, b);
                        setupModuleEdge(e);
                    }

                }
            } catch (DepoException e) {
                throw new GeneratorException("Error getting Module map: " + e.getMessage(), e);
            } catch (WorkbenchPluginException e) {
                throw new GeneratorException("Error getting Module map: " + e.getMessage(), e);
            } catch (MbuilderException e) {
                throw new GeneratorException("Error getting Module map: " + e.getMessage(), e);
            }
        }


        String gstring;
        gstring = graph.toString();
        //print the graph to a String..then return Reader for the String
        return new GraphDataImpl(null, gstring, null, null);
    }

    /**
     * build the graph of internal dependencies
     *
     * @param params the parameter data
     */
    public GraphVizData generateInternalView(GraphQueryParameters params, GraphVizData original)
        throws GeneratorException {
        Stopwatch t = new Stopwatch();
        String selection = params.getMaprefUri();
        String scope = params.getScope();
        Hashtable ht = new Hashtable();
        Hashtable seenSettings = new Hashtable();
        boolean isSelection = (selection != null);
        MapUtil2 mutil = new MapUtil2(params);
        int counter = 0;
        if (null != params.getModuleUri()) {
            //graph the module
            return generateModuleView(params, original);
        }
        
        //find details about all nodes that correspond to selection + scope
        t.start("calling getManagedEntities for selection: " + selection + ", scope: " + scope);
        Hashtable entHt = mutil.getManagedEntities(selection, scope, params.getExcludeOptions());
        t.mark("getManagedEntities returned");
        if (isSelection) {
            ManagedEntity me = (ManagedEntity) entHt.get(selection);
            if (MapUtil2.SET_ORDER.equals(me.getOrder())) {
                //settings have no resources, so display as if in external
                //dependency mode
                return generateExternalView(params, original);
            }
        }
        
        //create and initialize graph
        Subgraph graph = initGraph();
        Subgraph sgraph;
        if (isSelection) {
            sgraph = new Subgraph(graph, "cluster" + params.getMaprefUri());
            sgraph.setAttribute(Constants.COLOR_ATTR, "#eeeeee");
            sgraph.setAttribute(Constants.FILLCOLOR_ATTR, "#eeeeee");
            sgraph.setAttribute(Constants.STYLE_ATTR, "filled");
            //sgraph.setAttribute(Constants.LABEL_ATTR, "Entity "+params.getMaprefUri());
        } else {
            sgraph = graph;
        }

        Subgraph modulesSubgraph = null;

        //initialize the nodes in the graph corresponding to these entities
        t.start("calling initEntities");
        initEntities(entHt, sgraph, ht, params, selection);
        t.mark("initEntities returned");
        
        //get the resources for the entities
        Collection get = new ArrayList(entHt.keySet());
        Collection get2 = new ArrayList(get);

        logger.debug("generateInternalView(): size of get collection: " + get.size());
        for (int i = 0; i < params.getProximity() && get.size() > 0; i++) {
            t.start("calling getResources");
            get = mutil.getResources(entHt, selection, scope, true, get, params.getExcludeOptions());
            t.mark("getResources returned");
        }
        /**
         * Lookup the Refernce objects
         */
        Collection refs =null;
        if(!params.getExcludeOptions().contains(GraphConstants.OPTION_REFERENCE)){
            t.start("calling getReferences");
            refs = mutil.getReferences(entHt, selection, scope, true, get2);
            t.mark("getRefernces returned");
        }


        ArrayList l = new ArrayList(entHt.keySet());
        java.util.Collections.sort(l);
        //add the settings and resources to the graph, where appropriate
        for (Iterator i = l.iterator(); i.hasNext();) {
            String k = (String) i.next();
            ManagedEntity me = (ManagedEntity) entHt.get(k);
            Node a = null;
            Node b = null;
            Object o;
            o = ht.get(me.getURI());
            boolean isSelected = isSelection && me.getURI().equals(params.getMaprefUri());
            if (!isSelection) {
                if (GraphConstants.SET_ORDER.equals(me.getOrder())) {
                    continue;
                }
            }else if(!isSelected){
                if (me.isManagesDeployments() && params.getExcludeOptions().contains(GraphConstants.OPTION_MANAGEMENT)) {
                    continue;
                }
                String[] test = new String[]{GraphConstants.OPTION_ASSEMBLY,GraphConstants.OPTION_SETTING,GraphConstants.OPTION_STATISTIC,
                                             GraphConstants.OPTION_NODE,GraphConstants.OPTION_PACKAGE,GraphConstants.OPTION_DEPLOYMENT};
                boolean x=false;
                for(int j=0;j<test.length;j++){
                    if(test[j].equals(me.getOrder()) && params.getExcludeOptions().contains(test[j])){
                        if (GraphConstants.DEP_ORDER.equals(me.getOrder()) && me.isManagesDeployments()
                            && !params.getExcludeOptions().contains(GraphConstants.OPTION_MANAGEMENT)) {
                            continue;
                        }

                        x = true;
                        break;
                    }
                }
                if(x){
                    continue;
                }
            }

            logger.warn("will graph object, has order: " + me.getOrder());
            if (o != null) {
                a = (Node) o;
            } else {
                a = new Node(isSelected ? sgraph : graph, me.getURI());
                //params.tempSet(GraphUtil.SELECTPARAM,me.getURI());
                setupNode(a,
                          me.getName(),
                          me.getClassName(),
                          me.getOrder(),
                          params.getLinkForKey(me.getURI(), me.getClassName()),
                          me.isManagesDeployments());
                ht.put(me.getURI(), a);

            }
            //HashMap settings = new HashMap();
            //add settings to graph
            //only if there is a selected entity, or if set to always show
            if (showAllSettings || isSelected) {
                formatSettings(a, me, isSelected ? sgraph : graph, params);
            }
            
            //add resources to graph
            for (Iterator it = me.getResources(); it.hasNext();) {
                ManagedEntity res = (ManagedEntity) it.next();
                if (!isSelection) {
                    if (GraphConstants.SET_ORDER.equals(res.getOrder())) {
                        continue;
                    }
                }
                if (res.isManagesDeployments() && params.getExcludeOptions().contains(GraphConstants.OPTION_MANAGEMENT)) {
                    continue;
                }
                logger.warn("will graph resource, has order: " + res.getOrder());
                o = ht.get(res.getURI());
                if (o != null) {
                    b = (Node) o;
                } else {
                    b = new Node(graph, res.getURI());//"NODE_"+(counter++));
                    //params.tempSet(GraphUtil.SELECTPARAM,res.getURI());
                    setupNode(b,
                              res.getName(),
                              res.getClassName(),
                              res.getOrder(),
                              params.getLinkForKey(res.getURI(), res.getClassName()), res.isManagesDeployments());
                    ht.put(res.getURI(), b);
                }
                
                //create edge from a (entity) to b (resource)
                Edge e = new Edge(graph, a, b);
                if(!params.getExcludeOptions().contains(GraphConstants.OPTION_TAG)){
                    String label = "";
                    for (Iterator j = me.getResourceTags().iterator(); j.hasNext();) {
                        String tag = (String) j.next();
                        if(res.getReferrerTags().contains(tag)){
                            if(label.length()>0){
                                label += ", ";
                            }
                            label += tag;
                        }
                    }
                    if (label.length() > 0)
                        e.setAttribute(Constants.LABEL_ATTR, label);
                }
                if(me.isManagesDeployments()){
                    setupManagerEdge(e);
                }
            }
            if (me.getControllerModuleName() != null && !params.getExcludeOptions().contains(GraphConstants.OPTION_MODULE)) {
                o = ht.get(me.getControllerModuleUri());
                if (o != null) {
                    b = (Node) o;
                } else {
                    if (false && null == modulesSubgraph) {
                        modulesSubgraph = new Subgraph(graph, "clusterModules");
                        modulesSubgraph.setAttribute(Constants.COLOR_ATTR, "#dddddd");
                        modulesSubgraph.setAttribute(Constants.LABEL_ATTR, "Modules");

                    }
                    b = new Node(graph, me.getControllerModuleUri());//"NODE_"+(counter++));
                    //params.tempSet(GraphUtil.SELECTPARAM,res.getURI());
                    setupModuleNode(b,
                                    me.getControllerModuleName(),
                                    params.getLinkForModule(me.getControllerModuleUri()),
                                    me.getControllerModuleVersion());
                    ht.put(me.getControllerModuleUri(), b);
                }

                //create edge from a (entity) to b (resource)
                Edge tempEdge = new Edge(graph, a, b);
                setupModuleEdge(tempEdge);
            }

            if (!params.getExcludeOptions().contains(GraphConstants.OPTION_REFERENCE)) {
                // add references to graph
                for (Iterator iter = me.getReferences(); iter.hasNext();) {
                    final ManagedEntity res = (ManagedEntity) iter.next();
                    if (!isSelection) {
                        if (GraphConstants.SET_ORDER.equals(res.getOrder())) {
                            continue;
                        }
                    }
                    logger.warn("will graph reference, has order: " + res.getOrder());
                    o = ht.get(res.getURI());
                    if (o != null) {
                        b = (Node) o;
                    } else {
                        b = new Node(graph, res.getURI());
                        setupNode(b,
                                  res.getName(),
                                  res.getClassName(),
                                  res.getOrder(),
                                  null, false);
                        ht.put(res.getURI(), b);
                    }
                    new Edge(graph, a, b);
                }
            }
        }
        String gstring;
        gstring = graph.toString();
        //print the graph to a String..then return Reader for the String
        return new GraphDataImpl(null, gstring, null, null);
    }


    /**
     * Getter for property baseURL.
     *
     * @return Value of property baseURL.
     */
    public String getBaseURL() {
        return this.baseURL;
    }

    /**
     * Setter for property baseURL.
     *
     * @param baseURL New value of property baseURL.
     */
    public void setBaseURL(String baseURL) {
        this.baseURL = baseURL;
    }

    /**
     * Getter for property fontPath.
     *
     * @return Value of property fontPath.
     */
    public String getFontPath() {
        return this.fontPath;
    }

    /**
     * Setter for property fontPath.
     *
     * @param fontPath New value of property fontPath.
     */
    public void setFontPath(String fontPath) {
        this.fontPath = fontPath;
    }


}
