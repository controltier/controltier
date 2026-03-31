/*
 * ChangePackageDependencies.java
 * 
 * User: greg
 * Created: Sep 20, 2006 5:47:55 PM
 * $Id: ChangePackageDependencies.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.PropertyDef;
import com.controltier.commander.types.ResourceChoice;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;
import org.opendepo.utils.PropertiesUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * ChangePackageDependencies task makes the colony request for changeing the package dependencies.
 * If "failIfUnmatched" attribute is set to "true", then any unmatched dependencies will cause a failure on the server.
 * Otherwise, unmatched dependencies will be returned as a set of properties describing a dependency tree.  This task will set the result
 * property to the failure code in both cases, but will not cause a build exception in the second case.<br>
 *<br>
 * There will be three dependency trees: "umatched","current", and "allowed".  Using the value of the "propertiesPrefix" attribute as $PREFIX$, all
 * the tree data will reside in properties starting with "$PREFIX$unmatched", "$PREFIX$current" or "$PREFIX$allowed".<br>
 * (in the properties below that end in ".list", a corresponding ".size" property will contain the size of hte list)<br>
 * <br>
 * the property $PREFIX$unmatched.list will be comma separated list of IDs.  Each Id will correspond to one deployment entity.<br>
 * $PREFIX$unmatched.ID.maprefUri, $PREFIX$unmatched.ID.name, and $PREFIX$unmatched.ID.resourceType will contain the URI, name and type of the deployment.<br>
 * $PREFIX$unmatched.ID.typeNames.list will contain a comma separated list of types that had multiple match choices. <br>
 * $PREFIX$unmatched.ID.packagType.TYPE.entities.list will contain a comma-separated list of resource names<br>
 *<br>
 * The task can be called again, using the "userInputAcquired" attribute to tell it to retrieve user choices for the unmatched
 * dependencies from the properties in the Project.  It will use the "propertiesPrefix" as the prefix to all input properties.<br>
 *<br>
 * These properties should be of the form:<br>
 * $PREFIX$choice.X.TYPE=NAME<br>
 * <br>
 * Where X is the ID of the deployment, TYPE is the typename of the dependency, and NAME is the name of the dependency to use.
 *<br>
 * Attributes of the task:
 * <ul>
 * <li>maprefUri - entity URI.</li>
 * <li>packageType - name of package type to select </li>
 * <li>deploymentType - name of deployment type to select</li>
 * <li>version - version of packages to select</li>
 * <li>defaultPackageName - regex to match against potential package names.  , otherwise a single package will be used. </li>
 * <li>failIfUnmatched - if true, fail when there are unmatched package dependencies</li>
 * <li>failIfNotReplaced - if true, fail when a package dependency would be removed and no matching package would replace it</li>
 * <li>propertiesPrefix - prefix of ant properties to use when generating dependency lists and for reading input properties</li>
 * <li>userInputAcquired - if true, import user input from propertiesPrefix property namespace</li>
 * <li>allowMultipleMatches - if true, all matching packages from defaultPackageName regex will be used. otherwise one of the matching packages will be used (randomly).</li>
 * <li>matchLongestNamePrefix - if true, when matching the defaultPackageName regex, use the package name with longest common prefix with the deployment name.  If multiple have same length common prefix, only one will be used.</li>
 * </ul>
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="change-package-dependencies"
 */
public class ChangePackageDependencies extends CommanderTaskBase {

    static Category logger = Category.getInstance(ResourceRemove.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/ChangePkgDependencies";

    private String maprefUri;
    private String packageType;
    private String deploymentType;
    private String version;
    private String defaultPackageName;
    private boolean failIfUnmatched;
    private boolean failIfNotReplaced;
    private String propertiesPrefix;
    private ArrayList typechoices = new ArrayList();
    private boolean userInputAcquired=false;
    private boolean allowMultipleMatches=false;
    private boolean matchLongestNamePrefix =false;

    public void add(ResourceChoice choice) {
        typechoices.add(choice);
    }

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if (null == getMaprefUri()) {
            throw new CtlException("maprefUri required");
        }
        if (null == getPackageType()) {
            throw new CtlException("packageType required");
        }
        if (null == getVersion()) {
            throw new CtlException("version required");
        }
        for (Iterator i = typechoices.iterator(); i.hasNext();) {
            ResourceChoice choice = (ResourceChoice) i.next();
            choice.validateAttributes();
        }


    }

