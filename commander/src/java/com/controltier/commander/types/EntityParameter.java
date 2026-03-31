/*
 * EntityParameter.java
 * 
 * User: greg
 * Created: Sep 14, 2006 3:02:30 PM
 * $Id: EntityParameter.java 9984 2010-05-16 21:23:53Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;
import com.controltier.ctl.utils.StringArrayUtil;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Logger;
import org.apache.tools.ant.ProjectComponent;

import java.lang.reflect.InvocationTargetException;
import java.util.Iterator;
import java.util.Properties;
import java.util.List;
import java.util.ArrayList;


/**
 * EntityParameter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9984 $
 * @ant.type name="entityparameter"
 */
public class EntityParameter extends ProjectComponent {
    public static Logger logger = Logger.getLogger(PropertiesParameter.class);

    private Resource resource = null;

    public Resource createSetting() throws CtlException {
        if (null != this.resource) {
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Setting();
        return this.resource;
    }

    public Resource createNode() throws CtlException {
        if (null != this.resource) {
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Node();
        return this.resource;
    }

    public Resource createPackage() throws CtlException {
        if (null != this.resource) {
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Pkg();
        return this.resource;
    }

    public Resource createAssembly() throws CtlException {
        if (null != this.resource) {
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Assembly();
        return this.resource;
    }

    public Resource createDeployment() throws CtlException {
        if (null != this.resource) {
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Deployment();
        return this.resource;
    }


    public Properties getProperties() {

        //generate properties from resource

        Properties props = new Properties();
        try {
            java.util.Map map = BeanUtils.describe(this.resource);
            for (Iterator i = map.keySet().iterator(); i.hasNext();) {
                String key = (String) i.next();
                if (null != map.get(key) && map.get(key) instanceof String) {
                    props.setProperty(key, (String) map.get(key));
                }

            }
            //Set the specific properties needed for the order.  all need the "resourceOrder" property
            //some orders need specific properties to be renamed due to naming inconsistencies
            if (resource instanceof Node) {
                props.setProperty("resourceOrder", "Node");
                if (null != props.getProperty("osArch"))
                    props.setProperty("osArch", props.getProperty("osArch"));
                if (null != props.getProperty("osFamily"))
                    props.setProperty("osFamily", props.getProperty("osFamily"));
                if (null != props.getProperty("osName"))
                    props.setProperty("osName", props.getProperty("osName"));
                if (null != props.getProperty("osVersion"))
                    props.setProperty("osVersion", props.getProperty("osVersion"));
                if (null != props.getProperty("hostname"))
                    props.setProperty("hostname", props.getProperty("hostname"));
                if (null != props.getProperty("ctlBase"))
                    props.setProperty("ctlBase", props.getProperty("ctlBase"));
                if (null != props.getProperty("ctlHome"))
                    props.setProperty("ctlHome", props.getProperty("ctlHome"));
                if (null != props.getProperty("ctlUsername"))
                    props.setProperty("ctlUsername", props.getProperty("ctlUsername"));
                if (null != props.getProperty("ctlPassword")) {
                    // workbench form processing expects these 3 properies set
                    props.setProperty("ctlPassword", props.getProperty("ctlPassword"));
                    props.setProperty("ctlPasswordSet", "true");
                    props.setProperty("ctlPasswordVerify", props.getProperty("ctlPassword"));
                }
            } else if (resource instanceof Deployment) {
                props.setProperty("resourceOrder", "Deployment");
                if(null!=props.getProperty("startuprank")){
                    props.setProperty("startupRank", props.getProperty("startuprank"));
                }
            } else if (resource instanceof Pkg) {
                props.setProperty("resourceOrder", "Package");
                if (null != props.getProperty("filename")) {
                    props.setProperty("packageFilename", props.getProperty("filename"));
                }
                if (null != props.getProperty("filetype")) {
                    props.setProperty("packageFiletype", props.getProperty("filetype"));
                }
                if (null != props.getProperty("base")) {
                    props.setProperty("packageBase", props.getProperty("base"));
                }
                if (null != props.getProperty("version")) {
                    props.setProperty("packageVersion", props.getProperty("version"));
                }
                if (null != props.getProperty("release")) {
                    props.setProperty("packageRelease", props.getProperty("release"));
                }
                if (null != props.getProperty("arch")) {
                    props.setProperty("packageArch", props.getProperty("arch"));
                }
                if (null != props.getProperty("buildtime")) {
                    props.setProperty("packageBuildtime", props.getProperty("buildtime"));
                }
                if (null != props.getProperty("vendor")) {
                    props.setProperty("packageVendor", props.getProperty("vendor"));
                }
                if (null != props.getProperty("restart")) {
                    props.setProperty("packageRestart", props.getProperty("restart"));
                }
                if (null != props.getProperty("installRoot")) {
                    props.setProperty("packageInstallRoot", props.getProperty("installRoot"));
                }
                if (null != props.getProperty("releaseTag")) {
                    props.setProperty("packageReleaseTag", props.getProperty("releaseTag"));
                }
                if (null != props.getProperty("repoUrl")) {
                    props.setProperty("packageRepoURL", props.getProperty("repoUrl"));
                }
                if (null != props.getProperty("installRank")) {
                    props.setProperty("packageInstallRank", props.getProperty("installRank"));
                }
            } else if (resource instanceof Assembly) {
                props.setProperty("resourceOrder", "Assembly");
            } else if (resource instanceof Setting) {
                props.setProperty("resourceOrder", "Setting");
            } else {
                props.setProperty("resourceOrder", "Resource");
            }
            props.setProperty("description", resource.getDescription());
            props.setProperty("resourceName", resource.getName());
            props.setProperty("resourceType", resource.getType());
            props.setProperty("resourceType", resource.getType());
            if (resource.getTags().size()>0) {
                props.setProperty("selectedResourceTags", resource.getTagsAsString());
            }
        } catch (IllegalAccessException e) {
            logger.error("Unable to get properties from resource: " + e.getMessage(), e);
        } catch (InvocationTargetException e) {
            logger.error("Unable to get properties from resource: " + e.getMessage(), e);
        } catch (NoSuchMethodException e) {
            logger.error("Unable to get properties from resource: " + e.getMessage(), e);
        }
        return props;
    }

    public void validate() {
        if (null == resource) throw new IllegalArgumentException ("no resource element was set");
        logger.info("resource.toString(): "+ resource.toString());
        if (null == resource.getDescription()) throw new IllegalArgumentException("resource description attribute not set");
        if (null == resource.getName()) throw new IllegalArgumentException("resource name attribute not set");
        if (null == resource.getType()) throw new IllegalArgumentException("resource type attribute not set");        
    }
}
