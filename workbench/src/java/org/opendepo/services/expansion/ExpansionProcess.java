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

//
// $Id: ExpansionProcess.java 5688 2006-01-14 20:00:28Z connary_scott $
//

package org.opendepo.services.expansion;

import java.io.IOException;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.DepoException;

import org.opendepo.depo.storedresource.StoredResource;


/**
 * An interface defining activities within the Expansion process
 * instances.
 * @author	Alex Honor
 * @version	%I%, %G%
 * @since	JDK1.3
 */

public interface ExpansionProcess {

    /**
     * Set template to expand
     */
    public void setTemplateResource(StoredResource templateResource);

    /**
     * @return DepoURI
     */
    public StoredResource getTemplateResource();


   /**
    * Set the input data source from a stored resource
   protected void setDataSource(StoredResource res) throws DepoException;
    */
   

   /**
       * Load page template called by manager.
    */
   public void loadTemplate() throws DepoException, IOException;

   
    /**
     * Parse the template by Mgr
     */
    public void parseTemplate() throws DepoException, IOException;

    
    /**
     * Feed the processor the template and soruce data called by manager
    public void transform() throws DepoException, IOException;
     */

    
    /**
     * Execute the entire set of activities
     */
    public void process() throws DepoException, IOException;


    /**
        * @ return String returned to client
     */
    public String getResults();

    /**
        * Set process results called by manager
     */
    public void setResults(String results);

    
}
