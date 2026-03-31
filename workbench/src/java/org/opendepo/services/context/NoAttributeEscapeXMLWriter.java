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
// $Id: NoAttributeEscapeXMLWriter.java 5688 2006-01-14 20:00:28Z connary_scott $
//

package org.opendepo.services.context;

import java.io.Writer;

import org.dom4j.io.XMLWriter;
import org.dom4j.io.OutputFormat;

/**
*
 * Fucking drag because of one character.
 * @author	Alex Honor
 * @version	%I%, %G%
 * @since	JDK1.3
 */


public class NoAttributeEscapeXMLWriter extends XMLWriter {

    /** buffer used when escaping strings */
    private StringBuffer buffer = new StringBuffer();

    public NoAttributeEscapeXMLWriter(Writer writer, OutputFormat outputFormat) {
        super(writer, outputFormat);
    }

    
    /** This will take the pre-defined entities in XML 1.0 and
    * convert their character representation to the appropriate
    * entity reference, suitable for XML attributes.
    */
    protected String escapeAttributeEntities(String text) {
        char[] block = null;
        int i, last = 0, size = text.length();
        for ( i = 0; i < size; i++ ) {
            String entity = null;
            switch( text.charAt(i) ) {
                case '<' :
                    entity = "&lt;";
                    break;
                case '>' :
                    entity = "&gt;";
                    break;
                case '\"' :
                    entity = "&quot;";
                    break;
                case '&' :
                    entity = "&amp;";
                    break;
            }
            if (entity != null) {
                if ( block == null ) {
                    block = text.toCharArray();
                }
                buffer.append(block, last, i - last);
                buffer.append(entity);
                last = i + 1;
            }
        }
        if ( last == 0 ) {
            return text;
        }
        if ( last < size ) {
            if ( block == null ) {
                block = text.toCharArray();
            }
            buffer.append(block, last, i - last);
        }
        String answer = buffer.toString();
        buffer.setLength(0);
        return answer;
    }

}
