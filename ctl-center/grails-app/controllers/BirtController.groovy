import java.util.logging.Level;

import org.eclipse.birt.report.engine.api.EngineConfig;
import org.eclipse.birt.report.engine.api.IReportEngine;
import org.eclipse.birt.core.framework.PlatformServletContext;
import org.eclipse.birt.core.framework.IPlatformContext;
import org.eclipse.birt.core.framework.Platform;
import org.eclipse.birt.core.exception.BirtException;
import org.eclipse.birt.report.engine.api.IReportEngineFactory;
import org.eclipse.birt.report.engine.api.IReportRunnable;
import org.eclipse.birt.report.engine.api.IRunAndRenderTask;
import org.eclipse.birt.report.engine.api.HTMLRenderOption;


import org.springframework.context.ApplicationContext
import org.springframework.beans.BeansException

class BirtController {
    // a subdirectory containing some sample .rptdesign files
    def String DEFAULT_REPORT_BASE = "/birt-reports/examples"

    //
    // Utility to lookup the directory where the .rptdesign files reside
    // Assumes the ctlcenter-config.properties specifies: ctlcenter.birt.rptdesign.dir
    //
    def File lookupReportBasedir() {
        def propValue = grailsApplication.config.ctlcenter.birt.rptdesign.dir
        if (!propValue) {
            propValue = servletContext.getRealPath(DEFAULT_REPORT_BASE)
            log.warn("ctlcenter.birt.rptdesign.dir not set. Defaulting to: '${propValue}'")
        }
        return new File(propValue)
    }

    //
    // default page
    //
    def index = {
        redirect(action:"list")
    }

    //
    // list the available reports in the ctlcenter.birt.rptdesign.dir
    //
    def list = {
        def results = []
        File dirFile = lookupReportBasedir()
        def BirtReportEngine reportEngine;
        try {
            reportEngine = new BirtReportEngine(servletContext, lookupReportBasedir())
        } catch (BirtException t) {
            log.error("Error invoking BIRT reporting engine. Reason: "+t.getMessage());
            flash.message="Error invoking BIRT reporting engine. Reason: " +t.getMessage()
            return  ["reports": results, "reportspath":dirFile]
        }
        def errorMsgs = []
        dirFile.eachFile { file ->
            if (!file.isDirectory() && file.getName().endsWith(".rptdesign")) {
                def reportName = file.getName()
                try {
                    def design = reportEngine.getReportDesign(reportName)                
                    def metadata = ["name": reportName, "rptdesign": design]
                    results << metadata
                } catch (BirtException e) {
                    log.error("Error reading report design. Reason: "+e.getMessage());
                    errorMsgs << e.getMessage()
                }
             }
        }
        if (errorMsgs.size()>0) {
            flash.message="Errors encountered when listing report design files: ${errorMsgs.toString()}"
        }
      
        ["reports": results, "reportspath":dirFile]
    }

    //
    // show the report and possible form elements
    //
    def show = {
        File dirFile = lookupReportBasedir()
        def report = ["name":params.name]
        try {
            BirtReportEngine reportEngine = new BirtReportEngine(servletContext, lookupReportBasedir())
            def design = reportEngine.getReportDesign(params.name)       
            def parameterDefns = reportEngine.getParameterDefns(params.name, design)
            report.putAll(["rptdesign":design, "parameterDefns":parameterDefns])
        } catch (Throwable t) {
            log.error("Error invoking BIRT reporting engine. Reason: "+t.getMessage());
            flash.message="Error invoking BIRT reporting engine. Reason: " +t.getMessage()
        }
        ["report": report]
    }
  
    //
    // generate a report
    //
    def render = {
        def userparams = [:]
        params.each() { key, value -> 
            if (key.startsWith("parameterDefns.")) {
                def uparam = key.minus("parameterDefns.")
                userparams[uparam] = value
            }
        }
        try {
            BirtReportEngine reportEngine = new BirtReportEngine(servletContext, lookupReportBasedir())
            reportEngine.renderRequest(params.name, response, userparams)
        } catch (Throwable t) {
            log.error("Error invoking BIRT reporting engine. Reason: "+t.getMessage());
            flash.message="Error invoking BIRT reporting engine. Reason: " +t.getMessage()
        }
    }
    // end BirtController class
}

//
// Encapsulates the BIRT report engine API
//
// Noteworthy adivice mentioned here: http://www.eclipse.org/birt/phoenix/deploy/reportEngineAPI.php
//
//    "There is a significant cost associated with creating an engine instance,
//     due primarily to the cost of loading extensions. Therefore, each application 
//     should create just one ReportEngine instance and use it to run multiple reports. 
//     This is important to remember when deploying the engine in a servlet as well."
//
// To support this, BirtReportEngine manages a static instance of a IReportEngine object
// and does NOT destroy it after each request.

class BirtReportEngine {
    // file name of birt configuration that might specify log level and directory
    final static String configFile = "BirtConfig.properties";

    // reference to singleton 
    private static IReportEngine reportEngine = null;
    
