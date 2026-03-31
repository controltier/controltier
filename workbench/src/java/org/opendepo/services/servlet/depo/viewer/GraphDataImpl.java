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
 * $Id: GraphDataImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.servlet.depo.viewer;

import java.io.OutputStream;

/**
 * Simple immutable GraphData implementation.
 * 
 * @see {@link GraphData}
 * @author greg
 */
class GraphDataImpl implements GraphData, CMAPGraphData, ImageGraphData, GraphVizData {
    String cmap;
    String dot;
    OutputStream imageOutputStream;
    Object gData;
    byte[] imgData;
    
    public static CMAPGraphData CMAPGraphDataFromGraphData(GraphData gd, String cmap){
        OutputStream os=null;
        byte[] id =null;
        if(gd instanceof ImageGraphData){
            os = ((ImageGraphData)gd).getImageOutputStream();
            id = ((ImageGraphData)gd).getImageData();
        }
        return (CMAPGraphData) new GraphDataImpl(cmap,gd.getData(),os,id);
    }
    
    
    public static ImageGraphData ImageGraphDataFromGraphData(GraphData gd, byte[] data, OutputStream os){
        String cmap=null;
        if(gd instanceof CMAPGraphData){
            cmap = ((CMAPGraphData)gd).getCMAP();
        }
        return (ImageGraphData) new GraphDataImpl(cmap,gd.getData(),os,data);
    }
    
    /**
     * Create new immutable instance.
     * @param cmap CMAP data
     * @param data data for GraphData interface.  If this is a String, it will 
     * be used as the "dot" data for the GraphVizData interface.
     *
     * @param imgData image data for ImageGraphData interface
     */
    public GraphDataImpl(String cmap, Object data, OutputStream imageOutputStream,byte[] imgData) {
        this.gData=data;
        this.cmap=cmap;
        if(gData instanceof String)
            this.dot=(String)gData;
        this.imageOutputStream=imageOutputStream;
        this.imgData=imgData;
    }
    
    /**
     * Create new immutable instance.
     * @param cmap CMAP data
     * @param dot "dot" data.  Will be used as the generic data object in the 
     * GraphData interface.
     * @param imgData image data for ImageGraphData interface
     */
    public GraphDataImpl(String cmap, String dot, OutputStream imageOutputStream,byte[] data) {
        this.cmap=cmap;
        this.gData=dot;
        this.dot=dot;
        this.imageOutputStream=imageOutputStream;
        this.imgData=data;
    }
    /* (non-Javadoc)
     * @see org.opendepo.services.servlet.depo.viewer.GraphData#getCMAP()
     */
    public String getCMAP() {
        return cmap;
    }

    public Object getData(){
        return gData;
    }
    /* (non-Javadoc)
     * @see org.opendepo.services.servlet.depo.viewer.GraphVizData#getDot()
     */
    public String getDot() {
        return dot;
    }
    /* (non-Javadoc)
     * @see org.opendepo.services.servlet.depo.viewer.GraphData#getImageOutputStream()
     */
    public OutputStream getImageOutputStream() {
        return imageOutputStream;
    }
    
    public byte[] getImageData() {
        return imgData;
    }
    
    
}
