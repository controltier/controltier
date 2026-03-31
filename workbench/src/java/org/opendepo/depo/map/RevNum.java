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
 * RevNum.java
 *
 * Created on January 29, 2004, 4:23 PM
 * $Id: RevNum.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import java.util.HashMap;


/**
 * Encapsulate revision number logic.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class RevNum {

    private static final RevNum FIRST_REVNUM = forInt(1);

    private static HashMap nums = null;

    int serial;

    /**
     * Creates a new instance of RevNum
     */
    private RevNum(int serial) {
        this.serial = serial;
    }

    /**
     * get RevNum for a certain serial number
     */
    public static synchronized RevNum forInt(int serial) {
        if (null == nums) {
            nums = new HashMap();
        }
        if (null == nums.get(new Integer(serial))) {
            RevNum num = new RevNum(serial);
            nums.put(new Integer(serial), num);
            return num;
        } else {
            return (RevNum) nums.get(new Integer(serial));
        }
    }

    /**
     * get the first revision number for a new version history
     */
    public static RevNum first() {
        return FIRST_REVNUM;
    }

    /**
     * return the next revision number
     */
    public RevNum nextRevNum() {
        return RevNum.forInt(serial + 1);
    }

    /**
     * Return the previous revision number
     */
    public RevNum prevRevNum() {
        if (this == FIRST_REVNUM) {
            return null;
        } else {
            return RevNum.forInt(serial - 1);
        }
    }

    /**
     * Return the integer representation
     */
    public int toInt() {
        return serial;
    }

    public String toString() {
        return "" + serial;
    }

    public com.hp.hpl.jena.rdf.model.Literal toLiteral(com.hp.hpl.jena.rdf.model.Model model) {
        return model.createTypedLiteral(new Integer(toInt()));
    }


    public boolean equals(Object o) {
        return o instanceof RevNum && ((RevNum) o).toInt() == serial;
    }

    public int hashCode() {
        int x = 11;
        x = x * 37 + serial;
        return x;
    }
}
