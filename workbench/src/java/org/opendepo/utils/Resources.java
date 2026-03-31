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
* Resources.java
* 
* User: greg
* Created: Jan 22, 2007 6:19:14 PM
* $Id: Resources.java 6780 2007-01-23 21:33:19Z gschueler $
*/
package org.opendepo.utils;

import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.ResourceFactory;


/**
 * Resources provides utility code for working with Jena resources.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6780 $
 */
public class Resources {
    /**
     * A Mapper that maps {@link com.hp.hpl.jena.rdf.model.Resource} objects to their URIs.
     */
    public static final Mapper toURIMapper = new Mapper(){

        public Object map(Object a) {
            return ((Resource) a).getURI();
        }
    };

    /**
     * A Mapper that maps URI strings to {@link com.hp.hpl.jena.rdf.model.Resource} objects.
     */
    public static final Mapper uriToResourceMapper = new Mapper(){

        public Object map(Object a) {
            return ResourceFactory.createResource((String) a);
        }
    };
}
