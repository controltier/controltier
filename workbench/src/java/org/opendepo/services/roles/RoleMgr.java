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

package org.opendepo.services.roles;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;

import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.*;
import java.io.IOException;
import java.net.URL;
import java.util.*;


/**
 * RoleMgr is the manager for user roles.  It depends on the "auth.properties" configuration file. The name of this
 * configuration file is configured in runtime.properties under the property name "auth.properties". <br> The properties
 * required in this file are those defined by the *_PROP constants.
 */
public class RoleMgr {
    private static Logger logger = Logger.getLogger(RoleMgr.class);
    public static final String AUTH_TYPE = "ngps.workbench.auth.type";
    public static final String CONNECTION_NAME_PROP = "ngps.workbench.auth.jndi.connectionName";
    public static final String CONNECTION_PASS_PROP = "ngps.workbench.auth.jndi.connectionPassword";
    public static final String CONNECTION_URL_PROP = "ngps.workbench.auth.jndi.connectionUrl";
    public static final String ROLEBASE_PROP = "ngps.workbench.auth.jndi.roleBase";
    public static final String ROLENAMERDN_PROP = "ngps.workbench.auth.jndi.roleNameRDN";
    public static final String ROLEMEMBERRDN_PROP = "ngps.workbench.auth.jndi.roleMemberRDN";
    public static final String USERBASE_PROP = "ngps.workbench.auth.jndi.userBase";
    public static final String USERNAMERDN_PROP = "ngps.workbench.auth.jndi.userNameRDN";
    /**
     * role name prefix for project roles: {@value}
     */
    public static final String PROJECT_ROLE_NAME_PREFIX = "projectRole-";

    private String connectionUrl;
    private String connectionName;
    private String connectionPassword;
    private String roleBase;
    private String roleNameRDN;
    private String roleMemberRDN;
    private String userBase;
    private String userNameRDN;

    private DirContext initialDirContext;

    private static RoleMgr instance;
    public static final String RESTRICTED_PROJECTS_ROLE = "restrictedProjects";

    private static Properties props=null;

    private static synchronized Properties loadProperties(){

        if(null==props){
            URL mod = RoleMgr.class.getClassLoader().getResource(DepoConstants.AUTH_PROPERTIES);
            if (null == mod) {
                logger.error("Unable to find auth configuration file: " + DepoConstants.AUTH_PROPERTIES);
                throw new RoleMgrException("Unable to find auth configuration file: "
                                           + DepoConstants.AUTH_PROPERTIES);
            }
            Properties tprops = new Properties();
            try {

                tprops.load(mod.openStream());
            } catch (IOException e) {
                logger.fatal("Exception during crypto properties file loading", e);
                throw new RoleMgrException("Error loading properties file: " + e.getMessage(), e);
            }
            props=tprops;
            return props;
        }
        return props;
    }

    /**
     * Return true if the authorization type is via JNDI.
     * @return
     */
    public static synchronized boolean isJNDIAuthType(){
        Properties props = loadProperties();
        return "jndi".equals(props.getProperty(AUTH_TYPE));
    }
    /**
     * Get a RoleMgr instance
     *
     * @return
     *
     * @throws RoleMgrException if there is an error intializing the instance.
     */
    public static synchronized RoleMgr instance() {
        if (null == instance) {
            //load properties

            Properties props = loadProperties();
            instance = new RoleMgr(props.getProperty(CONNECTION_URL_PROP),
                                   props.getProperty(CONNECTION_NAME_PROP),
                                   props.getProperty(CONNECTION_PASS_PROP),
                                   props.getProperty(ROLEBASE_PROP),
                                   props.getProperty(ROLENAMERDN_PROP),
                                   props.getProperty(ROLEMEMBERRDN_PROP),
                                   props.getProperty(USERBASE_PROP),
                                   props.getProperty(USERNAMERDN_PROP));
        }
        return instance;
    }