    // reference the ServletContext
    def servletContext

    // reference the directory containing .rptdesign files
    def reportBasedir

    //
    // Constructor
    //
    def BirtReportEngine(servletContext, reportBasedir) {
        this.servletContext = servletContext
        this.reportBasedir = reportBasedir
        def configProps;
        try {
            configProps = loadEngineProps(configFile);
        } catch (RuntimeException e) {
            configProps = new Properties();
        }
        reportEngine = getReportEngine(configProps);
    }

    //
    // Opens a .rptdesign document and returns it as a IReportRunnable
    //
    def IReportRunnable getReportDesign(reportName) {
        def rptdesignFile = new File(this.reportBasedir, "${reportName}")
        return reportEngine.openReportDesign(rptdesignFile.getAbsolutePath());
    }

    //
    // Returns a collection of IParameterDefnBase objects
    //
    def Collection getParameterDefns(String reportName, IReportRunnable reportRunnable) {
        IReportRunnable design = getReportDesign(reportName);
        def task = reportEngine.createGetParameterDefinitionTask(design);
        return task.getParameterDefns(true)
    }

    //
    // Generate the report
    //
    def renderRequest(reportName, response, userparams) {
        try {            
            IReportRunnable design = getReportDesign(reportName);
            //create task to run and render report
            IRunAndRenderTask task = reportEngine.createRunAndRenderTask(design);
            // configure with query params input from the dynamic form
            if (null!=userparams && userparams.size()>0) {
                userparams.each() { key, value -> 
                    task.setParameterValue(key, value);
                }
            }
            //set output options
            HTMLRenderOption options = new HTMLRenderOption();
            options.setOutputFormat(HTMLRenderOption.OUTPUT_FORMAT_HTML);
            options.setOutputStream(response.getOutputStream());
            options.setBaseImageURL(servletContext.getServletContextName() + "/images");
            options.setImageDirectory(servletContext.getRealPath("/images"));
            task.setRenderOption(options);

            //run report
            task.run();
            task.close();
        } catch (Exception e) {
            throw new RuntimeException("Error occurred when running report '${reportName}'. Reason: ${e.message}", e);
        }
    }

    //
    // return a ready ReportEngine
    //
    def  IReportEngine getReportEngine(configProps) {
        // check if the singelton exists and if not create a new engine
        if (reportEngine == null) {
            EngineConfig config = new EngineConfig();
            String logLevel = configProps.getProperty("logLevel");
            Level level = Level.OFF;
            if ("SEVERE".equalsIgnoreCase(logLevel))  {
                level = Level.SEVERE;
            } else if ("WARNING".equalsIgnoreCase(logLevel)) {
                level = Level.WARNING;
            } else if ("INFO".equalsIgnoreCase(logLevel)) {
                level = Level.INFO;
            } else if ("CONFIG".equalsIgnoreCase(logLevel)) {
                level = Level.CONFIG;
            } else if ("FINE".equalsIgnoreCase(logLevel)) {
                level = Level.FINE;
            } else if ("FINER".equalsIgnoreCase(logLevel)) {
                level = Level.FINER;
            } else if ("FINEST".equalsIgnoreCase(logLevel)) {
                level = Level.FINEST;
            } else if ("OFF".equalsIgnoreCase(logLevel)) {
                level = Level.OFF;
            }
            def logDir = configProps.getProperty("logDirectory")
            if (logDir) {
                config.setLogConfig(logDir, level);
            }

            config.setEngineHome(this.servletContext.getRealPath(""));

            IPlatformContext context = new PlatformServletContext(this.servletContext);
            config.setPlatformContext(context);

            try {
                Platform.startup(config);
            }  catch (Exception e) {
                throw new RuntimeException("Failed when runing Platform.startup(). reason=${e.message}", e);
            }

            IReportEngineFactory factory = (IReportEngineFactory) Platform
               .createFactoryObject(IReportEngineFactory.EXTENSION_REPORT_ENGINE_FACTORY);
            if (null==factory) {
                throw new RuntimeException("Unexpected error. Could not create IReportEngineFactory."
                                           +" Platform.createFactoryObject() returned null.")
            }
            reportEngine = factory.createReportEngine(config);
            println("DEBUG: New ReportEngine instance created.")
        }
        return reportEngine;
    }

    //
    // Tear down the ReportEngine and shutdown the runtime
    //
    def tearDown() {
        if (null != reportEngine) {
            reportEngine.destroy();
            Platform.shutdown();
            reportEngine=null;
        }
    }

    //
    // Load BirtConfiguration properties file
    //
    def Properties loadEngineProps(configFile) {
        def Properties configProps = new Properties()
        try {
            //Config File must be in classpath
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            InputStream is = cl.getResourceAsStream(configFile);
            if (null==is) {
                throw new RuntimeException("Could not read config file: ${configFile}"); 
            }
            configProps.load(is);
            is.close();
        } catch (IOException e) {
            throw RuntimeException("failed when trying to load BIRT config file: " + configFile, e);
        }
        return configProps
    }
    // end BirtReportEngine class
}
