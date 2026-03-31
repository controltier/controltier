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
 * QueryEngineImpl.java
 * 
 * User: greg
 * Created: Jun 7, 2005 12:55:58 PM
 * $Id: QueryEngineImpl.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.InfModel;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.reasoner.Derivation;
import com.hp.hpl.jena.reasoner.Reasoner;
import com.hp.hpl.jena.reasoner.rulesys.GenericRuleReasoner;
import com.hp.hpl.jena.reasoner.rulesys.Rule;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.query.utils.DateToTimestampPreprocessHook;

import java.io.PrintWriter;
import java.net.URL;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;


/**
 * QueryEngineImpl is a QueryEngine instance which wraps a schema model and data model, and
 * processes queries over an inference model bound to the input models.<br>
 * It relies on a set of textual resasoner rules located in a file
 * at the classpath defined in {@link #CTIER_RULES_PATH}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class QueryEngineImpl implements QueryEngine{
    public static final String CTIER_RULES_PATH="org/opendepo/services/query/rules1.rules";
    public static Logger logger = Logger.getLogger(QueryEngineImpl.class);
    private static  List rules;
    static{

        URL url = QueryEngineImpl.class.getClassLoader().getResource(CTIER_RULES_PATH);
        if (null != url) {
            rules = Rule.rulesFromURL(url.toExternalForm());
        }


    }
    private static GenericRuleReasoner gres=null;
    private synchronized static Reasoner makeReasoner(){
        if(null==rules){
            throw new RuntimeException("Rules file was not loaded properly: " + CTIER_RULES_PATH);
        }
        if(null==gres){
            long time = System.currentTimeMillis();
            gres = new GenericRuleReasoner(rules);
            gres.addPreprocessingHook(new DateToTimestampPreprocessHook(KM.revision_date, KM.revision_timestamp));
            logger.debug("makeReasoner: create rules reasoner: " + (System.currentTimeMillis() - time) + "ms");
        }else{
            logger.debug("makeReasoner: reused rules reasoner");
        }
        return gres;
    }
    private Model schema;
    private Model data;
    private InfModel inf;
    /**
     * Create a new QueryEngineImpl, using the given models
     * @param schema
     * @param data
     */
    public QueryEngineImpl(Model schema, Model data){
        this.schema=schema;
        this.data=data;
        Reasoner gres = makeReasoner();
        Reasoner r= gres.bindSchema(schema);
        inf = ModelFactory.createInfModel(r, data);
    }

    /**
     * Process a query on the inference model created using the input models.
     * @param input
     * @return
     */
    public Collection processQuery(Query input) {
        String rdql = input.getRDQL();

        logger.debug("RDQL: " + rdql);


        com.hp.hpl.jena.rdql.Query query = new com.hp.hpl.jena.rdql.Query(rdql);
        //TODO: switch to ARQ querying system.
//        com.hp.hpl.jena.query.Query query = QueryFactory.create(rdql);  //ARQ
        Collection resultscol=null;
        Workbench.readlock(schema, "Types-queryengine");
        Workbench.readlock(data, "Objects-queryengine");
        Workbench.readlock(inf, "Inference-queryengine");
        try {
            logger.debug("Starting query");

            query.setSource(inf);
            QueryExecution qe = new com.hp.hpl.jena.rdql.QueryEngine(query);
            QueryResults results = qe.exec();
            try{
                resultscol = input.processResult(results);
            }finally{
                results.close();
            }
         /*
            //jena 2.4's ARQ engine:
            com.hp.hpl.jena.query.QueryExecution qe = QueryExecutionFactory.create(query, inf);
            com.hp.hpl.jena.query.ResultSet results = qe.execSelect();

            try {
                resultscol = input.processResult(results);
            } finally {
                qe.close();
            }*/
        } finally {
            Workbench.unlockread(inf, "Inference-queryengine");
            Workbench.unlockread(data, "Objects-queryengine");
            Workbench.unlockread(schema, "Types-queryengine");
        }
        return resultscol;
    }

    public void traceStatement(Statement stmt, PrintWriter out){
        inf.setDerivationLogging(true);
        if(inf.contains(stmt)){
            out.println("Tracing derivation for: " + stmt);
            for (Iterator i = inf.getDerivation(stmt); i.hasNext();) {
                Derivation deriv = (Derivation) i.next();
                deriv.printTrace(out, true);
            }
        }else{
            out.println("Statement does not exist in inference model: "+stmt);
        }

    }
}