    /**
     * Adds the properties for the (deploymentUri,Typename)-&gt;object name mapping
     *
     * @param props
     */
    private void addChoiceProperties(Properties props) {
        int count=0;
        HashMap deppkgtypes=new HashMap();
        for (Iterator i = typechoices.iterator(); i.hasNext(); count++) {
            ResourceChoice choice = (ResourceChoice) i.next();

            props.setProperty("chosen." + count + ".maprefUri", choice.getMaprefUri());

            HashSet sbuff;
            if(null==deppkgtypes.get(Integer.toString(count))){
                sbuff = new HashSet();
                deppkgtypes.put(Integer.toString(count), sbuff);
            }else{
                sbuff = (HashSet) deppkgtypes.get(Integer.toString(count));
            }

            for (Iterator j = choice.getProps().iterator(); j.hasNext();) {
                PropertyDef def = (PropertyDef) j.next();

                props.setProperty("chosen." + count + ".packageType." + def.getName() + ".resourceName", def.getValue());
                sbuff.add(def.getName());
            }

        }
        if(isUserInputAcquired()){
            String idlist = getProject().getProperty(getPropertiesPrefix() + "unmatched.list");
            String[] ids = idlist.split(",");
            int acount=ids.length;
            Pattern pat = Pattern.compile(
                "^" + getPropertiesPrefix().replaceAll("\\.", "\\\\.") + "choice\\.(\\d+)\\.(.*)$");
            HashMap nummap = new HashMap();
            for (Iterator i = getProject().getProperties().keySet().iterator(); i.hasNext(); ) {
                String prop = (String) i.next();
                Matcher m = pat.matcher(prop);
                if(m.matches()){
                    String num = m.group(1);
                    String type = m.group(2);
                    String choice = getProject().getProperty(prop);
                    if(null==choice){
                        throw new CtlException("property '" + prop + "' not found.");
                    }
                    String enturi = getProject().getProperty(getPropertiesPrefix() + "unmatched." + num
                                                             + ".maprefUri");
                    if (null == enturi) {
                        throw new CtlException("property '" + getPropertiesPrefix() + "unmatched." + num
                                                   + ".maprefUri" + "' not found.");
                    }

                    String countnum;
                    if(nummap.containsKey(num)){
                        countnum = (String) nummap.get(num);
                    }else{
                        countnum = Integer.toString(count);
                        count++;
                        nummap.put(num, countnum);
                    }

                    HashSet sbuff;
                    if (null == deppkgtypes.get(countnum)) {
                        sbuff = new HashSet();
                        deppkgtypes.put(countnum, sbuff);
                    } else {
                        sbuff = (HashSet) deppkgtypes.get(countnum);
                    }

                    props.setProperty("chosen." + countnum + ".maprefUri", enturi);
                    props.setProperty("chosen." + countnum + ".packageType." + type + ".resourceName", choice);
                    sbuff.add(type);

//                }else{
//                    logger.warn("didn't match: " + prop + ", pattern: " + pat.toString());
                }
            }

        }
        for (Iterator i = deppkgtypes.keySet().iterator(); i.hasNext();) {
            String num = (String) i.next();
            HashSet result = (HashSet) deppkgtypes.get(num);
            StringBuffer sbuff = new StringBuffer();
            for (Iterator j = result.iterator(); j.hasNext();) {
                String pkgtypename = (String) j.next();

                if (sbuff.length() > 0) {
                    sbuff.append(",");
                }
                sbuff.append(pkgtypename);
            }
            props.setProperty("chosen." + num + ".packageTypes", sbuff.toString());

        }
        props.setProperty("chosen.count", Integer.toString(count));
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        Properties props = new Properties();

        props.setProperty("maprefUri", getMaprefUri());
        props.setProperty("packageType", getPackageType());
        if(null!=getDeploymentType()){
            props.setProperty("deploymentType", getDeploymentType());
        }
        props.setProperty("version", getVersion());
        props.setProperty("fail", Boolean.toString(isFailIfUnmatched()));
        props.setProperty("failIfNotReplaced", Boolean.toString(isFailIfNotReplaced()));
        if (null != getDefaultPackageName()
            && !"".equals(getDefaultPackageName())
            && !"${opts.defaultpackagename}".equals(getDefaultPackageName())) {

            props.setProperty("defaultPackageName", getDefaultPackageName());
        }
        props.setProperty("allowMultipleMatches", Boolean.toString(isAllowMultipleMatches()));
        props.setProperty("matchLongestNamePrefix", Boolean.toString(isMatchLongestNamePrefix()));
        addChoiceProperties(props);


        HashMap params = new HashMap();
        params.put("maprefUri", getMaprefUri());
        params.put("project", getFrameworkProject());
        params.put("historyComment", getComment());



        //Store the properties as a string in a Wrapper bean

        String propsString = null;
        try {
            propsString = PropertiesUtil.stringFromProperties(props);
        } catch (IOException e) {
            throw new CtlException("Unable to convert properties to string: " + e.getMessage(), e);
        }
//        logger.info(props);

        Wrapper send = new Wrapper(propsString);

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, params, send);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.stringType()) {
                    Properties resprops;
                    try {
                        resprops = PropertiesUtil.propertiesFromString(wrap.stringValue());
                    } catch (IOException e) {
                        throw new CtlException("Error parsing results: " + e.getMessage(), e);
                    }
                    if (null != resprops.getProperty("status") && "OK".equals(resprops.getProperty("status"))) {
                        logger.info(getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else if (null != resprops.getProperty("status")
                               && "PENDING".equals(resprops.getProperty("status"))) {
                        //set props using prefix
                        for (Iterator i = resprops.keySet().iterator(); i.hasNext();) {
                            String pkey = (String) i.next();
                            getProject().setProperty(getPropertiesPrefix() + pkey, resprops.getProperty(pkey));
                        }
                        setResponse(RESULT_FAILURE_CODE);
                        return;
                    } else {
                        throw new CtlException("Failed performing batch request. "
                                                   + "response: " + getResponseMessage());
                    }
                } else {
                    throw new CtlException("Failed performing batch request. "
                                               + "response: " + getResponseMessage());
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                                           + result.getClass());
            }
        } else {
            throw new CtlException("Server response was empty");
        }
        setResponse(RESULT_SUCCESS_CODE);
        logger.info("Successfully changed Package dependencies.");
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public boolean isFailIfUnmatched() {
        return failIfUnmatched;
    }

    public void setFailIfUnmatched(boolean failIfUnmatched) {
        this.failIfUnmatched = failIfUnmatched;
    }


    public String getPropertiesPrefix() {
        return propertiesPrefix;
    }

    public void setPropertiesPrefix(String propertiesPrefix) {
        this.propertiesPrefix = propertiesPrefix;
    }

    public boolean isUserInputAcquired() {
        return userInputAcquired;
    }

    public void setUserInputAcquired(boolean userInputAcquired) {
        this.userInputAcquired = userInputAcquired;
    }

    public String getDeploymentType() {
        return deploymentType;
    }

    public void setDeploymentType(String deploymentType) {
        this.deploymentType = deploymentType;
    }

    public boolean isFailIfNotReplaced() {
        return failIfNotReplaced;
    }

    public void setFailIfNotReplaced(boolean failIfNotReplaced) {
        this.failIfNotReplaced = failIfNotReplaced;
    }

    public String getDefaultPackageName() {
        return defaultPackageName;
    }

    public void setDefaultPackageName(String defaultPackageName) {
        this.defaultPackageName = defaultPackageName;
    }

    public boolean isAllowMultipleMatches() {
        return allowMultipleMatches;
    }

    public void setAllowMultipleMatches(boolean allowMultipleMatches) {
        this.allowMultipleMatches = allowMultipleMatches;
    }

    public boolean isMatchLongestNamePrefix() {
        return matchLongestNamePrefix;
    }

    public void setMatchLongestNamePrefix(boolean matchLongestNamePrefix) {
        this.matchLongestNamePrefix = matchLongestNamePrefix;
    }
}
