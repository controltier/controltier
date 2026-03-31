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
 * DeltaType.java
 *
 * Created on February 11, 2004, 5:22 PM
 * $Id: DeltaType.java 8007 2008-03-29 01:06:19Z gschueler $
 */

package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.ResourceFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


/**
 * Enum of possible revision-type values for stored Revision resources.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8007 $
 */
public final class DeltaType {
    private String type;
    private Literal literal;
    private static Map staticInstances = Collections.synchronizedMap(new HashMap());
    /**
     * "modify" revision-type
     */
    public static final DeltaType MODIFY = new DeltaType("modify");
    /**
     * "create" revision-type
     */
    public static final DeltaType CREATE = new DeltaType("create");
    /**
     * "delete" revision-type
     */
    public static final DeltaType DELETE = new DeltaType("delete");
    /**
     * "lock" revision-type
     */
    public static final DeltaType LOCK = new DeltaType("lock");
    /**
     * "unlock" revision-type
     */
    public static final DeltaType UNLOCK = new DeltaType("unlock");

    /**
     * Creates a new instance of DeltaType
     */
    private DeltaType(String type) {
        this.type = type;
        this.literal = ResourceFactory.createPlainLiteral(type);
        staticInstances.put(type, this);
    }

    /**
     * return the string value of this type
     */
    public String toString() {
        return type;
    }

    /**
     * return a Literal representing this type
     */
    public Literal literal() {
        return literal;
    }

    public static DeltaType forString(String type) {
        return (DeltaType) staticInstances.get(type);
    }

    public boolean equals(Object o) {
        return o instanceof DeltaType && o == this;
    }

    public int hashCode() {
        int x = 47;
        x = x * 37 + type.hashCode();
        return x;
    }

    public boolean isLock() {
        return this == LOCK;
    }
}
