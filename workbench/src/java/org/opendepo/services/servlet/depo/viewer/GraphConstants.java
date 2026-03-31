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
 * GraphConstants.java
 *
 * Created on September 18, 2003, 12:07 PM
 * $Id: GraphConstants.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.services.servlet.depo.viewer;

import org.opendepo.depo.map.vocabulary.Types;

/**
 * Constants holder class
 * @author greg
 */
public final class GraphConstants {
    
    public static final int NO_SCOPE=0;
    public static final int RES_SCOPE=1;
    public static final int ASM_SCOPE=2;
    public static final int COM_SCOPE=3;
    public static final int SET_SCOPE=4;
    public static final int STA_SCOPE=5;
    public static final int NOD_SCOPE=5;
    public static final String SET_ORDER = Types.Setting.getLocalName();
    public static final String COM_ORDER = Types.Command.getLocalName();
    public static final String STA_ORDER = Types.Statistic.getLocalName();
    public static final String ASM_ORDER = Types.Assembly.getLocalName();
    public static final String RES_ORDER = Types.Resource.getLocalName();
    public static final String NOD_ORDER = Types.Node.getLocalName();
    public static final String PAC_ORDER = Types.Package.getLocalName();
    public static final String DEP_ORDER = Types.Deployment.getLocalName();
    public static final String REF_ORDER = Types.Reference.getLocalName();
    public static final String SVC_ORDER = Types.Service.getLocalName();
    public static final String MED_ORDER = Types.Mediator.getLocalName();
    public static final String OPTION_ASSEMBLY = Types.Assembly.getLocalName();
    public static final String OPTION_SETTING = Types.Setting.getLocalName();
    public static final String OPTION_STATISTIC = Types.Statistic.getLocalName();
    public static final String OPTION_NODE = Types.Node.getLocalName();
    public static final String OPTION_PACKAGE = Types.Package.getLocalName();
    public static final String OPTION_DEPLOYMENT = Types.Deployment.getLocalName();
    public static final String OPTION_MODULE = "Module";
    public static final String OPTION_REFERENCE = Types.Reference.getLocalName();
    public static final String OPTION_MANAGEMENT = "Management";
    public static final String OPTION_TAG = "Tag";
    public static final String[] OPTIONS=new String[]{
        OPTION_ASSEMBLY,
        OPTION_SETTING,
        OPTION_STATISTIC,
        OPTION_NODE,
        OPTION_PACKAGE,
        OPTION_DEPLOYMENT,
        OPTION_MODULE,
        OPTION_REFERENCE,
        OPTION_MANAGEMENT,
        OPTION_TAG

    };

    //public static String ONTOLOGY=DepoConstants.DEPONT_URI+"#";
    //public static String DEPONT_URI=DepoConstants.DEPONT_URI;
    //static String MAPREPO = DepoConstants.XMLDB_URI + "/maps/";
    
    public static final String ORDER_RES_URI=Types.Resource.getURI();
    public static final String ORDER_ASM_URI=Types.Assembly.getURI();
    public static final String ORDER_COM_URI=Types.Command.getURI();
    public static final String ORDER_SET_URI=Types.Setting.getURI();
    public static final String ORDER_STA_URI=Types.Statistic.getURI();
    //public static final String ORDER_TAS_URI=Types.Tas.getURI();
    public static final String ORDER_NOD_URI=Types.Node.getURI();
    public static final String ORDER_PAC_URI=Types.Package.getURI();
    public static final String ORDER_DEP_URI=Types.Deployment.getURI();



    /** Creates a new instance of GraphConstants */
    private  GraphConstants() {
    }
    
}
