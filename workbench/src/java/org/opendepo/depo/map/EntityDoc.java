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
 * EntityDoc.java
 * 
 * User: greg
 * Created: Mar 11, 2004 2:54:20 PM
 * $Id: EntityDoc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Date;

import com.hp.hpl.jena.rdf.model.Resource;


/**
 * EntityDoc is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class EntityDoc implements Doc, DocRevision{
    private String contents;
    private int fileSize;
    private String name;
    private String path;
    private Date modificationDate;
    private Date creationDate;
    private RevNum revisionNum;
    private Revis revision;
    private Resource mapResource;

    public EntityDoc(String contents,
                     int filesize,
                     String name,
                     String path,
                     Date modificationDate,
                     Date creationDate,
                     Resource mapResource) {

        setContents(contents);
        setFileSize(filesize);
        setName(name);
        setPath(path);
        setModificationDate(modificationDate);
        setCreationDate(creationDate);
        setMapResource(mapResource);
    }
    public EntityDoc(String contents,
                     int filesize,
                     String name,
                     String path,
                     Date modificationDate,
                     Date creationDate,
                     Resource mapResource,
                     Revis revision) {
        this(contents, filesize, name, path, modificationDate, creationDate, mapResource);
        setRevision(revision);
    }

    public String getContents(){
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public int getFileSize() {
        return fileSize;
    }

    public void setFileSize(int fileSize) {
        this.fileSize = fileSize;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Date getModificationDate() {
        return modificationDate;
    }

    public void setModificationDate(Date modificationDate) {
        this.modificationDate = modificationDate;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public RevNum getRevisionNum() {
        return revisionNum;
    }

    public void setRevisionNum(RevNum revisionNum) {
        this.revisionNum = revisionNum;
    }

    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }

    public Resource getMapResource() {
        return mapResource;
    }

    public void setMapResource(Resource mapResource) {
        this.mapResource = mapResource;
    }
}
