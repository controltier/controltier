import com.petebevin.markdown.MarkdownProcessor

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
 * MarkdownCodec.java
 * 
 * User: greg
 * Created: Nov 29, 2007 12:33:11 PM
 * $Id: MarkdownCodec.groovy 357 2007-11-29 21:10:38Z gschueler $
 */

 /**
  * MarkdownCodec converts markdown text to html, using {@link MarkdownProcessor}
  */
class MarkdownCodec {
    static MarkdownProcessor p = new MarkdownProcessor();
    static decode = { str ->
        return p.markdown(str)
    }
}