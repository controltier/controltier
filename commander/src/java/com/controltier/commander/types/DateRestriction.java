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
 * DateRestriction.java
 * 
 * User: greg
 * Created: Jun 14, 2005 1:35:13 PM
 * $Id: DateRestriction.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;
import org.opendepo.utils.Format;

import java.util.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;


/**
 * DateRestriction is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class DateRestriction extends BaseRestriction {
    private long milliseconds=-1;
    private String dateString;
    private boolean negate;
    private boolean lessthan;
    private boolean greaterthan;
    private Date date;
    private String dateformat;

    public long getMilliseconds() {
        return milliseconds;
    }

    public void setMilliseconds(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    public boolean isNegate() {
        return negate;
    }

    public void setNegate(boolean negate) {
        this.negate = negate;
    }

    public boolean isLessthan() {
        return lessthan;
    }

    public void setLessthan(boolean lessthan) {
        this.lessthan = lessthan;
    }

    public boolean isGreaterthan() {
        return greaterthan;
    }

    public void setGreaterthan(boolean greaterthan) {
        this.greaterthan = greaterthan;
    }

    public void validate() throws CtlException {
        super.validate();
        if(null==dateformat){
            dateformat = Format.stampFormatString;
        }
        if ((null == dateString || "".equals(dateString.trim()))&&milliseconds<0) {
            throw new CtlException("DateRestriction: dateString or milliseconds required");
        }else if(milliseconds>0){
            date = new Date(milliseconds);
        }else{
            try {
                date = new SimpleDateFormat(dateformat).parse(getDateString());
            } catch (ParseException e) {
                throw new CtlException(
                    "DateRestriction: dateString does not match format string: " + dateformat);
            }
        }
        if(isGreaterthan()&&isLessthan()){
            throw new CtlException("DateRestriction: only one of greaterthan and lessthan can be true");
        }
    }

    public String getDateString() {
        return dateString;
    }

    public void setDateString(String dateString) {
        this.dateString = dateString;
    }

    public Date getDate() {
        return date;
    }

    public String getDateformat() {
        return dateformat;
    }

    public void setDateformat(String dateformat) {
        this.dateformat = dateformat;
    }
}
