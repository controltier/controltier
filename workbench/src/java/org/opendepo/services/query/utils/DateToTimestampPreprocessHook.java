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
 * DateToTimestampPreproc.java
 * 
 * User: greg
 * Created: Jun 9, 2005 5:02:03 PM
 * $Id: DateToTimestampPreprocessHook.java 5918 2006-04-08 00:27:58Z gschueler $
 */
package org.opendepo.services.query.utils;


import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.graph.Graph;
import com.hp.hpl.jena.graph.Node;
import com.hp.hpl.jena.graph.Triple;
import com.hp.hpl.jena.graph.impl.LiteralLabel;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.reasoner.Finder;
import com.hp.hpl.jena.reasoner.TriplePattern;
import com.hp.hpl.jena.reasoner.rulesys.FBRuleInfGraph;
import com.hp.hpl.jena.reasoner.rulesys.RulePreprocessHook;
import com.hp.hpl.jena.util.iterator.ExtendedIterator;


/**
 * DateToTimestampPreprocessHook is a Rule preprocess hook that
 * adds an additional statement for each statement of a specific predicate that
 * has a literal object with datatype xsd:dateTime.
 * The new statements will have a literal object of xsd:long, equivalent to the milliseconds
 * since the epoch corresponding to the dateTime, which can be used for numerical
 * comparisons in RDQL.
 * <br><br>
 * For the ControlTier query engine, this is used to translate dsys:revision-date statements
 * into the dsys:revision-timestamp statements.  
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5918 $
 */
public class DateToTimestampPreprocessHook implements RulePreprocessHook {
    Property fromProp;
    Property toProp;
    public DateToTimestampPreprocessHook(Property fromProp, Property toProp){
        this.fromProp = fromProp;
        this.toProp = toProp;
    }
    public void run(FBRuleInfGraph graph, Finder finder, Graph graph1) {
        ExtendedIterator ei = finder.find(new TriplePattern(null, fromProp.asNode(), null));
        while(ei.hasNext()){
            Triple t = (Triple) ei.next();
            Node subj = t.getSubject();
            if (finder.contains(new TriplePattern(subj, toProp.asNode(), null))) {
                continue;
                //don't add additional statements.
            }
            Node obj = t.getObject();
            if(obj.isLiteral()){
                LiteralLabel ll = obj.getLiteral();
                if(ll.getDatatype().equals(XSDDatatype.XSDdateTime)){

                    long lon = ((XSDDateTime) ll.getValue()).asCalendar().getTimeInMillis();
                    Node val = Node.createLiteral(new LiteralLabel(new Long(lon)));
                    graph1.add(Triple.create(t.getSubject(), toProp.asNode(), val));
                }
            }
        }
        ei.close();
    }

    public boolean needsRerun(FBRuleInfGraph graph, Triple triple) {
        if(triple.getPredicate().equals(fromProp.asNode())){
            Node obj = triple.getObject();
            if (obj.isLiteral()) {
                LiteralLabel ll = obj.getLiteral();
                if (ll.getDatatype().equals(XSDDatatype.XSDdateTime)) {
                    return true;
                }
            }
        }
        return false;
    }
}
