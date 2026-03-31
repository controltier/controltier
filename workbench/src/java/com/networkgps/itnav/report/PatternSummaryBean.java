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
 * PatternSummaryBean.java
 * 
 * User: greg
 * Created: Jul 8, 2005 2:18:35 PM
 * $Id: PatternSummaryBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package com.networkgps.itnav.report;


import org.opendepo.depo.map.Pattern;

import java.util.*;


/**
 * PatternSummaryBean is a bean to contain summary information about a pattern
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class PatternSummaryBean {
    /** the pattern */
    private Pattern pattern;
    /** the activity for the pattern */
    private Collection patternActivity;

    public Pattern getPattern() {
        return pattern;
    }

    public void setPattern(Pattern pattern) {
        this.pattern = pattern;
    }

    public Collection getPatternActivity() {
        return patternActivity;
    }

    public void setPatternActivity(Collection patternActivity) {
        this.patternActivity = patternActivity;
    }
}
