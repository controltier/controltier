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
* SingletonTypes.java
* 
* User: greg
* Created: Jan 17, 2007 5:47:52 PM
* $Id: SingletonTypes.java 6763 2007-01-19 01:59:44Z gschueler $
*/
package com.controltier.commander.types;

import java.util.ArrayList;


/**
 * SingletonTypes is a type which contains a list of {@link com.controltier.commander.types.TypeReference} objects. This
 * type is used by {@link com.controltier.commander.tasks.type.SetTypeConstraint}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6763 $
 * @ant.type name="singletontypes"
 */
public class SingletonTypes {
    private ArrayList types;

    public SingletonTypes() {
        types = new ArrayList();
    }

    public TypeReference createTypeReference() {
        TypeReference tr = new TypeReference();
        types.add(tr);
        return tr;
    }


    public ArrayList getTypes() {
        return types;
    }

    public void setTypes(ArrayList types) {
        this.types = types;
    }
}
