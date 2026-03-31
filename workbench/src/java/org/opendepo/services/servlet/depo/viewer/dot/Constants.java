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
 * Constants.java
 *
 * Created on October 30, 2002, 11:49 AM
 */

//package org.opendepo.services.viewer.dot;
package org.opendepo.services.servlet.depo.viewer.dot;



/** $Id: Constants.java 5688 2006-01-14 20:00:28Z connary_scott $
 * (almost) drop-in replacement for att.grappa.GrappaConstants.  Some common constants defined here.
 * @author greg
 */
public interface Constants {
    public static final String SHAPE_ATTR="shape";
    public static final String LABEL_ATTR="label";
    public static final String FONTSIZE_ATTR="fontsize";
    public static final String COLOR_ATTR="color";
    public static final String CONSTRAINT_ATTR="constraint";
    public static final String ARROWHEAD_ATTR="arrowhead";
    public static final String DIR_ATTR="dir";
    public static final String BACKGROUND_ATTR="background";
    public static final String BBOX_ATTR = "bb";
    public static final String CLUSTERRANK_ATTR = "clusterrank";
    public static final String CUSTOM_ATTR = "custom";
    public static final String DISTORTION_ATTR = "distortion";
    public static final String FILLCOLOR_ATTR = "fillcolor";
    public static final String FONTCOLOR_ATTR = "fontcolor";
    public static final String FONTNAME_ATTR = "fontname";
    public static final String FONTPATH_ATTR = "fontpath";
    public static final String FONTSTYLE_ATTR = "fontstyle";
    public static final String HEIGHT_ATTR = "height";
    public static final String IMAGE_ATTR = "image";
    public static final String LP_ATTR = "lp";
    public static final String MARGIN_ATTR = "margin";
    public static final String MCLIMIT_ATTR = "mclimit";
    public static final String MINBOX_ATTR = "minbox";
    public static final String MINLEN_ATTR = "minlen";
    public static final String MINSIZE_ATTR = "minsize";
    public static final String NODESEP_ATTR = "nodesep";
    public static final String ORIENTATION_ATTR = "orientation";
    public static final String PATCH_ATTR = "patch";
    public static final String PERIPHERIES_ATTR = "peripheries";
    public static final String POS_ATTR = "pos";
    public static final String PRINTLIST_ATTR = "printlist";
    public static final String RANKDIR_ATTR = "rankdir";
    public static final String RANKSEP_ATTR = "ranksep";
    public static final String RECTS_ATTR = "rects";
    public static final String ROTATION_ATTR = "rotation";
    public static final String SIDES_ATTR = "sides";
    public static final String SIZE_ATTR = "size";
    public static final String STYLE_ATTR = "style";
    public static final String SKEW_ATTR = "skew";
    public static final String TAG_ATTR = "tag";
    public static final String TIP_ATTR = "tip";
    public static final String TOOLTIP_ATTR = "tooltip";
    public static final String URL_ATTR = "URL";
    public static final String WEIGHT_ATTR = "weight";
    public static final String WIDTH_ATTR = "width";

    
    /* shapes */
    public static final String RECORD_SHAPE="record";
    public static final String ELLIPSE_SHAPE="ellipse";
}
