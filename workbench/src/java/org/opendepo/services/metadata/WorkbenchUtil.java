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
* WorkbenchUtil.java
* 
* User: greg
* Created: Mar 12, 2007 1:17:06 PM
* $Id: WorkbenchUtil.java 9591 2009-12-17 19:49:16Z gschueler $
*/
package org.opendepo.services.metadata;

import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RSIterator;
import com.hp.hpl.jena.rdf.model.ReifiedStatement;
import com.hp.hpl.jena.rdf.model.ResIterator;

import java.util.*;


/**
 * WorkbenchUtil is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9591 $
 */
public class WorkbenchUtil {

    /**
     * Remove from the model all reified statements that are unreferenced.
     *
     * @param source the model to modify
     *
     * @return the number of reified statements removed.
     */
    public static int removeUnreferencedReifiedStatements(Model source) {
        //iterate through all reified statements, and remove any that are not referenced
        ArrayList toRemoveRS = new ArrayList();
        int count = 0;
        for (RSIterator rsi = source.listReifiedStatements(); rsi.hasNext();) {
            ReifiedStatement rs = rsi.nextRS();
            ResIterator resi = source.listSubjectsWithProperty(null, rs);
            if (!resi.hasNext()) {
                toRemoveRS.add(rs);
            }
            resi.close();
        }
        for (Iterator i = toRemoveRS.iterator(); i.hasNext();) {
            ReifiedStatement statement = (ReifiedStatement) i.next();
            source.removeReification(statement);
            count++;
        }
        return count;
    }
}
