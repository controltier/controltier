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
 * Stopwatch.java
 *
 * Created on May 7, 2004, 6:46 PM
 * $Id: Stopwatch.java 7989 2008-03-26 23:30:52Z gschueler $
 */

package org.opendepo.utils;

import org.apache.log4j.Logger;
import java.util.Vector;
/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 7989 $
 */
public class Stopwatch {
    Logger logger;
    /** Creates a new instance of Stopwatch */
    public Stopwatch(Logger logger){
        times = new Vector();
        this.logger=logger;
    }
    Vector times;
    public void start(String name){
        times.removeAllElements();
        logger.debug("MARK STARTED: "+name);
        times.add(new Long(System.currentTimeMillis()));
    }
    public void start(){
        times.removeAllElements();
        times.add(new Long(System.currentTimeMillis()));
    }
    public void mark(String name){
        long time = System.currentTimeMillis();
        if(times.size()>0){
            long last = ((Long)times.lastElement()).longValue();
            logger.debug("MARK: "+name+": "+(time-last)+"ms");
        }else{
            logger.debug("MARK START: "+name);
        }
        times.add(new Long(time));
    }
}
