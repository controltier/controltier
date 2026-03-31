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
 * EntityManager.java
 * 
 * User: greg
 * Created: Feb 27, 2004 10:20:20 AM
 * $Id: EntityManager.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.entity;


import com.networkgps.itnav.instances.*;
import org.opendepo.depo.map.ClsRef;
import org.opendepo.depo.map.InstanceRef;


/**
 * EntityManager is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface EntityManager {


    void store(PropertyEntity prop) throws EntityManagerException;


    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(ResourceEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(ResourceEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void delete(ResourceEntity res) throws EntityManagerException;

    /**
     * Delete the resource
     *
     * @param res a assembly entity
     *
     * @throws EntityManagerException
     */
    void delete(AssemblyEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(AssemblyEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(AssemblyEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(NodeEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(NodeEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(PackageEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(PackageEntity res) throws EntityManagerException;
    

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(DeploymentEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(DeploymentEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(CommandEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(CommandEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(StatisticEntity res) throws EntityManagerException;

    /**
     * @param res
     *
     * @return
     *
     * @throws EntityManagerException
     */
    InstanceRef create(StatisticEntity res) throws EntityManagerException;

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    void store(SettingEntity res) throws EntityManagerException;

    /**
     * Create a new Setting
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     */
    InstanceRef create(SettingEntity res) throws EntityManagerException;

    /**
     * Store the changes to a class
     *
     * @param res a class entity
     *
     * @throws EntityManagerException
     */
    void store(ClassEntity res) throws EntityManagerException;

    /**
     * Create a new class based on the class entity
     *
     * @param res a class entity
     *
     * @throws EntityManagerException
     */
    ClsRef create(ClassEntity res) throws EntityManagerException;


    /**
     * Create a new class based on the class entity
     *
     * @param res a class entity
     *
     * @throws EntityManagerException
     */
    void delete(ClassEntity res) throws EntityManagerException;

}
