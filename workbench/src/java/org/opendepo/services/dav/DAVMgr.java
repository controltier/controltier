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

package org.opendepo.services.dav;


import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.URIException;
import org.apache.commons.httpclient.util.URIUtil;
import org.apache.log4j.Logger;
import org.apache.commons.httpclient.HttpURL;
import org.apache.webdav.lib.WebdavResource;
import org.apache.webdav.lib.WebdavResources;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.par.ParEntry;
import org.opendepo.depo.par.ParOutputStream;
import org.opendepo.depo.storedresource.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;


public class DAVMgr {

    static Logger logger = Logger.getLogger(DAVMgr.class.getName());
    public static final String DAVUSER = DepoConstants.DAV_USER;
    public static final String DAVPASSWD = DepoConstants.DAV_PASSWD;
    public static final String DAV_URI = DepoConstants.DAV_URI;
    public static final String PAR_DAV_ROOT = DepoConstants.PAR_DAV_ROOT;
    public static final boolean AUTHENTICATE = true;
    /**
     * DateFormatter format string for dates
     */
    public static final String DATE_FORMAT = "yyyyMMddHHmmss";

    public DAVMgr() {
    }

    // hasStoredCollection, full uri path
    /**
     * determines existence of a StoredCollection from its collection uri
     *
     * @param collectionUri String representing the uri of the collection
     *
     * @return boolean
     *
     * @throws DepoException
     */
    public boolean hasStoredCollection(String collectionUri) throws DepoException {
        StoredCollection storedCollection = StoredCollection.create(collectionUri, "DAVResource");
        return this.hasStoredCollection(storedCollection);
    }

