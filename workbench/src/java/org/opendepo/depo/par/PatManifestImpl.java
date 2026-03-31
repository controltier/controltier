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


import org.opendepo.services.project.PatternExportParameters;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.*;


/**
 * Implementation of Manifest, using metadata for a PAT archive file.  This implementation implements {@link PatManifest} .
 */
public class PatManifestImpl extends java.util.jar.Manifest implements PatManifest {
    private static final String PFX = "X-NGPS-";
    public static final String ARCHIVE_TYPE_VALUE="Pattern";
    public static final String ARCH_TYPE= PFX + "Archive-Type";
    public static final String ARCH_VERS = PFX + "Pat-Version";
    public static final String ARCH_PAT_NAME = PFX + "Pattern-Name";
    public static final String ARCH_PAT_DESC = PFX + "Pattern-Desc";
    public static final String ARCH_DATE = PFX + "Pat-Date";
    public static final String ARCH_AUTHOR = PFX + "Pat-Author";
    public static final String ARCH_MODEL_LANG = PFX + "Pat-Model-Lang";
    public static final String ARCH_PAT_INCL_TYPES = PFX + "Includes-Types";
    public static final String ARCH_PAT_INCL_OBJECTS = PFX + "Includes-Objects";
    public static final String ARCH_PAT_INCL_TRANSFORMS = PFX + "Includes-Transforms";
    public static final String ARCH_PAT_INCL_FILES = PFX + "Includes-Files";
    public static final String ARCH_PAT_INCL_MODULES = PFX + "Includes-Modules";
    public static final String ARCH_PAT_INCL_TASKS = PFX + "Includes-Tasks";

    /**
     * current par format version implementation.  current version supported: {@value}
     */
    public static final float PAT_VERSION = 0.1f;

    public PatManifestImpl() {
        super();
    }

    public PatManifestImpl(java.util.jar.Manifest manifest) {
        super(manifest);
    }

    public PatManifestImpl(InputStream is) throws IOException {
        super(is);
    }

    public PatManifestImpl(String fileName) throws IOException {
        this(new FileInputStream(fileName));
    }
    /**
     * Returns a PatManifestImpl based on the Manifest of the input stream
     * @param is the Jar input stream
     * @return
     */
    public static PatManifestImpl fromInputStream(JarInputStream is){
        return new PatManifestImpl(is.getManifest());
    }

    /**
     * Create new Pattern Manifest with basic metadata
     *
     * @param pattern pattern name
     * @param date    date of archive creation
     * @param author  author of archive
     * @param lang    language used in model serialization
     */
    public PatManifestImpl(String pattern, String date, String author, String lang) {
        this(pattern, null, date, author, true, true, true, true, true, true, lang);
    }

