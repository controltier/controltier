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
 * AppendingComparator.java
 *
 * Created on May 3, 2004, 2:00 PM
 * $Id: AppendingComparator.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.utils;
import java.util.Comparator;

/**
 * A Comparator implementation which appends two other Comparators into one.
 * If the first comparator compares two objects as not equal, then that result
 * is returned, otherwise the result of the second comparator is returned.
 * This can be used to compose Comparators together which provides for sorting
 * on multiple properties.
 * <br/>
 * For example, to sort objects by two properties, X and Y, where X is the primary
 * sorting property, you could do it this way:
 * <pre><code>
 *  Comparator x = new CompareXComparator();
 *  Comparator y = new CompareYComparator();
 *
 *  //This Comparator sorts by X, then Y
 *  Comparator myComposedComparator = new AppendingComparator(x,y);
 *
 *  //This other Comparator first sorts by Z, then X, then Y
 *  Comparator anotherComparator = new AppendingComparatory(new CompareZComparator(), myComposedComparator);
 * </code></pre>
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class AppendingComparator implements Comparator{
    Comparator first;
    Comparator second;
    /** Creates a new instance of AppendingComparator 
     * @param c1 the first comparator (most important)
     * @param c2 the secondary comparator
     */
    public AppendingComparator(Comparator c1, Comparator c2) {
        first=c1;
        second=c2;
    }
    
    
    public int compare(Object a, Object b){
        int x = first.compare(a,b);
        if(x!=0)
            return x;
        return second.compare(a,b);
    }
}
