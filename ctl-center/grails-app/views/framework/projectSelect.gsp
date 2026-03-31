<%--
 Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
  
 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
 
      http://www.apache.org/licenses/LICENSE-2.0
 
 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
 
 More information on this software can be found at: http://controltier.org
 
 --%>
 <%--
    projectSelect.gsp
    
    Author: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
    Created: Aug 24, 2010 2:02:35 PM
    $Id$
 --%>

<g:select from="${projects}" optionKey="name" optionValue="name" name="projectSelect" onchange="selectProject(this.value);" value="${project}" noSelection="${['':'All Projects...']}"/>