    // hasStoredCollection, StoredCollection object
    /**
     * determines existence of the StoredCollection
     *
     * @param storedCollection StoredCollection object representing the collection
     *
     * @return boolean
     *
     * @throws DepoException
     */
    public boolean hasStoredCollection(StoredCollection storedCollection) throws DepoException {
        if (!(storedCollection instanceof DAVCollection)) {
            throw new DepoException(DepoErrorCodes.INVALID_COLLECTION, 0,
                                    "Collection  is not a DAVCollection");
        }
        String uri = storedCollection.getName();
        if(!uri.endsWith("/")) {
            uri += "/";
        }

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(uri);
            boolean col = webdavResource.isCollection();
            webdavResource.close();
            return col;
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }

    }


    // hasStoredResource, full uri path
    /**
     * determines existence of a StoredResource from its resource uri
     *
     * @param resourceUri String representing the uri of the resource
     *
     * @return boolean
     *
     * @throws DepoException
     */
    public boolean hasStoredResource(String resourceUri) throws DepoException {
        String colUri = this.getColUri(resourceUri);
        String docKey = this.getDocKey(resourceUri);

        return this.hasStoredResource(docKey, colUri);

    }

    // hasStoredResource, docKey and full collection uri path
    /**
     * determines existence of a StoredResource from its docKey and collection
     *
     * @param docKey String representing the document
     * @param colUri String representing the uri of document's collection
     *
     * @return boolean
     *
     * @throws DepoException
     */
    public boolean hasStoredResource(String docKey, String colUri) throws DepoException {

        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");
        return this.hasStoredResource(storedResource);
    }

    // hasStoredResource, StoredResource object
    /**
     * determines existence of the StoredResource
     *
     * @param storedResource StoredResource object
     *
     * @return boolean
     *
     * @throws DepoException
     */
    public boolean hasStoredResource(StoredResource storedResource) throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0,
                                    "Resource is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();

        logger.debug("hasStoredResource(), docKey: " + "\"" + docKey + "\"");
        logger.debug("hasStoredResource(), colUri: " + "\"" + colUri + "\"");

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(colUri + "/" + docKey);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }
        logger.debug("hasStoredResource(), webdavResource.toString(): " + webdavResource.toString());

        boolean hasRes=false;
        if (webdavResource.getExistence()) {
            logger.debug("hasStoredResource(), webdavResource exists");
            if (webdavResource.isCollection()) {
                logger.debug("hasStoredResource(), webdavResource exists but is a collection");
                hasRes= false;
            }else{
                hasRes= true;
            }
        } else {
            logger.debug("hasStoredResource(), webdavResource does not exist");
            hasRes= false;
        }
        try {
            webdavResource.close();

        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }
        return hasRes;
    }


    // getStoredResource, full uri path and contentType
    /**
     * returns the StoredResource identified by its resource uri and content type
     *
     * @param resourceUri String representing the uri of the resource
     * @param contentType String identifying the content type of the resource
     *
     * @return StoredResource
     *
     * @throws DepoException NO_SUCH_RESOURCE if the resource doesn't exist, INVALID_RESOURCE if the resource is
     *                       actually a collection, or if there is an IO Error.
     */
    public DAVResource getStoredResource(String encodedResourceUri, String contentType)
        throws DepoException {

        String docKey = this.getDocKey(encodedResourceUri);
        String colUri = this.getColUri(encodedResourceUri);

        return this.getStoredResource(docKey, colUri, contentType);
    }

    // getStoredResource, docKey, full collection uri path, contentType
    /**
     * returns the StoredResource identified by its document key, collection, and content type.
     *
     * @param docKey      String identifying the document
     * @param colUri      String representing the uri of the collection
     * @param contentType String identifying the content type of the resource
     *
     * @return StoredResource
     *
     * @throws DepoException NO_SUCH_RESOURCE if the resource doesn't exist, INVALID_RESOURCE if the resource is
     *                       actually a collection, or if there is an IO Error.
     */
    public DAVResource getStoredResource(String encDocKey, String encColUri, String contentType)
        throws DepoException {

        String uri = encColUri + "/" + encDocKey;
        DAVResource storedResource = (DAVResource) StoredResource.create(encDocKey, encColUri, "DAVResource", contentType);
        if (!this.hasStoredResource(storedResource)) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, 0,
                                    "resource " + uri + " does not exist");
        }
        if (this.hasStoredCollection(uri)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "resource " + uri + " exists, but is a StoredCollection");
        }

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(storedResource.getCollection() + "/" + storedResource.getDocKey());

            Object data = this.getMethodData(webdavResource, contentType);
            storedResource.setContents(data);
            long createDate = webdavResource.getCreationDate();
            long modDate = webdavResource.getGetLastModified();
            if (0 == createDate) {
                //WebdavResource doesn't seem to be able to return this value properly
                logger.debug("dav resource creation date: " + createDate + ", setting to modification date: " + modDate);
                createDate = modDate;
            }
            storedResource.setCreationDate(new Date(createDate));
            storedResource.setModificationDate(new Date(modDate));
            storedResource.setContentLength(webdavResource.getGetContentLength());
            String mtype = webdavResource.getGetContentType();
            if ("null".equals(mtype)) {
                mtype = null;
            }
            storedResource.setMimeType(mtype);
            webdavResource.close();
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }

        return storedResource;
    }

    /**
     * returns an InputStream for a resourcce identified by its document key, and collection.
     *
     * @param docKey String identifying the document
     * @param colUri String representing the uri of the collection
     *
     * @return the InputStream for reading the resource
     *
     * @throws DepoException NO_SUCH_RESOURCE if the resource doesn't exist, INVALID_RESOURCE if the resource is
     *                       actually a collection, or if there is an IO Error.
     */
    public InputStream getResourceStream(String docKey, String colUri)
        throws DepoException {

        String uri = colUri + "/" + docKey;
        return getResourceStream(uri);
    }
    public InputStream getResourceStream(String uri) throws DepoException{
        if (!this.hasStoredResource(uri)) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, 0,
                                    "resource " + uri + " does not exist");
        }
        if (this.hasStoredCollection(uri)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "resource " + uri + " exists, but is a StoredCollection");
        }

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(uri);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }
        try {
            return webdavResource.getMethodData();
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, e.getMessage());
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }

    }
    
    /**
     *
     */
    public DAVCollection getStoredCollection(String colUri)
        throws DepoException {

        if (!this.hasStoredCollection(colUri)) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_COLLECTION, 0,
                                    "collection " + colUri + " does not exist");
        }
        if (!colUri.endsWith("/")) {
            colUri = colUri + "/";
        }
        DAVCollection storedCollection = (DAVCollection) StoredCollection.create(colUri, "DAVResource");
        StoredResourceIterator sri = this.getStoredResourceIterator(storedCollection);
        storedCollection.add(sri);

        return storedCollection;

    }


    /**
     * adds the StoredResource w/indicated overwrite flag
     *
     * @param storedResource the StoredResource to add
     * @param input          inputstream to be read for the contents of the resource
     * @param overwrite      boolean indicated whether to overwrite the StoredResource
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean addStoredResource(StoredResource storedResource, InputStream input, boolean overwrite)
        throws DepoException {

        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }

        return this.putStoredResource(storedResource, input, overwrite);
    }

    /**
     * adds the StoredResource w/indicated overwrite flag
     *
     * @param storedResource the StoredResource to add
     * @param overwrite      boolean indicated whether to overwrite the StoredResource
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean addStoredResource(StoredResource storedResource, boolean overwrite)
        throws DepoException {

        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }

        return this.putStoredResource(storedResource, overwrite);
    }

    /**
     * removes the StoredResource identified by its resource uri
     *
     * @param resourceUri String representing the uri of the StoredResource to remove
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean removeStoredResource(String resourceUri)
        throws DepoException {

        String docKey = this.getDocKey(resourceUri);
        String colUri = this.getColUri(resourceUri);

        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");
        return this.removeStoredResource(storedResource);
    }

    /**
     * removes the StoredResource
     *
     * @param storedResource StoredResource to remove
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean removeStoredResource(StoredResource storedResource)
        throws DepoException {

        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }

            boolean val = this.deleteWebdavResource(webdavResource);
            try {
                webdavResource.close();
            } catch (IOException e) {
                logger.debug("IOException closing resource to be removed", e);
            }
            return val;
        } else {
            return false;
        }

    }

    /**
     * gets the length of the StoredResource
     *
     * @param resourceUri uri of the StoredResource
     *
     * @return String          String representing the length of resource ( null if not accessible)
     *
     * @throws DepoException
     */
    public String getContentLength(String resourceUri)
        throws DepoException {

        String docKey = this.getDocKey(resourceUri);
        String colUri = this.getColUri(resourceUri);
        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");

        return this.getContentLength(storedResource);

    }

    /**
     * gets the length of the StoredResource
     *
     * @param StoredResource StoredResource object
     *
     * @return String          String representing the length of resource ( null if not accessible)
     *
     * @throws DepoException
     */
    public String getContentLength(StoredResource storedResource)
        throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
                String len = this.getWebdavResourceContentLength(webdavResource);
                webdavResource.close();
                return len;
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }
        } else {
            logger.error("resource does not exist");
            return null;
        }

    }


    /**
     * gets the MIME type of the StoredResource
     *
     * @param resourceUri uri of the StoredResource
     *
     * @return String          String representing the MIME type, or null
     *
     * @throws DepoException
     */
    public String getMimeType(String resourceUri)
        throws DepoException {

        String docKey = this.getDocKey(resourceUri);
        String colUri = this.getColUri(resourceUri);
        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");

        return this.getMimeType(storedResource);

    }

    /**
     * gets the MIME type of the StoredResource
     *
     * @param StoredResource StoredResource object
     *
     * @return String          String representing the MIME type, or null
     *
     * @throws DepoException
     */
    public String getMimeType(StoredResource storedResource)
        throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
                String ctype = webdavResource.getGetContentType();
                webdavResource.close();
                return ctype;
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }
        } else {
            logger.error("resource does not exist");
            return null;
        }

    }

    /**
     * gets the MIME type of the StoredResource
     *
     * @param resourceUri uri of the StoredResource
     *
     * @return String          String representing the MIME type, or null
     *
     * @throws DepoException
     */
    public boolean isGuessedContentText(String resourceUri)
        throws DepoException {

        String docKey = this.getDocKey(resourceUri);
        String colUri = this.getColUri(resourceUri);
        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");

        return this.isGuessedContentText(storedResource);

    }

    public static HashSet textFileExtensions = new HashSet(Arrays.asList(new String[]{
        "txt",
        "xml",
        "rdf",
        "rdfs",
        "conf",
        "properties",
        "sh",
        "pl",
        "pm",
        "java",
        "py",
        "template",
        "text"
    }));

    static{
        String ext = DepoConstants.DAV_TEXT_FILE_EXTENSIONS;

        if ( null != ext && ! "".equals(ext) ) {
           String[] add = ext.split(",\\s*");
           textFileExtensions.addAll(Arrays.asList(add));
        }
    }

    /**
     * gets the MIME type of the StoredResource
     *
     * @param StoredResource StoredResource object
     *
     * @return String          String representing the MIME type, or null
     *
     * @throws DepoException
     */
    public boolean isGuessedContentText(StoredResource storedResource)
        throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();

        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            String mime = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
                mime = webdavResource.getGetContentType();
                webdavResource.close();
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }
            if (mime.startsWith("text")) {
                return true;
            }
            int dot = docKey.lastIndexOf(".");
            if (dot >= 0 && dot < docKey.length() - 1) {
                String ext = docKey.substring(docKey.lastIndexOf(".") + 1).toLowerCase();
                if (textFileExtensions.contains(ext)) {
                    return true;
                }
            }
        }
        return false;

    }

    /**
     * gets the MIME type of the StoredResource
     *
     * @param StoredResource StoredResource object
     *
     * @return String          String representing the MIME type, or null
     *
     * @throws DepoException
     */
    public static boolean isGuessedContentText(DAVResource storedResource)
        throws DepoException {
        if (storedResource == null) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();

        String mime = storedResource.getMimeType();
        if (null != mime && mime.startsWith("text")) {
            return true;
        }
        int dot = docKey.lastIndexOf(".");
        if (dot >= 0 && dot < docKey.length() - 1) {
            String ext = docKey.substring(docKey.lastIndexOf(".") + 1).toLowerCase();
            if (textFileExtensions.contains(ext)) {
                return true;
            }
        }
        return false;

    }

    /**
     * Returns true if the given webdav URI is valid.
     * @param uri
     * @return
     */
    public static boolean isValidURI(final String uri){

        HttpURL httpURL = null;
        try {
            if (AUTHENTICATE) {
                URL url = null;
                try {
                    url = new URL(uri);
                } catch (MalformedURLException e) {
                    return false;
                }
                String davHost = url.getHost();
                int davPort = url.getPort();
                String davPath = url.getPath();
                String bigUrl = "http://" + DAVUSER + ":" + DAVPASSWD + "@" + davHost + ":" + davPort + davPath;
                httpURL = new HttpURL(bigUrl.toCharArray());
            } else {
                httpURL = new HttpURL(uri.toCharArray());
            }
            return true;
        } catch (URIException e) {
            return false;
        }
    }
    /**
     * encodes a uri string.  Will encode any encountered character in the DAV_ENCODING_CHARS string
     * (constant derived from dav.storedresource.encoding.chars in runtime.properties).
     *
     * @param uri  String containing URI to encode
     *
     * @return String     String encoded uri
     *
     */
     public static String encode(String uri) {
        String encodedUri = null;
        try {
            String path = URIUtil.getFromPath(uri);
            String pref = uri.substring(0,uri.length()-path.length());
            if (null != DepoConstants.DAV_ENCODING_CHARSET && "".equals(DepoConstants.DAV_ENCODING_CHARSET.trim())) {
                encodedUri = pref + URIUtil.encodePathQuery(path, DepoConstants.DAV_ENCODING_CHARSET);
            } else {
                //use default charset for locale/platform
                encodedUri = pref + URIUtil.encodePathQuery(path);
            }
        } catch (URIException e) {
           // if there is a problem with encoding, we log an error and preserve original string.
           logger.error("encode(), unable to encode uri: " + uri);
           encodedUri = uri;
        }
  
        return encodedUri;
     }


    /**
     * decodes a uri string.  Will decode any character that is encoded
     *
     * @param String uri
     *
     * @return String     String encoded uri
     *
     */
    public static String decode(String encodedUri) {
 
       String uri = null;
       try {
           String path = URIUtil.getFromPath(encodedUri);
           String pref = encodedUri.substring(0, encodedUri.length() - path.length());
           if (null != DepoConstants.DAV_ENCODING_CHARSET && "".equals(DepoConstants.DAV_ENCODING_CHARSET.trim())) {
               uri = pref + URIUtil.decode(path, DepoConstants.DAV_ENCODING_CHARSET);
           } else {
               //use default charset for locale/platform
               uri = pref + URIUtil.decode(path);
           }
       } catch (URIException e) {
          uri = encodedUri;
       }
 
       return uri;
    }


    /**
     * gets the modify time of the StoredResource
     *
     * @param resourceUri uri of the StoredResource
     *
     * @return String          String representing the modify time of resource ( null if not accessible)
     *
     * @throws DepoException
     */
    public String getModifyDate(String resourceUri)
        throws DepoException {
        String docKey = this.getDocKey(resourceUri);
        String colUri = this.getColUri(resourceUri);
        StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");
        return this.getModifyDate(storedResource);
    }

    /**
     * gets the modify time of the StoredResource
     *
     * @param resourceUri StoredResource object
     *
     * @return String          String representing the modify time of resource ( null if not accessible), formatted by
     *         the format string {@link #DATE_FORMAT}.
     *
     * @throws DepoException
     */
    public String getModifyDate(StoredResource storedResource)
        throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
                String d = this.getWebdavResourceModifyDate(webdavResource);
                webdavResource.close();
                return d;
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }
        } else {
            logger.error("resource does not exist");
            return null;
        }

    }

    /**
     * gets the modify time of the StoredResource
     *
     * @param resourceUri StoredResource object
     *
     * @return String          String representing the modify time of resource ( null if not accessible), formatted by
     *         the format string {@link #DATE_FORMAT}.
     *
     * @throws DepoException
     */
    public Date getModifyDateDate(StoredResource storedResource)
        throws DepoException {
        if (!(storedResource instanceof DAVResource)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredResource  is not a DAVResource");
        }
        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        if (this.hasStoredResource(storedResource)) {
            WebdavResource webdavResource = null;
            try {
                webdavResource = this.getWebdavResource(colUri + "/" + docKey);
                Date d = this.getWebdavResourceModifyDateDate(webdavResource);
                webdavResource.close();
                return d;
            } catch (IOException e) {
                throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                        e.getMessage());
            }
        } else {
            logger.error("resource does not exist");
            return null;
        }

    }

    private String getWebdavResourceModifyDate(WebdavResource webdavResource) {
        DateFormat formatter = new SimpleDateFormat(DATE_FORMAT);

        long time = webdavResource.getGetLastModified();
        Date date = new Date(time);
        String dt = formatter.format(date);

        logger.debug("modify time of webdavResource is " + dt);
        return dt;

    }

    private Date getWebdavResourceModifyDateDate(WebdavResource webdavResource) {
        long time = webdavResource.getGetLastModified();
        Date date = new Date(time);

        logger.debug("modify time of webdavResource is " + date);
        return date;

    }

    private String getWebdavResourceContentLength(WebdavResource webdavResource) {

        long length = webdavResource.getGetContentLength();
        logger.debug("length of webdavResource is " + length);
        return Long.toString(length);
    }

    /**
     * removes the StoredCollection identified by its uri
     *
     * @param collectionUri String reprensenting the uri of the collection
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean removeStoredCollection(String collectionUri) throws DepoException {

        StoredCollection storedCollection = StoredCollection.create(collectionUri, "DAVResource");
        return this.removeStoredCollection(storedCollection);
    }

    /**
     * removes the StoredCollection
     *
     * @param storedCollection StoredCollection to remove
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean removeStoredCollection(StoredCollection storedCollection)
        throws DepoException {

        if (!(storedCollection instanceof DAVCollection)) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "StoredCollection is not a DAVCollection");
        }

        String colUri = storedCollection.getName();
        if (!colUri.endsWith("/")) {
            colUri += "/";
        }
        if (!this.hasStoredCollection(storedCollection)) {
            if (this.hasStoredResource(colUri)) {
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                        "cannot remove collection " + colUri + " since it is a StoredResource");
            }
            return false;
        }

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(colUri);
            boolean del = this.deleteWebdavResource(webdavResource);
            webdavResource.close();
            return del;
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }


    }

    /**
     * adds the StoredCollection identified by its uri
     *
     * @param collectionUri String reprensenting the uri of the collection
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean addStoredCollection(String collectionUri) throws DepoException {

        StoredCollection storedCollection = StoredCollection.create(collectionUri, "DAVResource");
        return this.addStoredCollection(storedCollection);
    }

    /**
     * adds the StoredCollection
     *
     * @param storedCollection StoredCollection to add
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean addStoredCollection(StoredCollection storedCollection)
        throws DepoException {

        if (!(storedCollection instanceof DAVCollection)) {
            throw new DepoException(DepoErrorCodes.INVALID_COLLECTION, 0,
                                    "Collection  is not a DAVCollection");
        }

        String colUri = storedCollection.getName();
        logger.debug("entering w/colUri " + colUri);

        while (colUri.endsWith("/")) {
            //remove trailing / character for testing and getting parent collection URI
            colUri = colUri.substring(0, colUri.length() - 1);
        }
        if (colUri.equals(DAVMgr.encode(DAV_URI))) {
            return this.hasStoredCollection(DAVMgr.encode(DAV_URI));
        }

        String parentColUri = this.getColUri(colUri);
        logger.debug("entering w/parentColUri " + parentColUri);

        if (!this.hasStoredCollection(parentColUri)) {
            logger.debug("parentColUri " + parentColUri + " DOES NOT exist");
            if (!this.addRunningStoredCollections(parentColUri)) {
                return false;
            }
        } else {
            logger.debug("parentColUri " + parentColUri + " DOES exist");
        }

        WebdavResource webdavResource = null;
        try {
            webdavResource = this.getWebdavResource(colUri+"/");
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }

        boolean addcolStatus = false;
        try {
            boolean exists = webdavResource.exists();
            boolean isCollection = webdavResource.isCollection();
            if (exists && isCollection) {
               logger.info("webdav resource is a collection and already exists");
               return true;
            }
            if (exists) {
               logger.error("webdav resource exists and is not a collection"); 
               return false;
            }
            addcolStatus = webdavResource.mkcolMethod();
            webdavResource.close();
        } catch (HttpException e) {
            // already exists i think
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0, e.getMessage());
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0, e.getMessage());
        }
        return addcolStatus;
    }

    // add collections referenced in ColUri after DAV_URI
    private boolean addRunningStoredCollections(String colUri) throws DepoException {
        logger.debug("entering with colUri " + colUri);
        final String encoded_base = DAVMgr.encode(DAV_URI);
        if (!colUri.startsWith(encoded_base)) {
            String msg = "uri " + colUri + " does not start with " + encoded_base;
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, msg);
        }
        boolean success = false;
        logger.debug("tokenizing colUri");
        String path = colUri.substring(encoded_base.length());
        String[] pathTokens = path.split("/");
        StringBuffer pathBuffer = new StringBuffer(encoded_base);
        for (int p = 0; p < pathTokens.length; p++) {
            String pathToken = pathTokens[p];
            if ("".equals(pathToken) || null == pathToken) {
                continue;
            }
            pathBuffer.append("/").append(pathToken);
            logger.debug("running with path/adding " + pathBuffer.toString());
            success = this.addStoredCollection(pathBuffer.toString());
            if (!success) {
                logger.error("Unable to add rColUri " + pathBuffer.toString());
                break;
            }
        }

        return success;
    }


    /**
     * make a recursive copy from sourceUri to targetPath
     */
    public void recursiveCopy(String sourceUri, String targetPath)
        throws DepoException {

       logger.debug("recursiveCopy(), entering with sourceUri: " + sourceUri + " targetPath: " + targetPath);
 

       String encodedSourceUri = DAVMgr.encode(sourceUri);

      
       WebdavResource sourceWdr = null;
       try {
          sourceWdr = getWebdavResource(encodedSourceUri);
       } catch (IOException e) {
          throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Caught IOException, unable to get webdavResource for : " + encodedSourceUri);
       }

       WebdavResource targetWdr = null;

       if (! sourceWdr.isCollection() ) {
          InputStream sourceInputStream = null;
          try {
             sourceInputStream = sourceWdr.getMethodData();
          } catch (HttpException e) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                       "Caught HTTPException, unable to get InputStream for : " + encodedSourceUri);
          } catch (IOException e) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                       "Caught IOException, unable to get InputStream for : " + encodedSourceUri);
          }
          

          try {
             targetWdr = this.getWebdavResource(DAVMgr.encode(DAV_URI + targetPath));
          } catch (IOException e) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Caught IOException, unable to get webdavResource for : " + targetPath);
          }

          boolean fileCopyStatus = false;
          try {
              logger.debug("recursiveCopy(), putMethod on: " + targetWdr.toString());
              fileCopyStatus = targetWdr.putMethod(sourceInputStream);
              targetWdr.close();
              sourceWdr.close();
          } catch (HttpException e) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Caught HTTPException, unable to apply putMethod to: " + targetPath);
          } catch (IOException e) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Caught IOException, unable to apply putMethod to: " + targetPath);
          }
          if (! fileCopyStatus ) {
             throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "negative return status from putMethod for: " + targetPath);
          }
          return;
       }

       try {
           targetWdr = this.getWebdavResource(DAVMgr.encode(DAV_URI + targetPath));
       } catch (IOException e) {
          throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Caught IOException, unable to get webdavResource for : " + targetPath);
       }

       logger.debug("recursiveCopy(), " + targetWdr.toString() + " is a collection, creating");
       try {
          if (! targetWdr.mkcolMethod()) {
             //throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                 //"unable to create collection: " + targetPath);
          }
           targetWdr.close();
       } catch (HttpException e) {
          throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                 "Caught HTTPException, unable to create collection: " + targetPath);
       } catch (IOException e) {
          throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                 "Caught IOException, unable to create collection: " + targetPath);
       }

       WebdavResources sourceWdrs = null;

       try {
          logger.debug("recursiveCopy(), " + sourceWdr.toString() + " getting child resources");
          sourceWdrs = sourceWdr.getChildResources();
           sourceWdr.close();
       } catch (HttpException e) {
          throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                  "caught HttpException, cannot get child resources for uri: " +  sourceUri + "error: " + e.getMessage());
       } catch (IOException e) {
          throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                  "caught IOException, cannot get child resources for uri: " +  sourceUri + "error: " + e.getMessage());
       }

       Enumeration sourceEnum = sourceWdrs.getResources();
       while (sourceEnum.hasMoreElements()) {
         WebdavResource cwdr = (WebdavResource) sourceEnum.nextElement();
         logger.debug("recursiveCopy(), child resource: " + cwdr.toString());
         String recursiveEncodedSourceUri = null;
         try {
            recursiveEncodedSourceUri = DAVMgr.encode(getExternalUri(cwdr));
            logger.debug("recursiveCopy(), child resource encodedUri: " + recursiveEncodedSourceUri);
             cwdr.close();
         } catch (MalformedURLException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    "caught MalformedURLException, unable to encode: " + cwdr.toString() + "error: " + e.getMessage());
         } catch (IOException e) {
             throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                     "caught IOException, cannot close child resource: " + sourceUri + "error: "
                                     + e.getMessage());
         }
         String recursiveEncodedTargetPath = targetPath + "/" + DAVMgr.encode(cwdr.getDisplayName());
         logger.debug("recursiveCopy(), calling myself w/: " + recursiveEncodedSourceUri + " and: " + recursiveEncodedTargetPath);
         recursiveCopy(recursiveEncodedSourceUri, recursiveEncodedTargetPath);
       }
    }

    /**
     * copys a StoredCollection
     *
     * @param srcColUri String representing the uri of the collection to copy
     * @param path      String representing the path of the destination collection
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean copyStoredCollection(String srcColUri, String path)
        throws DepoException {
        logger.debug("entering copyStoredCollection(String, String)");
        return this.copyStoredCollection(srcColUri, path, false);
    }

    /**
     * copys a StoredCollection
     *
     * @param srcColUri String representing the uri of the collection to copy
     * @param path      String representing the path of the destination collection
     * @param overwrite boolean determining whether to overwrite destination collection if it exists
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean copyStoredCollection(String srcColUri, String path, boolean overwrite)
        throws DepoException {

        logger.debug("entering copyStoredCollection(String, String, boolean)");
        StoredCollection srcCol = StoredCollection.create(srcColUri, "DAVResource");

        return this.copyStoredCollection(srcCol, path, overwrite);

    }


    /**
     * copys a StoredCollection
     *
     * @param srcCol    StoredCollection to copy
     * @param dstCol    StoredCollection destination
     * @param overwrite boolean determining whether to overwrite destination collection if it exists
     *
     * @return boolean         true if successful
     *
     * @throws DepoException
     */
    public boolean copyStoredCollection(StoredCollection srcCol, String path, boolean overwrite)
        throws DepoException {

        logger.debug("entering copyStoredCollection(StoredCollection, StoredCollection, boolean)");
        String srcColUri = srcCol.getName();
        if (!srcColUri.endsWith("/")) {
            srcColUri += "/";
        }
        if (!this.hasStoredCollection(srcColUri)) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "collection " + srcColUri + " does not exist, cannot copy");
        }
        if (!path.endsWith("/")) {
            path += "/";
        }
        String dstColUri = DAVMgr.encode(DAV_URI + path);
        if (this.hasStoredCollection(dstColUri)) {
            if (!overwrite) {
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                        "collection " + dstColUri + " already exists, cannot copy");
            }
        } else if (!this.addStoredCollection(dstColUri)) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                                    "Unable to create collection: " + dstColUri);
        }

        WebdavResource srcWebdavResource = null;
        try {
            srcWebdavResource = this.getWebdavResource(srcColUri);
            boolean copy = this.copyWebdavResource(srcWebdavResource, path);
            srcWebdavResource.close();
            return copy;
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }


    }

    /**
     * like a file tree walk, we do a dav tree walk and write to provided JarOutputStream as we go.  This is a recursive
     * method.
     *
     * @param uri         URI of the DAV item to place in the jar, collection uris must end in /
     * @param jos         the JarOutputStream
     * @param destDavPath relative path from the base of the zip tree to place all entries
     * @param srcDavUri   base URI of a DAV collection serving as the base for reading items
     *
     * @throws DepoException
     * @throws IOException
     */
    public void jarWalk(String uri, JarOutputStream jos, String destDavPath, String srcDavUri)
        throws DepoException, IOException {
        //XXX: this method and parWalk could be refactored into a Visitor pattern
        logger.debug("jarWalk(), entering with uri " + uri);

        WebdavResource wdr = this.getWebdavResource(DAVMgr.encode(uri));

        String eUri = null;
        try {
            eUri = this.getExternalUri(wdr);
        } catch (MalformedURLException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }
        eUri = DAVMgr.encode(eUri);

        String esrcUri = null;
        try {
            esrcUri = this.getExternalUri(this.getWebdavResource(DAVMgr.encode(srcDavUri)));
        } catch (MalformedURLException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }
        esrcUri = DAVMgr.encode(esrcUri);

        if (!wdr.isCollection()) {
            logger.debug("eUri " + eUri + " IS NOT a collection");
            final long len = wdr.getGetContentLength();
            final InputStream is = wdr.getMethodData();
            final String relPath = destDavPath + eUri.substring(esrcUri.length());
            final JarEntry pe = new JarEntry(relPath);
            jos.putNextEntry(pe);
            final byte[] buf = new byte[65535];

            int read= is.read(buf);
            long total=0;
            while(read>=0){

                if(read>0){
                    jos.write(buf, 0, read);
                    total+=read;
                }
                read = is.read(buf);
            }
            wdr.close();

            if (total != len) {
                throw new IOException("Error writing DAV resource to Jar: " +
                        "content length did not match data actually read. " +
                        "Content-Length: " + len + ", data read: " + total +
                    ", uri: " + eUri);
            }
//            jos.write(bContents);
//
//            StoredResource sr = getStoredResource(eUri, "BINARY");
//            byte[] bContents;
//            if (sr.getContents() instanceof byte[]) {
//                bContents = (byte[]) sr.getContents();
//            } else if (sr.getContents() instanceof String) {
//                bContents = ((String) sr.getContents()).getBytes();
//            } else {
//                throw new ClassCastException();
//            }
            return;
        }
        logger.debug("eUri " + eUri + " IS a collection");

        String relPath = destDavPath + eUri.substring(esrcUri.length()) ;
        if(!relPath.endsWith("/")) {
            relPath += "/";
        }
        if (!"/".equals(relPath)) {
            JarEntry pe = new JarEntry(relPath);
            jos.putNextEntry(pe);
        }

        WebdavResources wdrs = null;
        try {
            logger.debug("getting children as a WebdavResources object");
            wdrs = wdr.getChildResources();
        } catch (HttpException e) {
            wdr.close();
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }

        logger.debug("getting Enumeration of WebdavResources object");
        Enumeration childEnum = wdrs.getResources();
        while (childEnum.hasMoreElements()) {
            logger.debug("getting child WebdavResource");
            WebdavResource cwdr = (WebdavResource) childEnum.nextElement();
            String eCUri = null;
            try {
                eCUri = this.getExternalUri(cwdr);
            } catch (MalformedURLException e) {
                wdr.close();
                throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
            }
            logger.debug("eCUri is " + eCUri);
            if(cwdr.isCollection() && !eCUri.endsWith("/")) {
                eCUri += "/";
            }
            jarWalk(eCUri, jos, destDavPath, srcDavUri);
        }
        wdr.close();
    }

    /**
     * Add a single resource/collection to the ParOutputStream from DAV.
     * @param uri uri of DAV resource
     * @param pos par output stream
     * @throws IOException
     * @throws DepoException
     */
    public void addDAVResource(String uri, ParOutputStream pos, String path) throws IOException, DepoException {

        String encodedUri = DAVMgr.encode(uri);
        WebdavResource wdr = this.getWebdavResource(encodedUri);


        if (!wdr.isCollection()) {
            logger.debug("encodedUri " + encodedUri + " IS NOT a collection");
            long len = wdr.getGetContentLength();
            InputStream is = wdr.getMethodData();
            ParEntry pe = new ParEntry(path);
            pos.putNextEntry(pe);
            byte[] buf = new byte[65535];
            long total=0;
            int i = is.read(buf);
            while(i>=0){

                if(i>0){
                    pos.write(buf, 0, i);
                    total+=i;
                }
                i = is.read(buf);
            }
            wdr.close();
            if(total!=len ){
                throw new IOException(
                    "Error writing DAV resource to PAR: content length did not match data actually read.  Content-Length: "
                    + len
                    + ", data read: "
                    + total);
            }

        }else{

            if (!"/".equals(path)) {
                ParEntry pe = new ParEntry(path);
                pos.putNextEntry(pe);
            }
            wdr.close();

        }
    }
    /**
     * like a file tree walk, we do a dav tree walk and write to provided ParOutputStream as we go.  This is a recursive
     * method.
     */
    public void parWalk(String uri, ParOutputStream pos)
        throws DepoException, IOException {
        parWalk(uri, pos, null);
    }

    /**
     * like a file tree walk, we do a dav tree walk and write to provided ParOutputStream as we go.  This is a recursive
     * method.
     * @param uri the base URI of the DAV path to begin walking
     * @param pos the ParOutputStream to add resources to
     * @param exclude a Collection of paths to exclude from the outputstream
     */
    public void parWalk(String uri, ParOutputStream pos, Collection exclude)
        throws DepoException, IOException {
         parWalk(uri, pos, exclude, null);
    }

    /**
     * like a file tree walk, we do a dav tree walk and write to provided ParOutputStream as we go.  This is a recursive
     * method.
     * @param uri the base URI of the DAV path to begin walking, or path of resource to add
     * @param pos the ParOutputStream to add resources to
     * @param exclude a Collection of paths to exclude from the outputstream
     * @param rename a Map from a path to a new pathname for files to be renamed.
     */
    public void parWalk(String uri, ParOutputStream pos, Collection exclude, Map rename)
        throws DepoException, IOException {

        logger.debug("parWalk(), entering with uri " + uri);

        String encodedUri = DAVMgr.encode(uri);
        WebdavResource wdr = this.getWebdavResource(encodedUri);
        try {
            encodedUri = this.getExternalUri(wdr);
        } catch (MalformedURLException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }
        encodedUri = DAVMgr.encode(encodedUri);

        String edavUri = null;
        try {
            edavUri = this.getExternalUri(this.getWebdavResource(DAVMgr.encode(DAV_URI)));
        } catch (MalformedURLException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }
        edavUri = DAVMgr.encode(edavUri);


        if (!wdr.isCollection()) {
            logger.debug("encodedUri " + encodedUri + " IS NOT a collection");
            long len = wdr.getGetContentLength();
            InputStream is = wdr.getMethodData();
            String relPath = PAR_DAV_ROOT + encodedUri.substring(edavUri.length());
            String test = encodedUri.substring(edavUri.length());
            String outname = DAVMgr.decode(relPath);
            if(null!=rename && rename.containsKey(test)){
                outname = (String) rename.get(test);
                outname = PAR_DAV_ROOT + outname;
            }
            ParEntry pe = new ParEntry(outname);
            pos.putNextEntry(pe);
            byte[] buf = new byte[65535];

            int read = is.read(buf);
            long total=0;
            while (read>=0) {

                if (read > 0) {
                    pos.write(buf, 0, read);
                    total+=read;
                }
                read = is.read(buf);
            }
            wdr.close();
            if (total != len) {
                throw new IOException("Error writing DAV resource to PAR: content length did not match data actually read.  Content-Length: "
                                      + len
                                      + ", data read: "
                                      + total);
            }
            return;
        }
        logger.debug("encodedUri " + encodedUri + " IS a collection");

        String relPath = PAR_DAV_ROOT + encodedUri.substring(edavUri.length()) ;
        if(!relPath.endsWith("/")) {
            relPath += "/";
        }
        if (!"/".equals(relPath)) {
            ParEntry pe = new ParEntry(relPath);
            pos.putNextEntry(pe);
        }

        WebdavResources wdrs = null;
        try {
            logger.debug("getting children as a WebdavResources object");
            wdrs = wdr.getChildResources();
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
        }

        logger.debug("getting Enumeration of WebdavResources object");
        Enumeration childEnum = wdrs.getResources();
        wdr.close();
        while (childEnum.hasMoreElements()) {
            logger.debug("getting child WebdavResource");
            WebdavResource cwdr = (WebdavResource) childEnum.nextElement();
            String eCUri = null;
            try {
                eCUri = this.getExternalUri(cwdr);
            } catch (MalformedURLException e) {
                throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
            }
            cwdr.close();
            if (cwdr.isCollection() && !eCUri.endsWith("/")) {
                eCUri += "/";
            }
            logger.debug("eCUri is " + eCUri);
            if(null!=exclude){
                String path = eCUri.substring(edavUri.length());

                if(exclude.contains(path)){
                    continue;
                }
            }
            parWalk(eCUri, pos, exclude, rename);
        }
    }


    private StoredResourceIterator getStoredResourceIterator(StoredCollection storedCollection)
        throws DepoException {


        String colUri = storedCollection.getName();

        logger.debug("storedCollection name is " + colUri);

        WebdavResource webdavResource = null;

        try {
            webdavResource = this.getWebdavResource(colUri);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }


        WebdavResources childdavResources = null;
        try {
            logger.debug("getting child resources");
            childdavResources = webdavResource.getChildResources();
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage(),e);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage(),e);
        }

        logger.debug("enumerating child resources");
        Enumeration childEnum = childdavResources.getResources();

        ArrayList vector = new ArrayList();
        while (childEnum.hasMoreElements()) {

            logger.debug("getting enumerated resource");

            WebdavResource childdavResource = (WebdavResource) childEnum.nextElement();
            String resourceUri = childdavResource.getDisplayName();
            logger.debug("resourceUri is " + resourceUri);
            String docKey = this.getDocKey(resourceUri);
            logger.debug("docKey is " + docKey);
            logger.debug("creating storedResource");
            StoredResource storedResource = StoredResource.create(docKey, colUri, "DAVResource");
            String mtype = childdavResource.getGetContentType();
            if ("null".equals(mtype)) {
                mtype = null;
            }
            ((DAVResource) storedResource).setMimeType(mtype);
            ((DAVResource) storedResource).setContentLength(childdavResource.getGetContentLength());
            ((DAVResource) storedResource).setModificationDate(new Date(childdavResource.getGetLastModified()));
            ((DAVResource) storedResource).setActuallyCollection(childdavResource.isCollection());
            logger.debug("adding storedResource");
            vector.add(storedResource);
        }
        try {
            webdavResource.close();
        } catch (IOException e) {
            logger.debug("IOException closing dav resource", e);
        }

        logger.debug("returning StoredResourceIterator");
        return StoredResourceIterator.create(vector.iterator(), "DAVResource");

    }

    /**
     * Copy a stored resource to the given collection with dockey
     * @param srcResUri URI to the source resource
     * @param dockey Name of doc
     * @param collUri Collection where doc should be created
     * @param overwrite specifies to copy even if one exists
     * @throws DepoException
     */
    public void copyStoredResourceAlt(final String srcResUri,
                                       final String dockey, final String collUri, boolean overwrite)
            throws DepoException {
        copyStoredResourceAlt(srcResUri, dockey, collUri, dockey, overwrite);
    }

    /**
     * Copy a stored resource to the given collection with a new dockey
     * @param srcResUri URI to the source resource
     * @param dockey Name of doc
     * @param collUri Collection where doc should be created
     * @param newDockey New copy name
     * @param overwrite specifies to copy even if one exists
     * @throws DepoException
     */
    public void copyStoredResourceAlt(final String srcResUri,
                                      final String dockey, final String collUri, final String newDockey, boolean overwrite)
        throws DepoException {
        final DAVResource res = getStoredResource(srcResUri, "TEXT");
        if (res.getDocKey().equals(newDockey) && res.getCollection().equals(collUri)) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0,
                    "can't copy resource to itself: " + srcResUri);
        }
        final String content = (String) res.getContents();
        final DAVResource dstRes = new DAVResource(newDockey, collUri, "TEXT");
        if (!hasStoredResource(dstRes) || overwrite) {
            if (!addStoredResource(dstRes,
                    new ByteArrayInputStream(content.getBytes()), overwrite)) {
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR,
                        "Could not store DAV resource: " + dstRes.toString());
            }
        }

    }

    /**
     * Copy a resource to a given path (server-relative).
     *
     * @param webdavResource the source resource
     * @param path           the destination path on the server.
     */
    private boolean copyWebdavResource(WebdavResource webdavResource, String path)
        throws DepoException {

        boolean copycolStatus = false;
        try {
            webdavResource.setOverwrite(true);
            copycolStatus = webdavResource.copyMethod(path);
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage(),e);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage(),e);
        }

        logger.debug("copyStatus " + copycolStatus);
        return true;

        //return copycolStatus;
    }

    /**
     * gets data from jakarta slide's WebdavResource.
     */
    private Object getMethodData(WebdavResource webdavResource, String contentType)
        throws DepoException {

        Object data = null;
        try {
            if (contentType.equals("TEXT")) {
                data = (Object) webdavResource.getMethodDataAsString();
            } else if (contentType.equals("BINARY")) {
                data = (Object) getByteStreamFromWebdavResource(webdavResource);
            } else {
                throw new DepoException(DepoErrorCodes.UNKNOWN_CONTENT_TYPE, 0,
                                        "invalid content type " + contentType);
            }
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, e.getMessage(),e);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, e.getMessage(),e);
        }

        return data;
    }

    /**
     * returns a byte array from jakarta slide's WebdavResource.
     */
    private byte[] getByteStreamFromWebdavResource(WebdavResource webdavResource)
        throws IOException {

        byte[] contents = null;
        try {
            long len = webdavResource.getGetContentLength();
            InputStream inputStream = webdavResource.getMethodData();
            ByteArrayOutputStream baos = new ByteArrayOutputStream(65535);
            byte[] buf = new byte[65535];
            long total = 0;

            int i = inputStream.read(buf);
            while (i >= 0) {

                if (i > 0) {
                    baos.write(buf, 0, i);
                    total+=i;
                }
                i = inputStream.read(buf);
            }

            if (total != len) {
                throw new IOException("Error get DAV resource data: content length did not match data actually read.  Content-Length: "
                                      + len
                                      + ", data read: "
                                      + total);
            }
            contents = baos.toByteArray();
            inputStream.close();
        } catch (HttpException e) {
            logger.error("Caught HttpException, throwing IOException");
            throw new IOException(e.getMessage());
        }
        return contents;
    }

    /**
     * returns a jakarta slide WebdavResource based on its identifying uri String
     */
    private WebdavResource getWebdavResource(String encodedUri)
        throws DepoException, IOException {

        HttpURL httpURL = this.getHttpURL(encodedUri, AUTHENTICATE);

        WebdavResource webdavResource = null;
        try {
            webdavResource = new WebdavResource(httpURL);
        } catch (HttpException e) {
            logger.error("getWebdavResource(), Caught HttpException: " + e.getMessage() + 
                         ", uri: " + encodedUri + ", reasonCode: " + e.getReasonCode() + ", throwing DepoException");
            throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage(),e);
        }
        return webdavResource;

    }

    /**
     * writes data onto dav store identified by its StoredResource.  overwrite's only if overwrite flag is set to true.
     */
    private boolean putStoredResource(StoredResource storedResource, InputStream input, boolean overwrite)
        throws DepoException {

        logger.debug("putStoredResource(), entering");

        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        String contentType = storedResource.getContentType();

        logger.debug("docKey: " + docKey);
        logger.debug("colUri: " + colUri);
        logger.debug("contentType: " + contentType);

        WebdavResource webdavResource = null;
        try {
            logger.debug("creating a webdavResource for " + colUri + "/" + docKey);
            webdavResource = this.getWebdavResource(colUri + "/" + docKey);
        } catch (IOException e) {
            logger.error("putStoredResource(), Caught IOException: " + e.getMessage() + ", colUri: " + 
                          colUri +  ", throwing DepoException");
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage(),e);
        }

        if (!overwrite) {
            if (webdavResource.getExistence()) {
                return false;
            }
        }

        logger.debug("calling putWebdavResource()");
        return this.putWebdavResource(webdavResource, input);
    }

    /**
     * writes data onto dav store identified by its StoredResource.  overwrite's only if overwrite flag is set to true.
     */
    private boolean putStoredResource(StoredResource storedResource, boolean overwrite)
        throws DepoException {

        logger.debug("putStoredResource(), entering");

        String docKey = storedResource.getDocKey();
        String colUri = storedResource.getCollection();
        String contentType = storedResource.getContentType();
        Object contents = storedResource.getContents();

        logger.debug("docKey: " + docKey);
        logger.debug("colUri: " + colUri);
        logger.debug("contentType: " + contentType);

        WebdavResource webdavResource = null;
        try {
            logger.debug("creating a webdavResource for " + colUri + "/" + docKey);
            webdavResource = this.getWebdavResource(colUri + "/" + docKey);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage(),e);
        }

        if (!overwrite) {
            if (webdavResource.getExistence()) {
               return false;
            }
        }

        logger.debug("calling putWebdavResource()");
        return this.putWebdavResource(webdavResource, contents, contentType);
    }

    /**
     * writes data onto dav store identified by its jakarta slide's WebdavResource. writes contents as binary or text
     * based on its contentType.
     */
    private boolean putWebdavResource(WebdavResource webdavResource, InputStream contents)
        throws DepoException {

        logger.debug("putWebdavResource(), entering");

        boolean putStatus = false;
        try {
            putStatus = webdavResource.putMethod(contents);
            webdavResource.close(); 
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                "HttpException in putWebdavResource: " +e.getMessage(),e);
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                "IOException in putWebdavResource: "+e.getMessage(),e);
        }

        return putStatus;


    }

    /**
     * writes data onto dav store identified by its jakarta slide's WebdavResource. writes contents as binary or text
     * based on its contentType.
     */
    private boolean putWebdavResource(WebdavResource webdavResource, Object contents,
                                      String contentType)
        throws DepoException {

        logger.debug("putWebdavResource(), entering");

        boolean putStatus = false;
        try {
            if (contentType.equals("TEXT")) {
                logger.debug("casting content to String");
                String stringContents = (String) contents;
                if (null == stringContents || "".equals(stringContents)) {
                    throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                            "resource contains no data");
                }
                putStatus = webdavResource.putMethod(stringContents);
                webdavResource.close();
            } else if (contentType.equals("BINARY")) {
                if (null == contents) {
                    throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                            "resource contains no data");
                }
                putStatus = webdavResource.putMethod((byte[]) contents);
                webdavResource.close();
            } else {
                throw new DepoException(DepoErrorCodes.UNKNOWN_CONTENT_TYPE, 0,
                                        "invalid content type " + contentType);
            }
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE, 0,
                                    e.getMessage());
        }

        return putStatus;


    }

    /**
     * deletes resource identified by jakarta slide's WebdavResource.
     */
    private boolean deleteWebdavResource(WebdavResource webdavResource)
        throws DepoException {

        boolean rmcolStatus = false;
        try {
            rmcolStatus = webdavResource.deleteMethod();
        } catch (HttpException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0, e.getMessage());
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, 0, e.getMessage());
        }
        return rmcolStatus;
    }

    /**
     * gets an Apache HttpURL from dav store identified by its uri.  Authenticates, if authentication is true.
     */
    private HttpURL getHttpURL(String encodedUri, boolean authenticate)
        throws DepoException {

        HttpURL httpURL = null;
        try {
           if (authenticate) {
               URL url = null;
               try {
                   url = new URL(encodedUri);
               } catch (MalformedURLException e) {
                   throw new DepoException(DepoErrorCodes.INVALID_URI, 0, e.getMessage());
               }
               String davHost = url.getHost();
               int davPort = url.getPort();
               String davPath = url.getPath();

               final String encuser = URIUtil.encodeWithinAuthority(DAVUSER);
               final String encpass = URIUtil.encodeWithinAuthority(DAVPASSWD);
               final String enchost = URIUtil.encodeWithinAuthority(davHost);
               String bigUrl = "http://" + encuser + ":" + encpass + "@" + enchost + ":" + davPort + davPath;
               httpURL = new HttpURL(bigUrl.toCharArray());
           } else {
               httpURL = new HttpURL(encodedUri.toCharArray());
           }
        } catch (URIException e) {
           logger.error("Caught URIException, throwing DepoException");
           throw new DepoException(DepoErrorCodes.INVALID_URI, 0, "invalid uri: " + encodedUri);
        }

        return httpURL;
    }

    /**
     * gets the basename of the uri as the docKey.
     */
    private String getDocKey(String resourceUri) {
        int lastSlash = resourceUri.lastIndexOf('/');
        return (resourceUri.substring(lastSlash + 1));
    }

    /**
     * shaves the basename of the uri as the collection uri
     */
    private String getColUri(String resourceUri) {
        int lastSlash = resourceUri.lastIndexOf('/');
        if (lastSlash == -1){
            throw new IllegalArgumentException("invalid uri: " + resourceUri);
        }
        return (resourceUri.substring(0, lastSlash));
    }

    /**
     * gets a uri w/o user info
     */
    private String getExternalUri(WebdavResource wdr) throws MalformedURLException {
        HttpURL httpURL = wdr.getHttpURL();
        String scheme = httpURL.getScheme();
        String host = null;
        String port = null;
        String path = null;
        try {
           host = httpURL.getHost();
           port = Integer.toString(httpURL.getPort());
           path = httpURL.getPath();
           logger.debug("getExternalUri(), path: " + path);
       } catch (URIException e) {
           logger.error("Caught URIException, throwing MalformedURLException");
           throw new MalformedURLException(e.getMessage());
        }


        return scheme + ":" + "//" + host + ":" + port + path;
    }

}
