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

//
// $Id: ContextPathNode.java 9673 2010-01-10 18:09:08Z ahonor $
//

package org.opendepo.services.context;

import org.dom4j.Node;
import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.DocumentException;

import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.DepoException;

/**
* ContextPathNode ...
 *
 *
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 @ @since         JDK1.4
 */
public class ContextPathNode {

    public ContextPathNode(ContextPath cp) {
        this( cp.lookupTargetClassName(),
              cp.lookupConstraintInstanceName(),
              cp.getDirectionConstraint(),
              cp.getProximityConstraint() );
    }

    public ContextPathNode(String resourceType,
                           String resourceName,
                           String directionConstraint,
                           int proximityConstraint) {
        setResourceType( resourceType );
        setResourceName( resourceName );
        setDirectionConstraint( directionConstraint );
        setProximityConstraint(  proximityConstraint );
    }
    
    private String resourceType = null;
    public String getResourceType() {return this.resourceType;}
    public void setResourceType(String clsName) {this.resourceType = clsName;}

    private String resourceName = null;
    public String getResourceName() {return this.resourceName;}
    public void setResourceName(String name) {this.resourceName = name;}

    private String directionConstraint = null;
    public String getDirectionConstraint() {return this.directionConstraint;}
    public void setDirectionConstraint(String direction) {this.directionConstraint = direction;}

    private int proximityConstraint;
    public int getProximityConstraint() {return this.proximityConstraint;}
    public void setProximityConstraint(int proximity) {this.proximityConstraint = proximity;}
    
    

    /*
     * writeElement
     */
    public void writeElement(Element element) throws DepoException {
        Element constraintsElement = element.addElement( "constraints" );
        Element entityConstraint = constraintsElement.addElement( "entity-constraint" );
        if ( null != getResourceType() )
            entityConstraint.addAttribute( "class", getResourceType() );
        if ( null != getResourceName() )
            entityConstraint.addAttribute( "name", getResourceName() );
        Element proxEl = constraintsElement.addElement( "proximity-constraint" );
        if ( getProximityConstraint() >0)
            proxEl.addText(Integer.toString(getProximityConstraint()));
        if ( null != getDirectionConstraint() )
            constraintsElement.addElement( "direction-constraint" ).addText( getDirectionConstraint() );
        
    }

    /*
     * parseElement
     */
    public void parseElement(Element constraintsElement) throws DepoException {
        Node rnode = constraintsElement.selectSingleNode( "entity-constraint" );
        setResourceType( rnode.valueOf( "@class" ) );
        setResourceName( rnode.valueOf( "@name" ) );

        setProximityConstraint(Integer.parseInt(constraintsElement.valueOf("proximity-constraint")));
        setDirectionConstraint( constraintsElement.valueOf( "direction-constraint" ) );
    }
        
}    