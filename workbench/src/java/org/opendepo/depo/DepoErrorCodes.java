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
// $Id: DepoErrorCodes.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo;

/**
 * DepoErrorCodes defines Depo error codes that can be used to set the <code>errorCodes</code> attribute of an
 * <code>DepoException</code>
 */
public class DepoErrorCodes {
    /**
     * Set when a more detailed error can not be determined.
     */
    public static final int UNKNOWN_ERROR = 0;
    /**
     * Set when a vendor specific error has occured.
     */
    public static final int VENDOR_ERROR = 1;
    /**
     * Set if the API implementation does not support the operation being invoked.
     */
    public static final int NOT_IMPLEMENTED = 2;
    /**
     * Set if URI is invalid
     */
    public static final int INVALID_URI = 3;
    /**
     * Set if operation is not to be supported anymore (i.e. post deprecation).
     */
    public static final int NOT_SUPPORTED = 9;
    /**
     * Set if configuration file or setting has invalid syntax
     */
    public static final int INVALID_CONFIG = 10;


    /**
     * Set if a <code>Database</code> instance can not be located for the provided URI.
     */
    public static final int NO_SUCH_DATABASE = 100;
    /**
     * Set if the <code>Database</code> instance being registered is invalid.
     */
    public static final int INVALID_DATABASE = 101;
    /**
     * Set if the <code>Database</code> driver cannot be loaded.
     */
    public static final int DATABASE_DRIVER_ERROR = 102;

    public static final int DATABASE_NO_SUCH_SERVICE = 103;
    
    
    /**
     * org.opendepo.depo.storedresource series 200-400
     */

    /**
     * Set if the requested <code>StoredCollection</code> could not be located.
     */
    public static final int NO_SUCH_COLLECTION = 200;
    /**
     * Set if the StoredCollection instance is in an invalid state.
     */
    public static final int INVALID_COLLECTION = 201;
    /**
     * Set if the query failed
     */
    public static final int QUERY_PROCESSING_ERROR = 250;

    /**
     * Set if the requested <code>StoredResource</code> could not be located.
     */
    public static final int NO_SUCH_RESOURCE = 300;
    /**
     * Set if the <code>StoredResource</code> provided to an operation is invalid.
     */
    public static final int INVALID_RESOURCE = 301;
    /**
     * Set if the resource type requested is unknown to the API implementation.
     */
    public static final int UNKNOWN_RESOURCE_TYPE = 302;

    public static final int RESOURCE_CONTENT_ERROR = 303;

    public static final int RESOURCE_STORAGE_ERROR = 304;

    /**
     * Set if XUpdate query generation failed
     */
    public static final int XUPDATE_ERROR = 305;
    public static final int UNKNOWN_CONTENT_TYPE = 306;

    public static final int RESOURCE_CONSTRAINT_ERROR = 307;

    /**
     * org.opendepo.depo.map series 400-499
     */

    /**
     * Set if the requested <code>Map</code> could not be located.
     */
    public static final int NO_SUCH_MAP = 400;
    /**
     * Set if the <code>Map</code> is invalid.
     */
    public static final int INVALID_MAP = 401;
    /**
     * Set if the configuration defined by <code>Ontology</code> is invalid.
     */
    public static final int INVALID_MAP_CONFIG = 402;
    /**
     * Set if loading an RDF resource to a map fails
     */
    public static final int MAP_RDF_LOAD_ERROR = 405;
    /**
     * Set if failed creating new map entity
     */
    public static final int MAP_RESOURCE_CREATE_ERROR = 406;
    /**
     * Set if failed updating a map entity
     */
    public static final int MAP_RESOURCE_UPDATE_ERROR = 407;
    /**
     * Set if failed removing a map entity
     */
    public static final int MAP_RESOURCE_DELETE_ERROR = 408;

    /**
     * Set if failed copying a map entity
     */
    public static final int MAP_RESOURCE_COPY_ERROR = 409;

    /**
     * Set if query for entity fails
     */
    public static final int MAP_RESOURCE_QUERY_ERROR = 410;

    /**
     * Set if map serialization fails
     */
    public static final int MAP_SERIALIZATION_ERROR = 415;
    /**
     * Set if failure occurs during a map query
     */
    public static final int MAP_QUERY_ERROR = 420;
    /**
     * Set if the transformation error occurred while processing <code>Map</code>
     */
    public static final int MAP_TRANSFORM_ERROR = 450;
    /**
     * Set if transform type unknown
     */
    public static final int INVALID_REPRESENTATION_TYPE = 451;

    /**
     * Set if a set operation failed
     */
    public static final int MAP_SET_OPERATION_ERROR = 453;

    /**
     * Set if a knowledge-map.xml config operation failed
     */
    public static final int MAP_CONFIG_STATE_ERROR = 454;

    /**
     * Set if a write attempt was mad on a READ ONLY map
     */
    public static final int MAP_READ_ONLY = 455;

    /**
     * org.opendepo.depo.context series 500-599
     */

    /**
     * Set if context is defined with valid context but not defined by any knowledge map
     */
    public static final int NO_SUCH_CONTEXT = 500;
    /**
     * Set if more than one path token exists
     */
    public static final int INVALID_RESOURCE_PATH = 501;
    /*
     * Set if can not store context view data
     */
    public static final int RESOURCE_VIEW_STORAGE_ERROR = 502;


    /**
     * org.opendepo.depo.expand series 600-699
     */
    /*
     * set if XSLT generation failed
     */
    public static final int EXPAND_TRANSFORMATION_ERROR = 650;
    /*
     * Set if template has bad structure
     */
    public static final int EXPAND_PARSING_ERROR = 660;

    /*
     * Set if template has bad expand tags
     */
    public static final int EXPAND_TOKEN_PARSING_ERROR = 661;
    /*
     * Set if template is unknown
     */
    public static final int INVALID_TEMPLATE_TYPE = 601;

    /*
     * Set if template path is inaccessible
     */
    public static final int NO_SUCH_TEMPLATE_PATH = 602;

    /**
     * org.opendepo.depo.property series 700-799
     */
    public static final int INVALID_PROPERTY_FILE = 701;

    /**
     * org.opendepo.services.project series 800-899
     */
    public static final int PROJECT_CREATE_ERROR = 801;

    public static final int PROJECT_REMOVE_ERROR = 802;
    public static final int PROJECT_COPY_ERROR = 803;
    public static final int PROJECT_PAR_ERROR = 811;
    public static final int PROJECT_IMPORT_ERROR = 812;

    /*
     * org.opendepo.services.version series 900-999
     */
    public static final int NO_SUCH_VERSION_HISTORY = 900;
    public static final int NO_SUCH_VERSION = 901;
    public static final int INVALID_VERSION_ID = 902;
    /**
     * Version History is locked
     */
    public static final int VERSION_HISTORY_LOCKED = 903;

    /**
     * Error querying for versin history
     */
    public static final int VERSION_HISTORY_QUERY_FAILED = 904;

    /*
     * org.opendepo.services series 1000-1099
     */

    /*
     * org.opendepo.services.metadata series 1100-1199
     */

    /**
     * A Plugin threw an exception.
     */
    public static final int WORKBENCH_PLUGIN_ERROR = 1110;

    /*
     * org.opendepo.services.crypto series 1200-1299
     */
    public static final int CRYPTO_FACILITY_GENERAL_ERROR = 1200;


}

