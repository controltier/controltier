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
 * Created on October 3, 2003, 9:57 AM
 * $Id: Stopwatch.java 7989 2008-03-26 23:30:52Z gschueler $
 */

package org.opendepo.entity;

import java.util.Vector;
import org.apache.log4j.Logger;

/**
 * @author greg
 */
public class Stopwatch {

    Vector times;
    Vector notes;
    Logger logger;
    String prefix;
    boolean delayed=true;
    public Stopwatch(){
        this(true);
    }
    public Stopwatch(boolean delayed){
        this(Logger.getLogger(Stopwatch.class),delayed,null);
    }
    public Stopwatch(Logger logger, boolean delayed){
        this(logger,delayed,null);
    }
    public Stopwatch(Logger logger, boolean delayed, String prefix){
        times = new Vector();
        notes = new Vector();
        this.logger=logger;
        this.delayed=delayed;
        if(prefix==null)
            this.prefix="MARK: ";
        else
            this.prefix="MARK "+prefix+": ";
    }
    public void start(String name){
        times.removeAllElements();
        notes.removeAllElements();
        if(!delayed)
            logger.debug("START "+prefix+name);
        times.add(new Long(System.currentTimeMillis()));
        notes.add(name);
    }
    public void mark(){
        mark(null);
    }
    public void mark(String name){
        if(times.size()<=0){
            start(name);
            return;
        }
        if(name==null)
            name="";
        long time = System.currentTimeMillis();
        if(!delayed){
            long last = ((Long)times.lastElement()).longValue();
            logger.debug(prefix+name+": "+(time-last)+"ms");
        }
        times.add(new Long(time));
        notes.add(name);
    }
    public void report(){
        long last=0;
        for(int i=0;i<times.size();i++){
            long time = ((Long)times.elementAt(i)).longValue();
            String note = (String)notes.elementAt(i);
            if(i==0){
                last = time;
                logger.debug("START "+prefix+note);
            }else{
                logger.debug(prefix+note+": "+(time-last)+"ms");
            }
        }
    }
}