    public synchronized String toString() {
        return "RoleMgr{" +
               "connectionUrl='" + connectionUrl + "'" +
               ", connectionName='" + connectionName + "'" +
               ", connectionPassword='" + connectionPassword + "'" +
               ", roleBase='" + roleBase + "'" +
               ", roleNameRDN='" + roleNameRDN + "'" +
               ", roleMemberRDN='" + roleMemberRDN + "'" +
               ", userBase='" + userBase + "'" +
               ", userNameRDN='" + userNameRDN + "'" +
               ", initialDirContext=" + initialDirContext +
               "}";
    }

    /**
     * Exception with the RoleMgr.
     */
    public static class RoleMgrException extends RuntimeException {
        public RoleMgrException(Throwable throwable) {
            super(throwable);
        }

        public RoleMgrException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public RoleMgrException(String s) {
            super(s);
        }

        public RoleMgrException() {
            super();
        }
    }

    private RoleMgr(String connectionUrl,
                    String connectionName,
                    String connectionPassword,
                    String roleBase,
                    String roleNameRDN, String roleMemberRDN, String userBase, String userNameRDN) {
        super();
        this.connectionUrl = connectionUrl;
        this.connectionName = connectionName;
        this.connectionPassword = connectionPassword;
        this.roleBase = roleBase;
        this.roleNameRDN = roleNameRDN;
        this.roleMemberRDN = roleMemberRDN;
        this.userBase = userBase;
        this.userNameRDN = userNameRDN;
    }

    private synchronized DirContext context() throws NamingException {
        if (null == initialDirContext) {

            Hashtable env = new Hashtable(11);

            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
            env.put(Context.PROVIDER_URL, connectionUrl);
            env.put(Context.SECURITY_PRINCIPAL, connectionName);
            env.put(Context.SECURITY_CREDENTIALS, connectionPassword);

            this.initialDirContext = new InitialDirContext(env);
        }
        return initialDirContext;
    }

    /**
     * Remove a project role from a user
     *
     * @param userName username
     * @param project  project name
     *
     * @throws NamingException
     */
    public void removeProjectRole(String userName, String project) throws NamingException {
        removeRole(userName, PROJECT_ROLE_NAME_PREFIX + project);
    }

