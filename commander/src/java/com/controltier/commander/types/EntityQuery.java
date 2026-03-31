/*
 * EntityQuery.java
 * 
 * User: greg
 * Created: Jan 23, 2006 1:06:47 PM
 * $Id: EntityQuery.java 9695 2010-01-14 01:44:37Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.commander.ExtensionLookup;
import com.controltier.commander.tasks.query.GetQuery;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.types.*;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.EntityList;
import com.networkgps.itnav.colony.wrap.EntityResultSet;
import com.networkgps.itnav.colony.wrap.IResourceEnt;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * EntityQuery is a FunctionMapperInputGenerator for the ApplyMacro task.  It extends Query, so it
 * can be used just like it, only providing input to the ApplyMacro.  The new attributes "project", and "serverUrl"
 * and "select" are required.  "select" should be a comma separated set of entity properties, which will
 * become the attributes passed into the macro.  Basic properties are: "name", "type", "maprefUri", "project", "description".
 * Other properties are available for specific entity orders.  (See {@link IResourceEnt} and subclasses).
 * This type may also include a SortBy element.
 * <p/>
 * When the Query contains a RelationRestriction with a matchKey attribute value, then the select keys are treated
 * differently.  The select may contain "matchKey.fieldName" where fieldName is one of the bean properties as mentioned
 * above, and matchKey is the key for the appropriate query clause.  The matchKey of the top-level clause is always
 * "default".  If the select keys are not qualified with the matchKey name, then for all field (bean properties)
 * in the select list, a result value for each matchKey in the result will be generated as "matchKey.fieldName", including
 * for "default".
 * <p/>
 * In the simple case where only a "default" matchkey result is returned, and the select tokens are not qualified with
 * matchKey names, then the result keys will be the simple field (bean property) names, and not be qualified with "default.".
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9695 $
 * @ant.type name="entityquery"
 */
public class EntityQuery extends Query implements FunctionMapperInputGenerator {
    private String project;
    private String serverUrl;

    private String select;

    private static class QueryMapper extends BaseFunctionMapperInput {

    }

    private SortBy sortBy;

    public void addConfiguredSortBy(SortBy sortBy) throws BuildException {

        if (null != this.sortBy) {
            throw new BuildException("only one sortby allowed!");
        }

        this.sortBy = sortBy;
    }

    public SortBy getSortBy() {
        return this.sortBy;
    }

    public void validate() {
        super.validate();
        if(null==project){
            //look for context.project property
            if(null!=getProject() && null!=getProject().getProperty("context.project")) {
                project = getProject().getProperty("context.project");
            }
        }
        if(null==project){
            throw new CtlException("project attribute not set");
        }
        if (null == getServerUrl()) {
            setServerUrl(ExtensionLookup.lookupServerUrl(Framework.getInstanceOrCreate(getProject())));
            getProject().log("configured serverurl from extension lookup: " + serverUrl, Project.MSG_DEBUG);
        }
        if (null == getServerUrl()) {
            throw new CtlException("serverurl attribute not set");
        }
    }

