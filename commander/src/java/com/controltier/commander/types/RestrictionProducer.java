/*
 * RestrictionProducer.java
 * 
 * User: greg
 * Created: Jan 20, 2006 8:09:49 PM
 * $Id: RestrictionProducer.java 5754 2006-01-25 09:58:13Z gschueler $
 */
package com.controltier.commander.types;

/**
 * RestrictionProducer is a type which can produce a Restriction. Used for "shortcut" restrictions such as TypeRestriction.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5754 $
 */
public interface RestrictionProducer {
    /**
     * Produces a Restriction.
     * @return
     */
    Restriction produceRestriction();
    
}
