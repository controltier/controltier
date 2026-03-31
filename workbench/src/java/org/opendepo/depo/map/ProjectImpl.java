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
 * ProjectImpl.java
 *
 * User: greg
 * Created: Feb 17, 2004 8:36:09 PM
 * $Id: ProjectImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import java.util.Date;


/**
 * ProjectImpl is a simple implementation of Project
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class ProjectImpl implements Project {
    String name, nsUri, group, desc, author, uri;
    Date date;

    public ProjectImpl(String name, String nsUri, String group, String desc, String author, Date date, String uri) {
        this.name = name;
        this.nsUri = nsUri;
        this.group = group;
        this.desc = desc;
        this.author = author;
        this.date = date;
        this.uri = uri;
    }

    public String getName() {
        return name;
    }

    public String getNSUriString() {
        return nsUri;
    }

    public String getGroup() {
        return group;
    }

    public String getDescription() {
        return desc;
    }

    public String getAuthor() {
        return author;
    }

    public Date getCreateDate() {
        return date;
    }

    public String getURI() {
        return uri;
    }

    public String toString() {
        return getClass().getName() + "["
                + "name: " + getName() + ", "
                + "NSUriString: " + getNSUriString() + ", "
                + "group: " + getGroup() + ", "
                + "description: " + getDescription() + ", "
                + "author: " + getAuthor() + ", "
                + "createDate: " + getCreateDate() + ", "
                + "URI: " + getURI()
                + "]";
    }
}


/*
 * @copyright@
 */