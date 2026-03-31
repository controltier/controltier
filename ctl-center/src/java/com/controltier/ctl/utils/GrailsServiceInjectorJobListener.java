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
* HibernateSessionBinderJobListener.java
* 
* User: greg
* Created: Jul 16, 2007 3:57:32 PM
* $Id: GrailsServiceInjectorJobListener.java 452 2008-02-13 01:02:24Z ahonor $
*/
package com.controltier.ctl.utils;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.listeners.JobListenerSupport;

import java.util.Map;


/**
 * GrailsServiceInjectorJobListener is a JobListener that supplies the executed job with entities configured
 * via spring injection.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 452 $
 */
public class GrailsServiceInjectorJobListener extends JobListenerSupport {
    private static final transient Logger LOG = Logger.getLogger(GrailsServiceInjectorJobListener.class);
    private String name;
    private Map services;

    public GrailsServiceInjectorJobListener(String name, Map services, Scheduler quartzScheduler)
        throws SchedulerException {
        this.name = name;
        this.services = services;
        quartzScheduler.addJobListener(this);
        LOG.info("GrailsServiceInjectorJobListener initialized, added to quartzScheduler");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void jobToBeExecuted(JobExecutionContext context) {
        context.getJobDetail().getJobDataMap().putAll(services);
        LOG.info("services injected for job");
    }

    public void jobWasExecuted(JobExecutionContext context, JobExecutionException exception) {
    }


    public Map getServices() {
        return services;
    }

    public void setServices(Map services) {
        this.services = services;
    }

}
