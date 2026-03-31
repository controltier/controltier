/*
 * BatchParameter.java
 * 
 * User: greg
 * Created: Sep 14, 2006 2:57:37 PM
 * $Id: StringParameter.java 6549 2006-09-28 00:13:02Z gschueler $
 */
package com.controltier.commander.types;





/**
 * StringParameter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6549 $
 * @ant.type name="stringparameter"
 */
public class StringParameter {
    private String value;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
