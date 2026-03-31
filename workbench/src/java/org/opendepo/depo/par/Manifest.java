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

package org.opendepo.depo.par;


import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.Attributes;


/**
 * Manifest contains metadata for a PAR archive file.  This implementation implements {@link ParManifest_0_3} .
 */
public class Manifest extends java.util.jar.Manifest implements ParManifest, ParManifest_0_3 {
    private static final String PFX = "X-NGPS-";
    public static final String ARCHIVE_TYPE_VALUE = "Project";
    public static final String ARCH_TYPE = PFX + "Archive-Type";
    public static final String ARCH_VERS = PFX + "Par-Version";
    public static final String ARCH_PROJ_NAME = PFX + "Project-Name";
    public static final String ARCH_PROJ_DESC = PFX + "Project-Desc";
    public static final String ARCH_DATE = PFX + "Par-Date";
    public static final String ARCH_AUTHOR = PFX + "Par-Author";
    public static final String ARCH_COMMENT = PFX + "Par-Comment";
    public static final String ARCH_CRYPT = PFX + "Par-Encrypt";
    public static final String ARCH_MODEL_LANG = PFX + "Par-Model-Lang";
    public static final String ARCH_PROJ_INCL_TYPES = PFX + "Includes-Types";
    public static final String ARCH_PROJ_INCL_OBJECTS = PFX + "Includes-Objects";
    public static final String ARCH_PROJ_INCL_TRANSFORMS = PFX + "Includes-Transforms";
    public static final String ARCH_PROJ_INCL_FILES = PFX + "Includes-Files";
    public static final String ARCH_PROJ_INCL_MODULES = PFX + "Includes-Modules";
    public static final String ARCH_PROJ_INCL_TASKS = PFX + "Includes-Tasks";

    /**
     * current par format version implementation.  current version supported: @value
     */
    public static final float PAR_VERSION = 0.3f;

    public Manifest() {
        super();
    }

    public Manifest(java.util.jar.Manifest manifest) {
        super(manifest);
    }

    public Manifest(InputStream is) throws IOException {
        super(is);
    }

    public Manifest(String fileName) throws IOException {
        this(new FileInputStream(fileName));
    }

    /**
     * Create new Manifest with basic metadata
     *
     * @param project project name
     * @param date    date of archive creation
     * @param author  author of archive
     * @param lang    language used in model serialization
     */
    public Manifest(String project, String date, String author, String lang) {
        this(project, null, date, author, null, true, true, true, true, true, false, lang);
    }

    /**
     * Create new Manifest with metadata
     *
     * @param project   project name
     * @param desc      project description
     * @param date      date of archive creation
     * @param author    author of archive
     * @param maps      whether maps are included
     * @param views     whether views are included
     * @param docs      whether docs are included
     * @param templates whether templates are included
     * @param encrypted whether data is encrypted
     * @param lang      language used in model serialization
     */
    public Manifest(String project,
                    String desc,
                    String date,
                    String author,
                    String comment,
                    boolean types,
                    boolean objs,
                    boolean xforms,
                    boolean templates,
                    boolean files,
                    boolean encrypted,
                    String lang) {
        super();
        java.util.jar.Attributes a = getMainAttributes();
        a.put(new Attributes.Name(ARCH_VERS), Float.toString(PAR_VERSION));

        a.put(new Attributes.Name(ARCH_PROJ_NAME), project);
        a.put(new Attributes.Name(ARCH_DATE), date);
        if (comment != null) {
            a.put(new Attributes.Name(ARCH_COMMENT), makeContinuationLines(comment));
        }
        if (desc != null) {
            a.put(new Attributes.Name(ARCH_PROJ_DESC), makeContinuationLines(desc));
        }
        if (author != null) {
            a.put(new Attributes.Name(ARCH_AUTHOR), author);
        }
        a.put(new Attributes.Name(ARCH_CRYPT), Boolean.valueOf(encrypted).toString());
        a.put(new Attributes.Name(ARCH_MODEL_LANG), lang);
        a.put(new Attributes.Name(ARCH_PROJ_INCL_TYPES), Boolean.valueOf(types).toString());
        a.put(new Attributes.Name(ARCH_PROJ_INCL_OBJECTS), Boolean.valueOf(objs).toString());
        a.put(new Attributes.Name(ARCH_PROJ_INCL_TRANSFORMS), Boolean.valueOf(xforms).toString());
        a.put(new Attributes.Name(ARCH_PROJ_INCL_FILES), Boolean.valueOf(files).toString());
        a.put(new Attributes.Name(ARCH_PROJ_INCL_MODULES), Boolean.FALSE.toString());
        a.put(Attributes.Name.MANIFEST_VERSION, "1.0");
    }

