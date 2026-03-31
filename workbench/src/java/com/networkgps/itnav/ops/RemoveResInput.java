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
 * NodeCreateInput.java
 * 
 * User: greg
 * Created: Oct 13, 2005 1:08:08 PM
 * $Id: RemoveResInput.java 8007 2008-03-29 01:06:19Z gschueler $
 */
package com.networkgps.itnav.ops;


import java.util.Collection;
import java.util.ArrayList;


/**
 * RemoveResInput uses the first selectedMaprefUri and first chosenMaprefUri, and
 * prepares the opsForm for a form removing the chosenMaprefUri as a resource from
 * the selectedMaprefUri.  This may involve indirect relationships and not affect the
 * selectedMaprefUri at all.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8007 $
 */
public class RemoveResInput extends Bean{
    public Object go() throws Exception {
        validProject();
        validSelectedMaprefUris();
        validChosenMaprefUris();
        String mapref = getSelectedMaprefUris()[0];
        String chosen = getChosenMaprefUris()[0];

        Access a = new Access(getProject());
        Collection intermediates = a.findIntermediateResources(mapref, chosen);
        ArrayList al = new ArrayList(intermediates);
        setSelectedMaprefUris((String[]) al.toArray(new String[al.size()]));

        String character = a.fillSelectedMaprefUris(this);
        a.fillChosenMaprefUris(this);


        addToRequest("opsForm", this);
        return null;
    }
}