    /**
     * Create new Pattern Manifest with metadata from the export parameters
     * @param params parameters for export
     * @param date
     * @param author
     * @param lang
     */
    public PatManifestImpl(PatternExportParameters params, String date, String author, String lang){
        this(params.getPatternName(),
             params.getPatternDesc(),
             date,
             author,
             true,
             true,
             params.isIncludeTransforms(),
             false,
             params.isIncludeModules(),
             params.isIncludeTasks(),
             lang);
    }
    /**
     * Create new Pattern Manifest with metadata
     *
     * @param pattern   pattern name
     * @param desc      pattern description
     * @param date      date of archive creation
     * @param author    author of archive
     * @param maps      whether maps are included
     * @param docs      whether docs are included
     * @param templates whether templates are included
     * @param encrypted whether data is encrypted
     * @param lang      language used in model serialization
     */
    public PatManifestImpl(String pattern,
                    String desc,
                    String date,
                    String author,
                    boolean types,
                    boolean objs,
                    boolean xforms,
                    boolean files,
                    boolean modules,
                    boolean tasks,
                    String lang) {
        super();
        Attributes a = getMainAttributes();
        a.put(new Attributes.Name(ARCH_VERS), Float.toString(PAT_VERSION));
        a.put(new Attributes.Name(ARCH_TYPE), ARCHIVE_TYPE_VALUE);
        a.put(new Attributes.Name(ARCH_PAT_NAME), pattern);
        a.put(new Attributes.Name(ARCH_DATE), date);
        if (desc != null) {
            a.put(new Attributes.Name(ARCH_PAT_DESC), makeContinuationLines(desc));
        }
        if (author != null) {
            a.put(new Attributes.Name(ARCH_AUTHOR), author);
        }
        a.put(new Attributes.Name(ARCH_MODEL_LANG), lang);
        a.put(new Attributes.Name(ARCH_PAT_INCL_TYPES), Boolean.valueOf(types).toString());
        a.put(new Attributes.Name(ARCH_PAT_INCL_OBJECTS), Boolean.valueOf(objs).toString());
        a.put(new Attributes.Name(ARCH_PAT_INCL_TRANSFORMS), Boolean.valueOf(xforms).toString());
        a.put(new Attributes.Name(ARCH_PAT_INCL_FILES), Boolean.valueOf(files).toString());
        a.put(new Attributes.Name(ARCH_PAT_INCL_MODULES), Boolean.valueOf(modules).toString());
        a.put(new Attributes.Name(ARCH_PAT_INCL_TASKS), Boolean.valueOf(tasks).toString());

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
     * Returns name of archived pattern or Null if not found.
     */
    public String getPatternName() {
        return getMainAttributes().getValue(ARCH_PAT_NAME);
    }

    /**
     * Returns description of archived pattern or Null if not found.
     */
    public String getPatternDesc() {
        return getMainAttributes().getValue(ARCH_PAT_DESC);
    }

    /**
     * Returns date of creation of archived pattern or Null if not found.
     */
    public String getPatDate() {
        return getMainAttributes().getValue(ARCH_DATE);
    }

    /**
     * Returns creator of archived pattern or Null if not found.
     */
    public String getPatAuthor() {
        return getMainAttributes().getValue(ARCH_AUTHOR);
    }

    /**
     * Returns whether archive includes the Map or Null if not found.
     */
    public String getIncludesTypes() {
        return getMainAttributes().getValue(ARCH_PAT_INCL_TYPES);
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
        return getMainAttributes().getValue(ARCH_PAT_INCL_OBJECTS);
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
        return getMainAttributes().getValue(ARCH_PAT_INCL_TRANSFORMS);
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
        return getMainAttributes().getValue(ARCH_PAT_INCL_FILES);
    }

    /**
     * Returns true if the archive includes the files
     */
    public boolean getBooleanIncludesFiles() {
        return getIncludesFiles() != null &&
               Boolean.parseBoolean(getIncludesFiles());
    }



    /**
     * Returns the language used in serialization of the models
     */
    public String getModelLanguage() {
        return getMainAttributes().getValue(ARCH_MODEL_LANG);
    }

    /**
     * Return pat version string
     */
    public String getPatVersion() {
        return getMainAttributes().getValue(ARCH_VERS);
    }

    /**
     * Return pat version as a float, or -1 if not available or not valid.
     */
    public float getFloatPatVersion() {
        if (getPatVersion() == null) {
            return -1f;
        }
        try {
            return Float.parseFloat(getPatVersion());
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
        getMainAttributes().putValue(ARCH_PAT_INCL_MODULES, Boolean.valueOf(includes).toString());
    }

    /**
     * Get the string value for whether the archive includes modules.
     *
     * @return a string
     */
    private String getIncludesModules() {
        return getMainAttributes().getValue(ARCH_PAT_INCL_MODULES);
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
        getMainAttributes().putValue(ARCH_PAT_INCL_TASKS, Boolean.valueOf(includes).toString());
    }

   /**
     * Get the string value for whether the archive includes tasks.
     *
     * @return a string
     */
    private String getIncludesTasks() {
        return getMainAttributes().getValue(ARCH_PAT_INCL_TASKS);
    }

    /**
     * Get the archive type.
     *
     * @return
     */
    public String getArchiveType() {
        return getMainAttributes().getValue(ARCH_TYPE);
    }
}