    public FunctionMapperInput exec() {
        validate();
        //execute the query
        Marshallable mm = GetQuery.execQuery(this, getFrameworkProject(), "query", getServerUrl(),getProject());
        if (null == mm) {
            throw new CtlException("Query result was empty");
        }
        //for the entities in the results, get the selected properties
        //and add them as bindings to the functionMapperInput container.

        if (mm instanceof EntityResultSet) {
            EntityResultSet w = (EntityResultSet) mm;
            Map m = w.getResultSet();
            String[] selectTokens = select.split(",");
            QueryMapper qm = new QueryMapper();

            //convert result map into set of rows.
            ArrayList l = new ArrayList();
            Pattern regex = Pattern.compile("^result\\.(\\d+)\\.(.*)$");
            for (Iterator i = m.keySet().iterator(); i.hasNext();) {
                String key = (String) i.next();
                Matcher match = regex.matcher(key);
                if (match.matches()) {
                    int resultNum = Integer.parseInt(match.group(1));
                    String subkey = match.group(2);
                    while (l.size() < (resultNum + 1)) {
                        l.add(new HashMap());
                    }
                    HashMap resmap = (HashMap) l.get(resultNum);
                    resmap.put(subkey, m.get(key));
                } else {
                    getProject().log("Didn't match result key: " + key, Project.MSG_INFO);
                }
            }

            int rescount = 0;
            Pattern regex2 = Pattern.compile("^(.*?)\\.(.*?)$");

            for (Iterator i = l.iterator(); i.hasNext(); rescount++) {
                Object o = i.next();
                Map map = (Map) o;

                ResultBinding bind = ResultBinding.create("result" + rescount);
                for (Iterator p = map.keySet().iterator(); p.hasNext();) {
                    String matchkey = (String) p.next();
                    IResourceEnt ire = (IResourceEnt) map.get(matchkey);
                    String maprefUri = ire.getMaprefUri();
                    for (int j = 0; j < selectTokens.length; j++) {
                        String token = selectTokens[j];
                        Matcher match = regex2.matcher(token);
                        if (match.matches()) {
                            String akey = match.group(1);
                            String propkey = match.group(2);
                            if (akey.equals(matchkey)) {
                                try {
                                    String value = BeanUtils.getSimpleProperty(ire, propkey);
                                    bind.add(matchkey + "." + propkey, value);
                                } catch (IllegalAccessException e) {
                                    e.printStackTrace();
                                } catch (InvocationTargetException e) {
                                    e.printStackTrace();
                                } catch (NoSuchMethodException e) {
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            try {
                                String value = BeanUtils.getSimpleProperty(ire, token);
                                if (map.keySet().size() == 1 && map.containsKey("default")) {
                                    bind.add(token, value);
                                } else {
                                    bind.add(matchkey + "." + token, value);
                                }
                            } catch (IllegalAccessException e) {
                                e.printStackTrace();
                            } catch (InvocationTargetException e) {
                                e.printStackTrace();
                            } catch (NoSuchMethodException e) {
                                e.printStackTrace();
                            }
                        }

                    }
                }
                qm.add("result" + rescount, bind);
            }

            return null == sortBy ? qm : qm.sort(sortBy);
        } else if (mm instanceof EntityList) {
            EntityList w = (EntityList) mm;
            List l = w.getListValue();
            String[] selectTokens = select.split(",");
            QueryMapper qm = new QueryMapper();
            for (Iterator i = l.iterator(); i.hasNext();) {
                Object o = i.next();
                if (o instanceof java.util.Map) {
                    //have named resultset
                    throw new CtlException("Found java.util.Map...!!!");
                }
                if (!(o instanceof IResourceEnt)) {
                    continue;
                }
                IResourceEnt ire = (IResourceEnt) o;
                String maprefUri = ire.getMaprefUri();
                ResultBinding bind = ResultBinding.create(maprefUri);
                for (int j = 0; j < selectTokens.length; j++) {
                    String token = selectTokens[j];
                    try {
                        String value = BeanUtils.getSimpleProperty(ire, token);
                        bind.add(token, value);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    } catch (InvocationTargetException e) {
                        e.printStackTrace();
                    } catch (NoSuchMethodException e) {
                        e.printStackTrace();
                    }

                }
                qm.add(maprefUri, bind);
            }
            return null == sortBy ? qm : qm.sort(sortBy);
        } else {


            throw new CtlException("Query result was unexpected format");
        }

    }

    /**
     * Gets the name CTL project name
     * @return
     */
    public String getFrameworkProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    /**
     * @deprecated use {@link #setProject}
     * @param depot
     */
    public void setDepot(String depot) {
        setProject(depot);
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getSelect() {
        return select;
    }

    public void setSelect(String select) {
        this.select = select;
    }
}