    /**
     * Remove a role from a user
     *
     * @param userName username
     * @param role     role name
     *
     * @throws NamingException
     */
    public void removeRole(String userName, String role) throws NamingException {
        logger.debug("Obtaining roles for userName: " + userName);

        String roledn = roleNameRDN + "=" + role + "," + roleBase;
        String userDN = userNameRDN + "=" + userName + "," + userBase;


        //find the role, if it exists.
        DirContext dirContext = context();
        Attributes roleAttrs = null;
        try {
            roleAttrs = dirContext.getAttributes(roledn);
            Attribute unique = roleAttrs.get(roleMemberRDN);
            boolean found = false;
            if(null!=unique){
                for (NamingEnumeration a = unique.getAll(); a.hasMore();) {
                    String val = (String) a.next();
                    //logger.debug("checking existing role member: "+val);
                    if (userDN.equals(val)) {
                        logger.debug("Role already exists for user " + userName + ": " + role);
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                logger.debug("Role not found for user " + userName + ": " + role);
                return;
            }
            if (unique.size() > 1) {
                Attributes attrs = new BasicAttributes(true);
                Attribute member = new BasicAttribute(roleMemberRDN);
                member.add(userDN);
                attrs.put(member);
                dirContext.modifyAttributes(roledn, DirContext.REMOVE_ATTRIBUTE, attrs);
                logger.debug("Removed user from role");
            } else {
                //must remove role completely
                dirContext.destroySubcontext(roledn);
                logger.debug("Removed entire role: " + role);
            }
        } catch (NameNotFoundException e) {
            logger.debug("Role not found, no need to remove: " + role, e);
        }
    }

    /**
     * Add a project role to a user
     *
     * @param userName username
     * @param project  name of the project
     *
     * @throws NamingException
     */
    public void addProjectRole(String userName, String project) throws NamingException {
        addRole(userName, PROJECT_ROLE_NAME_PREFIX + project);
    }

    /**
     * Add a role to a user
     *
     * @param userName username
     * @param role     role name
     *
     * @throws NamingException
     */
    public void addRole(String userName, String role) throws NamingException {

        String roledn = roleNameRDN + "=" + role + "," + roleBase;
        String userDN = userNameRDN + "=" + userName + "," + userBase;


        //find the role, if it exists.
        DirContext dirContext = context();
        Attributes roleAttrs;
        try {
            roleAttrs = dirContext.getAttributes(roledn);
            Attribute unique = roleAttrs.get(roleMemberRDN);
            if(null!=unique){
                for (NamingEnumeration a = unique.getAll(); a.hasMore();) {
                    String val = (String) a.next();
                    //logger.debug("checking existing role member: "+val);
                    if (userDN.equals(val)) {
                        logger.debug("Role already exists for user " + userName + ": " + role);
                        return;
                    }
                }
            }
            Attributes attrs = new BasicAttributes(true);
            Attribute member = new BasicAttribute(roleMemberRDN);
            member.add(userDN);
            attrs.put(member);
            dirContext.modifyAttributes(roledn, DirContext.ADD_ATTRIBUTE, attrs);
        } catch (NameNotFoundException e) {
            logger.debug("Role not found: " + role + ", creating it", e);
            roleAttrs = createRole(role, userDN);
        }
        if (null == roleAttrs) {
            throw new RuntimeException("unable to find or create role: " + role);
        }
    }

    /**
     * Set the roles for a user to the given list of roles
     *
     * @param userName name of the user
     * @param roles    array of roles
     *
     * @throws NamingException
     */
    public void setRoles(String userName, String[] roles) throws NamingException {
        Collection currentRoles = getUserRoles(userName);
        List newRoles = Arrays.asList(roles);
        boolean seenProjects = false;
        boolean seenCheck = false;
        //find roles to remove
        for (Iterator i = currentRoles.iterator(); i.hasNext();) {
            String role = (String) i.next();
            if (!newRoles.contains(role)) {
                removeRole(userName, role);
            }
        }
        //find roles to add
        for (Iterator i = newRoles.iterator(); i.hasNext();) {
            String role = (String) i.next();
            if (!currentRoles.contains(role)) {
                addRole(userName, role);
            }
            if (role.matches("^" + PROJECT_ROLE_NAME_PREFIX + ".*$")) {
                seenProjects = true;
            }
            if (RESTRICTED_PROJECTS_ROLE.equals(role)) {
                seenCheck = true;
            }
        }
        if (seenProjects && !seenCheck) {
            addRole(userName, RESTRICTED_PROJECTS_ROLE);
        } else if (!seenProjects && seenCheck) {
            removeRole(userName, RESTRICTED_PROJECTS_ROLE);
        }
    }

    /**
     * Create a new role
     *
     * @param role         name of the role
     * @param uniqueMember initial uniqueMember attribute value
     *
     * @return Attributes for the new Role
     *
     * @throws NamingException
     */
    private Attributes createRole(String role, String uniqueMember) throws NamingException {
        // Create attributes to be associated with the new context
        Attributes attrs = new BasicAttributes(true); // case-ignore
        Attribute objclass = new BasicAttribute("objectclass");

        objclass.add("groupOfUniqueNames");
        attrs.put(objclass);
        Attribute member = new BasicAttribute(roleMemberRDN);
        member.add(uniqueMember);
        attrs.put(member);

        DirContext dirContext = context();
        // Create the context
        dirContext.createSubcontext("cn=" + role + "," + roleBase, attrs);
//        logger.debug("created role " + role + ": " + dirContext.getAttributes("cn=" + role + "," + roleBase));
        return dirContext.getAttributes("cn=" + role + "," + roleBase);
    }

    /**
     * Get the collection of role names for the user
     *
     * @param userName name of the user
     *
     * @return Collection of String
     *
     * @throws NamingException
     */
    public Collection getUserRoles(String userName) throws NamingException {
        logger.debug("Obtaining roles for userName: " + userName);

        // filter expression: all roles with uniqueMember matching user DN
        // (uniqueMember=cn=userName,dc=company,dc=com)
        String filter = "(" + roleMemberRDN + "=" + userNameRDN + "=" + userName + "," + userBase + ")";

        //search directory
        NamingEnumeration roleResults = this.search(roleBase,
                                                    filter,
                                                    new String[]{
                                                        roleMemberRDN
                                                    });
        ArrayList results = new ArrayList();
        while (roleResults != null && roleResults.hasMore()) {

            SearchResult roleResult = (SearchResult) roleResults.next();

            String roleResultName = roleResult.getName();
            if ("".equals(roleResultName)) {
                //logger.debug("ignoring empty result");
                continue;
            }
            String roleResultValue = (roleResultName.split("="))[1];
            results.add(roleResultValue);
        }
        return results;
    }


    /**
     * Get the list of existing roles.
     *
     * @return Collection of String
     *
     * @throws NamingException
     */
    public Collection getAllRoles() throws NamingException {

        String filter = "(" + roleNameRDN + "=*)";

        ArrayList roles = new ArrayList();

        NamingEnumeration results = this.search(roleBase, filter, new String[]{});
        while (results != null && results.hasMore()) {

            SearchResult roleResult = (SearchResult) results.next();

            String roleResultName = roleResult.getName();
            if ("".equals(roleResultName)) {
                continue;
            }

            String roleResultValue = (roleResultName.split("="))[1];

            roles.add(roleResultValue);
        }
        return roles;

    }


    /**
     * Return a Map of usernames to role sets.
     *
     * @return Mapping of usernames (String) to set of roles (Set of String)
     *
     * @throws NamingException
     */
    public Map getUsers() throws NamingException {

        String filter = "(" + roleNameRDN + "=*)";

        HashMap users = new HashMap();

        NamingEnumeration results = this.search(roleBase, filter, new String[]{roleMemberRDN});
        while (results != null && results.hasMore()) {

            SearchResult roleResult = (SearchResult) results.next();

            String roleResultName = roleResult.getName();
            if ("".equals(roleResultName)) {
                continue;
            }

            String roleResultValue = (roleResultName.split("="))[1];

            Attributes roleAttrs = roleResult.getAttributes();

            Attribute roleAttr = roleAttrs.get(roleMemberRDN);
            if(null==roleAttr) {
                continue;
            }
            NamingEnumeration valueEnum = roleAttr.getAll();
            while (valueEnum != null && valueEnum.hasMore()) {
                String value = (String) valueEnum.next();

                String name;
                if (value.endsWith("," + userBase)) {
                    name = value.substring(0, value.length() - userBase.length() - 1);
                    name = name.split("=")[1];
                } else {
                    logger.debug("found unrecognized DN: " + value);
                    continue;
                }

                if (users.containsKey(name)) {
                    HashSet roles = (HashSet) users.get(name);
                    roles.add(roleResultValue);
                } else {
                    HashSet roles = new HashSet();
                    roles.add(roleResultValue);
                    users.put(name, roles);
                }
            }
        }
        return users;

    }


    // search using search base, filter, and declared return attributes
    private NamingEnumeration search(String base, String filter,
                                     String[] returnAttrs)
        throws NamingException {

        SearchControls constraints = new SearchControls();
        constraints.setSearchScope(SearchControls.SUBTREE_SCOPE);
        constraints.setReturningAttributes(returnAttrs);

        // search the directory based on base, filter, and contraints
        //logger.debug("searching, base: " + base + " using filter: " + filter);
        DirContext dirContext = context();
        // get established jndi connection
        return dirContext.search(base, filter, constraints);
    }
}
