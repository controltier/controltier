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

package org.opendepo.depo.storedresource;


import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.services.dav.DAVMgr;

import java.io.*;
import java.util.Date;


public class DAVResource extends StoredResource {

    static Logger logger = Logger.getLogger(DAVResource.class.getName());

    // byte[] or String
    private Object contents;
    private Date creationDate;
    private Date modificationDate;
    private long contentLength;
    private boolean actuallyCollection;
    private String mimeType;

    public DAVResource(String resourceType) {
        this.setContentType("TEXT");
        this.setResourceType(resourceType);
    }

    public DAVResource(String docKey, String collection, String resourceType) {
        this(docKey, collection, resourceType, "TEXT");
    }

    public DAVResource(String docKey, String collection, String resourceType, String contentType) {
        this.setResourceType("DAVResource");
        this.setDocKey(docKey);
        this.setCollection(collection);
        this.setContentType(contentType);
        this.setResourceType(resourceType);
    }

    public void setContents(File file) throws IOException {

        FileReader reader = new FileReader(file);
        this.setContents(reader);
    }


    public void setContents(Reader reader) throws IOException {
        int buf_size = 1024;
        int bytesRead = 0;
        StringBuffer sb = new StringBuffer(buf_size);

        while (reader.ready()) {
            char[] buffer = new char[buf_size];
            bytesRead = reader.read(buffer, 0, buf_size);
            if (bytesRead != 0) {
                if (bytesRead < 0) {
                    break;
                }
                sb.append(buffer, 0, bytesRead);
            }
        }

        this.contents = sb.toString();
    }

    public void setContents(InputStream inputStream) throws IOException {

        int buf_size = 1024;
        int bytesRead = 0;
        ByteArrayOutputStream baos = new ByteArrayOutputStream(buf_size);

        while (inputStream.available() > 0) {
            byte[] buffer = new byte[buf_size];
            bytesRead = inputStream.read(buffer, 0, buf_size);
            if (bytesRead != 0) {
                if (bytesRead < 0) {
                    break;
                }
                baos.write(buffer, 0, bytesRead);
            }
        }

        this.contents = baos.toByteArray();

    }

    public void setContents(Document doc) throws IOException {
        String contents = doc.toString();
        try {
            this.setContents((Object) contents);
        } catch (DepoException e) {
            String msg = "Caught DepoException trying to setContents from dom4j obj " + e.getMessage();
            logger.error(msg);
            throw new IOException(msg);
        }
    }

    public boolean contentIsValid() {
        return true;
    }


    public void setContents(Object contents) throws DepoException {
        if (this.getContentType().equals("TEXT")) {
            String stringContents = null;
            try {
                stringContents = (String) contents;
            } catch (ClassCastException e) {
                throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                        "cannot cast contents to String");
            }
        } else if (this.getContentType().equals("BINARY")) {
            byte[] byteContents = null;
            try {
                byteContents = (byte[]) contents;
            } catch (ClassCastException e) {
                throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                        "cannot cast contents to byte array");
            }
        } else {
        }
        this.contents = contents;
    }

    private String getContentsAsString() {
        return (String) this.contents;
    }

    private byte[] getContentsAsData() {
        return (byte[]) this.contents;
    }

    public Object getContents() throws DepoException {
        if (this.getContentType().equals("TEXT")) {
            return (Object) this.getContentsAsString();
        } else if (this.getContentType().equals("BINARY")) {
            return (Object) this.getContentsAsData();
        } else {
            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                    "Unknown content type: " + this.getContentType());
        }
    }

    public Document getContentsAsDOM() throws DepoException {
        return null;
    }

    public org.w3c.dom.Document getContentsAsDOMTree() throws DepoException {
        return null;
    }

    /**
     * @return the creation date
     */
    public Date getCreationDate() {
        return creationDate;
    }

    /**
     * set the creation date
     */
    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    /**
     * @return the modification date
     */
    public Date getModificationDate() {
        return modificationDate;
    }

    /**
     * set the modification date
     */
    public void setModificationDate(Date modificationDate) {
        this.modificationDate = modificationDate;
    }

    /**
     * @return the content length
     */
    public long getContentLength() {
        return contentLength;
    }

    /**
     * set the content length
     */
    public void setContentLength(long contentLength) {
        this.contentLength = contentLength;
    }


    public boolean isActuallyCollection() {
        return actuallyCollection;
    }

    public void setActuallyCollection(boolean actuallyCollection) {
        this.actuallyCollection = actuallyCollection;
    }

    public boolean isGuessedContentText() {
        try {
            return DAVMgr.isGuessedContentText(this);
        } catch (DepoException e) {
            return false;
        }
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
}
