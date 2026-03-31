/*
 * PackageImporterGenerateTemplate.java
 * 
 * User: greg
 * Created: Apr 13, 2006 4:55:56 PM
 * $Id: PackageImporterGenerateTemplate.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import com.networkgps.itnav.autodoc.PassThruRenderAction;


/**
 * PackageImporterGenerateTemplate generates the package type importer template and
 * adds it to the request context for output by the PassThruRenderAction.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class PackageImporterGenerateTemplate extends Bean{
    public Object go() throws Exception {
        validProject();
        validResourceType();
        String content = Access.generatePackageTemplate(this);

        addToRequest(PassThruRenderAction.RENDER_CONTENT_STRING, content);
        addToRequest(PassThruRenderAction.RENDER_CONTENT_MIME_TYPE, "text/plain");

        return null;
    }
}