    private String makeContinuationLines(String input) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(\\r\\n|\\r|\\n)");
        String[] a = p.split(input);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < a.length; i++) {
            if (i != 0) {
                sb.append(" ");
            }
            sb.append(a[i]);
            if (i + 1 < a.length) {
                sb.append("\r\n");
            }
        }
        return sb.toString();
    }

    /**
     * Returns name of archived project or Null if not found.
     */
    public String getProjectName() {
        return getMainAttributes().getValue(ARCH_PROJ_NAME);
    }

    /**
     * Returns description of archived project or Null if not found.
     */
    public String getProjectDesc() {
        return getMainAttributes().getValue(ARCH_PROJ_DESC);
    }

    /**
     * Returns date of creation of archived project or Null if not found.
     */
    public String getParDate() {
        return getMainAttributes().getValue(ARCH_DATE);
    }

    /**
     * Returns creator of archived project or Null if not found.
     */
    public String getParAuthor() {
        return getMainAttributes().getValue(ARCH_AUTHOR);
    }

    /**
     * Returns creator of archived project or Null if not found.
     */
    public String getParComment() {
        return getMainAttributes().getValue(ARCH_COMMENT);
    }

    /**
     * Returns whether archive includes the Map or Null if not found.
     */
    public String getIncludesTypes() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_TYPES);
    }

    /**
     * Returns true if the archive includes the Map
     */
    public boolean getBooleanIncludesTypes() {
        return getIncludesTypes() != null &&
               Boolean.parseBoolean(getIncludesTypes());
    }

    /**
     * Returns whether archive includes the Views or Null if not found.
     */
    public String getIncludesObjects() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_OBJECTS);
    }

    /**
     * Returns true if the archive includes the Views
     */
    public boolean getBooleanIncludesObjects() {
        return getIncludesObjects() != null &&
               Boolean.parseBoolean(getIncludesObjects());
    }


    /**
     * Returns whether archive includes the Docs or Null if not found.
     */
    public String getIncludesTransforms() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_TRANSFORMS);
    }

    /**
     * Returns true if the archive includes the Docs
     */
    public boolean getBooleanIncludesTransforms() {
        return getIncludesTransforms() != null &&
               Boolean.parseBoolean(getIncludesTransforms());
    }

    /**
     * Returns whether archive includes the files or Null if not found.
     */
    public String getIncludesFiles() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_FILES);
    }

    /**
     * Returns true if the archive includes the files
     */
    public boolean getBooleanIncludesFiles() {
        return getIncludesFiles() != null &&
               Boolean.parseBoolean(getIncludesFiles());
    }

    /**
     * Returns whether archive includes is encrypted or Null if not found.
     */
    public String getParEncrypted() {
        return getMainAttributes().getValue(ARCH_CRYPT);
    }

    /**
     * Returns true if the archive is encrypted
     */
    public boolean getBooleanParEncrypted() {
        return getParEncrypted() != null &&
               Boolean.parseBoolean(getParEncrypted());
    }

    /**
     * Returns the language used in serialization of the models
     */
    public String getModelLanguage() {
        return getMainAttributes().getValue(ARCH_MODEL_LANG);
    }

    /**
     * Return par version string
     */
    public String getParVersion() {
        return getMainAttributes().getValue(ARCH_VERS);
    }

    /**
     * Return par version as a float, or -1 if not available or not valid.
     */
    public float getFloatParVersion() {
        if (getParVersion() == null) {
            return -1f;
        }
        try {
            return Float.parseFloat(getParVersion());
        } catch (NumberFormatException exc) {
            return -1f;
        }
    }

    /**
     * Set whether the archive includes the modules
     *
     * @param includes true or false
     */
    public void setIncludesModules(boolean includes) {
        getMainAttributes().putValue(ARCH_PROJ_INCL_MODULES, Boolean.valueOf(includes).toString());
    }

    /**
     * Get the string value for whether the archive includes modules.
     *
     * @return a string
     */
    private String getIncludesModules() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_MODULES);
    }

    /**
     * Get the boolean value for whether the archive includes modules.
     *
     * @return true or false
     */
    public boolean getBooleanIncludesModules() {
        return getIncludesModules() != null &&
               Boolean.parseBoolean(getIncludesModules());
    }

    /**
     * Get the boolean value for whether the archive includes tasks.
     * @return  true or false
     */
    public boolean getBooleanIncludesTasks() {
        return getIncludesTasks() != null && Boolean.valueOf(getIncludesTasks()).booleanValue();
    }

    /**
     * Set whether the archive includes the tasks
     * @param includes  true or false
     */
    public void setIncludesTasks(boolean includes) {
        getMainAttributes().putValue(ARCH_PROJ_INCL_TASKS, Boolean.valueOf(includes).toString());
    }

   /**
     * Get the string value for whether the archive includes tasks.
     *
     * @return a string
     */
    private String getIncludesTasks() {
        return getMainAttributes().getValue(ARCH_PROJ_INCL_TASKS);
    }

    /**
     * Get the archive type.  Returns "Project" if the appropriate manifest
     * entry is missing, but the archive still appears to be a project.
     *
     * @return
     */
    public String getArchiveType() {
        String type = getMainAttributes().getValue(ARCH_TYPE);
        if (null == type && getFloatParVersion() > 0f) {
            return ARCHIVE_TYPE_VALUE;
        }
        return type;
    }
}
