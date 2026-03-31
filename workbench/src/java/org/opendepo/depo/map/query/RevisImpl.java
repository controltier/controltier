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
 * RevisImpl.java
 * 
 * User: greg
 * Created: Feb 25, 2004 3:51:20 PM
 * $Id: RevisImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map.query;


import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Revis;
import org.opendepo.services.metadata.DeltaType;

import java.util.Date;


/**
 * RevisImpl is an implementation of Revis.  it overrides equals and hashcode, so can be compared to other instances of
 * RevisImpl for equality.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
class RevisImpl implements Revis {
    RevNum rev;
    String revUri;
    String revAuthor;
    String revComment;
    String versHistUri;
    String maprefUri;
    String tag;
    Date revDate;
    DeltaType type;
    boolean head;

    public RevisImpl(String maprefUri, String versHistUri, RevNum rev, String revUri, String revAuthor,
                     String revComment, Date revDate, DeltaType type, String tag, boolean head) {
        this.maprefUri = maprefUri;
        this.versHistUri = versHistUri;
        this.rev = rev;
        this.revUri = revUri;
        this.revAuthor = revAuthor;
        this.revComment = revComment;
        this.revDate = revDate;
        this.head = head;
        this.type = type;
        this.tag = tag;
    }

    public RevNum getRevisionNumber() {
        return rev;
    }

    public String getRevisionTag() {
        return tag;
    }

    public Date getRevisionDate() {
        return revDate;
    }

    public String getRevisionComment() {
        return revComment;
    }

    public String getRevisionAuthor() {
        return revAuthor;
    }

    public String getURI() {
        return revUri;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public String getVersionHistoryURI() {
        return versHistUri;
    }

    public boolean isHead() {
        return head;
    }

    public DeltaType getType() {
        return type;
    }

    public int hashCode() {
        int x = 47;
        int b = 17;
        x = x * b + (null == rev ? 0 : rev.hashCode());
        x = x * b + (null == tag ? 0 : tag.hashCode());
        x = x * b + (null == revDate ? 0 : revDate.hashCode());
        x = x * b + (null == revComment ? 0 : revComment.hashCode());
        x = x * b + (null == revAuthor ? 0 : revAuthor.hashCode());
        x = x * b + (null == revUri ? 0 : revUri.hashCode());
        x = x * b + (null == maprefUri ? 0 : maprefUri.hashCode());
        x = x * b + (null == versHistUri ? 0 : versHistUri.hashCode());
        x = x * b + (head ? 1 : 0);
        x = x * b + (null == type ? 0 : type.hashCode());
        return x;
    }

    public boolean equals(Object o) {
        if (!(o instanceof RevisImpl)) {
            return false;
        }
        Revis x = (Revis) o;
        return
                (null == rev ? x.getRevisionNumber() == null : rev.equals(x.getRevisionNumber()))
                && (null == tag ? x.getRevisionTag() == null : tag.equals(x.getRevisionTag()))
                && (null == revDate ? x.getRevisionDate() == null : revDate.equals(x.getRevisionDate()))
                &&
                (null == revComment ? x.getRevisionComment() == null : revComment.equals(x.getRevisionComment()))
                && (null == revAuthor ? x.getRevisionAuthor() == null : revAuthor.equals(x.getRevisionAuthor()))
                && (null == revUri ? x.getURI() == null : revUri.equals(x.getURI()))
                && (null == maprefUri ? x.getMaprefUri() == null : maprefUri.equals(x.getMaprefUri()))
                &&
                (null == versHistUri
                ? x.getVersionHistoryURI() == null : versHistUri.equals(x.getVersionHistoryURI()))
                && (head == x.isHead())
                && (null == type ? x.getType() == null : type.equals(x.getType()))

                ;
    }


}
