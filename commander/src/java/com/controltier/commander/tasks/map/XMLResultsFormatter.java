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
 * XMLResultsFormatter.java
 * 
 * User: greg
 * Created: Jun 10, 2005 11:57:29 AM
 * $Id: XMLResultsFormatter.java 5690 2006-01-14 20:22:27Z connary_scott $
 */
package com.controltier.commander.tasks.map;


import com.hp.hpl.jena.rdql.QueryResultsMem;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.rdql.Value;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdf.model.RDFNode;

import java.util.*;
import java.io.PrintWriter;


/**
 * XMLResultsFormatter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5690 $
 */
public class XMLResultsFormatter {
    QueryResults queryResults;
    QueryResultsMem all = null;
    int numRows = -2;
    static final String notThere = "<<unset>>";

    public XMLResultsFormatter(QueryResults queryResults) {
        this.queryResults = queryResults;
    }

    public void printXML(PrintWriter pw) {
        if (all == null) {
            all = new QueryResultsMem(queryResults);
            numRows = all.size();
        }

        pw.println("<results>");
// Column headings
        pw.println("  <bindvars>");
        for (int ii = 0; ii < queryResults.getResultVars().size(); ii++) {
            String tmp = (String) queryResults.getResultVars().get(ii);
            pw.print("    <var>");
            pw.print(tmp);
            pw.print("</var>");
            pw.println();
        }
        pw.println("  </bindvars>");

        for (; all.hasNext();) {
            pw.println("  <row>");
            ResultBinding env = (ResultBinding) all.next();
            for (int col = 0; col < queryResults.getResultVars().size(); col++) {
                String rVar = (String) queryResults.getResultVars().get(col);
                RDFNode val = (RDFNode)env.get(rVar);
// Use the unquoted form here - shoudl also XML-escape it.
                String s = (val == null) ? notThere : val.toString();

                pw.print("    <" + rVar + ">");
                pw.print(s);
                pw.print("</" + rVar + ">");
                pw.println();
            }
            pw.println("  </row>");
        }
        pw.println("</results>");
        pw.flush();
        all.reset();
    }
}
