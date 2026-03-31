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
 * Utility.java
 * 
 * User: greg
 * Created: Feb 20, 2004 6:01:52 PM
 * $Id: Utility.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.utils.Mapper;

import java.util.ArrayList;
import java.util.Collection;

import com.hp.hpl.jena.rdf.model.Resource;


/**
 * Utility is a class containing convenience methods for creating and manipulating many items.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class Utility {

    /**
     * Create a MapRef wrapper for the given URI string.
     *
     * @param uri the URI string
     *
     * @return a MapRef
     */
    public static MapRef mapRef(final String uri) {
        return instanceRef(uri);
    }

    /**
     * Create a new InstanceRef with the given uri
     *
     * @param uri URI of the instance
     *
     * @return an InstanceRef
     */
    public static InstanceRef instanceRef(final String uri) {
        return new InstanceRef() {
            public String getMaprefUri() {
                return uri;
            }
        };
    }

    /**
     * Mapper from URIs Strings to InstanceRefs.
     */
    public static Mapper instanceRefMapper = new Mapper(){
        public Object map(Object a) {
            return instanceRef((String) a);
        }
    };


    /**
     * Create a new InstanceRef with the given uri
     *
     * @param uri URI of the instance
     *
     * @return an InstanceRef
     */
    public static ReferenceRef referenceRef(final String entityUri, final String referenceUri) {
        return new ReferenceRef() {
            public String getMaprefUri() {
                return entityUri;
            }

            public String getReferenceMaprefUri() {
                return referenceUri;
            }
        };
    }

    /**
     * Create a new ClsRef for the given class name.
     *
     * @param name name of the Cls
     *
     * @return a ClsRef
     */
    public static ClsRef clsRef(final String name) {
        return new ClsRef() {
            public String getName() {
                return name;
            }
        };
    }

    public static Collection toInstanceRefs(String[] mapRefUris) {
        final Collection c = new ArrayList();
        for (int i = 0; i < mapRefUris.length; i++) {
            c.add(instanceRef(mapRefUris[i]));
        }
        return c;
    }

    /**
     * A simple implementation of ClsMapRef which properly overrides equals, compareTo and hashCode.  Instances can be
     * compared for equality and used as keys in hashtables. The natural ordering is the natural ordering of the name
     * followed by the URI of the type represented (i.e. alphabetically by name and then by URI).
     */
    public static class orderedClsMapRef implements ClsMapRef, Comparable {
        String uri;
        String name;

        public orderedClsMapRef(String uri, String name) {
            this.uri = uri;
            this.name = name;
        }

        public String getMaprefUri() {
            return uri;
        }

        public String getName() {
            return name;
        }

        public int hashCode() {
            int x = 17;
            x = 37 * x + uri.hashCode();
            x = 37 * x + name.hashCode();
            return x;
        }

        public boolean equals(Object o) {
            return null != o && o instanceof orderedClsMapRef &&
                   ((orderedClsMapRef) o).getMaprefUri().equals(getMaprefUri())
                   && ((orderedClsMapRef) o).getName().equals(getName());
        }

        //sort by name, then URI
        public int compareTo(Object o) {
            if (!(o instanceof orderedClsMapRef)) {
                throw new ClassCastException();
            }
            orderedClsMapRef cmr = (orderedClsMapRef) o;
            int n = getName().compareTo(cmr.getName());
            if (0 != n) {
                return n;
            }
            return getMaprefUri().compareTo(cmr.getMaprefUri());
        }

        public String toString() {
            return "[Type: \"" + getName() + "\", <" + getMaprefUri() + ">]";
        }
    }

    /**
     * Createa a new ClsMapRef with the given name and URI. It is an instance of {@link #orderedClsMapRef} so it can be
     * used as a key in a hash table, and sorted.
     *
     * @param name      name of the Cls
     * @param maprefUri URI of the Cls
     *
     * @return a ClsMapRef
     */
    public static ClsMapRef clsMapRef(final String name, final String maprefUri) {
        return new orderedClsMapRef(maprefUri, name);
    }

    /**
     * Create a PropertyRef instance.
     *
     * @param maprefUri URI of the property
     * @param name      name of the property
     *
     * @return a PropertyRef for the property
     */
    public static PropertyRef propertyRef(final String maprefUri, final String name) {
        return new PropertyRef() {
            public String getMaprefUri() {
                return maprefUri;
            }

            public String getName() {
                return name;
            }
        };
    }

    /**
     * Create a PropertyRef instance.
     *
     * @param maprefUri URI of the property
     * @param name      name of the property
     *
     * @return a PropertyRef for the property
     */
    public static PropertyRef propertyRef(final com.hp.hpl.jena.rdf.model.Property property) {
        return new PropertyRef() {
            public String getMaprefUri() {
                return property.getURI();
            }

            public String getName() {
                return property.getLocalName();
            }
        };
    }
    /**
     * Create a {@link ClsDesc} class description.
     *
     * @param name    the Class name
     * @param type    the superclass name
     * @param order   the order name
     * @param abs     the abstract flag
     * @param unique  the unique instance names flag
     * @param comment the class description
     *
     * @return a ClsDesc
     */
    public static ClsDesc clsDesc(final String name, final String type, final String order, final boolean abs,
                                  final boolean unique, final String comment) {
        return new ClsDesc() {
            /**
             * @return the superclass name
             */
            public String getSuperclassName() {
                return type;
            }

            /**
             * @return the order name
             */
            public String getOrderName() {
                return order;
            }

            /**
             * @return true if this class is abstract
             */
            public boolean isAbstract() {
                return abs;
            }

            /**
             * @return true if this class has unique instance names
             */
            public boolean isUniqueInstanceNames() {
                return unique;
            }

            /**
             * @return the description of this cls
             */
            public String getComment() {
                return comment;
            }

            /**
             * Return the name of the class.
             *
             * @return the classname
             */
            public String getName() {
                return name;
            }
        };
    }

    /**
     * Create a DeltaContext.
     *
     * @param author  author name
     * @param comment comment for the change
     *
     * @return a DeltaContext
     */
    public static DeltaContext deltaContext(final String author, final String comment) {
        return new DeltaContext() {
            public String getComment() {
                return comment;
            }

            public String getAuthor() {
                return author;
            }
        };
    }

    /**
     * @return a LiteralPropertyRange representing a typed literal range
     */
    public static LiteralPropertyRange literalPropertyRange(final Resource datatype) {
        return new LiteralPropertyRange() {
            public Resource getDatatype() {
                return datatype;
            }

            public boolean isClsRange() {
                return false;
            }

            public boolean isClassRange() {
                return false;
            }

            public boolean isLiteralRange() {
                return true;
            }

            public Cls getRangeCls() {
                return null;
            }
        };
    }

    /**
     * @return a PropertyRange representing the range of Literals
     */
    public static PropertyRange literalPropertyRange() {
        return new PropertyRange() {
            public boolean isClsRange() {
                return false;
            }

            public boolean isClassRange() {
                return false;
            }

            public boolean isLiteralRange() {
                return true;
            }

            public Cls getRangeCls() {
                return null;
            }
        };
    }

    /**
     * @return a PropertyRange representing the range of classes
     */
    public static PropertyRange classPropertyRange() {
        return new PropertyRange() {
            public boolean isClsRange() {
                return false;
            }

            public boolean isClassRange() {
                return true;
            }

            public boolean isLiteralRange() {
                return false;
            }

            public Cls getRangeCls() {
                return null;
            }
        };
    }

    /**
     * @param range the Cls for the range
     *
     * @return a PropertyRange representing the range of instances of the given Cls
     */
    public static PropertyRange clsPropertyRange(final Cls range) {
        return new PropertyRange() {
            public boolean isClsRange() {
                return true;
            }

            public boolean isClassRange() {
                return false;
            }

            public boolean isLiteralRange() {
                return false;
            }

            public Cls getRangeCls() {
                return range;
            }

        };
    }

    /**
     * Create a DocRef
     *
     * @param filename name of the file
     * @param filepath path of the file
     *
     * @return a DocRef
     */
    public static DocRef docRef(final String filename, final String filepath) {
        return new DocRef() {
            /**
             * @return the document name
             */
            public String getName() {
                return filename;
            }

            /**
             * @return the document path
             */
            public String getPath() {
                return filepath;
            }
        };
    }

    /**
     * Create a Constraint
     *
     * @param proximity a proximity value, 1-3
     * @param direction a direction, "internal", "external", "both"
     *
     * @return
     */
    public static Constraint constraint(final int proximity, final String direction) {
        return new Constraint() {
            public String getDirection() {
                return direction;
            }

            public int getProximity() {
                return proximity;
            }
        };
    }

    /**
     * Createa DocRef from a full file path.
     *
     * @param filepath a full file path
     *
     * @return
     */
    public static DocRef docFromFullpath(String filepath) {
        if (filepath.lastIndexOf("/") < 0) {
            return Utility.docRef(filepath, "/");
        } else if (filepath.lastIndexOf("/") == 0) {
            String newpath = filepath.replaceAll("^/*", "");
            return Utility.docRef(newpath, "/");
        } else {
            return Utility.docRef(filepath.substring(filepath.lastIndexOf("/") + 1),
                                  filepath.substring(0, filepath.lastIndexOf("/")));
        }
    }

    /**
     * Create a full file path from a DocRef
     *
     * @param doc the doc
     *
     * @return the filepath
     */
    public static String fullpathFromDoc(DocRef doc) {
        if (doc.getPath().equals("/")) {
           return doc.getPath() + doc.getName();
        } else {
            return doc.getPath() + "/" + doc.getName();
        }
    }

    /**
     * create a new XformRef
     *
     * @param target the target InstanceRef
     * @param doc    a document reference
     *
     * @return a XformRef instance
     */
    public static XformRef xformRef(final InstanceRef target, final DocRef doc) {
        return new XformRef() {
            /**
             * @return the output file
             */
            public DocRef getOutputDoc() {
                return doc;
            }

            /**
             * @return the target instance
             */
            public InstanceRef getTarget() {
                return target;
            }
        };
    }

    /**
     * create a XformRef
     *
     * @param maprefUri URI of an instance
     * @param filepath  full path of an output file
     *
     * @return a XformRef representing the parameters
     */
    public static XformRef xformRef(String maprefUri, String filepath) {
        return xformRef(instanceRef(maprefUri), docFromFullpath(filepath));
    }

    /**
     * create a XformRef
     *
     * @param maprefUri URI of an instance
     * @param filename  name of the output file
     * @param filedir   directory of the output file
     *
     * @return a XformRef representing the parameters
     */
    public static XformRef xformRef(String maprefUri, String filename, String filedir) {
        return xformRef(instanceRef(maprefUri), docRef(filename, filedir));
    }

    /**
     * Create a XformDesc describing a Transform.
     *
     * @param target      the target instance
     * @param con         the constraints
     * @param template    the template document
     * @param templType   the template type
     * @param output      the output document
     * @param outputType  the output type
     * @param description the description of the Transform
     * @param isManagementView
     * @return a XformDesc encapsulating the parameters
     */
    public static XformDesc xformDesc(final InstanceRef target,
                                      final Constraint con,
                                      final DocRef template,
                                      final String templType,
                                      final DocRef output,
                                      final String outputType,
                                      final String description,
                                      final boolean isManagementView) {
        return new XformDesc() {

            /**
             * @return the output file
             */
            public DocRef getOutputDoc() {
                return output;
            }

            /**
             * @return the target instance
             */
            public InstanceRef getTarget() {
                return target;
            }

            /**
             * @return description of this Transform document
             */
            public String getDescription() {
                return description;
            }

            /**
             * @return the constraints on the context for this Transform.
             */
            public Constraint getConstraint() {
                return con;
            }

            /**
             * @return a String defining the type of the output: either "simple" or "xsl"
             */
            public String getTemplateType() {
                return templType;
            }

            /**
             * @return the template doc reference
             */
            public DocRef getTemplateDoc() {
                return template;
            }

            /**
             * @return a String defining the MIME type of the output. e.g. "text/xml"
             */
            public String getOutputType() {
                return outputType;
            }
            /**
             * @return a boolean specifying if the transform is managed via a commander module
             */
            public boolean isManagementView() {
                return isManagementView;
            }
        };
    }


    /**
     * Create a ModelChange object representing a ALTER operation
     *
     * @param subjUri  URI of the subject
     * @param predUri  URI of the predicate
     * @param obj      URI of the object
     * @param alterUri URI of the object to replace the old object
     *
     * @return
     */
    public static ModelChange modelChangeAlter(final String subjUri,
                                               final String predUri,
                                               final Object obj,
                                               final Object alter) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ALTER,
                           subjUri,
                           predUri,
                           null,
                           obj,
                           null,
                           alter);
    }

    /**
     * Create a ModelChange object representing a ALTER operation
     *
     * @param subjUri  URI of the subject
     * @param predUri  URI of the predicate
     * @param obj      URI of the object
     * @param alterUri URI of the object to replace the old object
     *
     * @return
     */
    public static ModelChange modelChangeAlter(final String subjUri,
                                               final String predUri,
                                               final Object obj,
                                               final String alterUri) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ALTER,
                           subjUri,
                           predUri,
                           null,
                           obj,
                           alterUri,
                           null);
    }

    /**
     * Create a ModelChange object representing a ALTER operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param objUri  URI of the object
     * @param alter   the object to replace the old object
     *
     * @return
     */
    public static ModelChange modelChangeAlter(final String subjUri,
                                               final String predUri,
                                               final String objUri,
                                               final Object alter) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ALTER, subjUri, predUri, objUri, null, null, alter);
    }

    /**
     * Create a ModelChange object representing a ALTER operation
     *
     * @param subjUri  URI of the subject
     * @param predUri  URI of the predicate
     * @param objUri   URI of the object
     * @param alterUri URI of the object to replace the old object
     *
     * @return
     */
    public static ModelChange modelChangeAlter(final String subjUri,
                                               final String predUri,
                                               final String objUri,
                                               final String alterUri) {

        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ALTER, subjUri, predUri, objUri, null, alterUri, null);
    }

    /**
     * Create a ModelChange object representing a ADD operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param obj     the object literal data
     *
     * @return
     */
    public static ModelChange modelChangeAdd(final String subjUri, final String predUri, final Object obj) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ADD, subjUri, predUri, null, obj, null, null);
    }

    /**
     * Create a ModelChange object representing a ADD operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param objUri  URI of the object
     *
     * @return
     */
    public static ModelChange modelChangeAdd(final String subjUri, final String predUri, final String objUri) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_ADD, subjUri, predUri, objUri, null, null, null);
    }

    /**
     * Create a ModelChange object representing a REMOVE operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param obj     the object literal data
     *
     * @return
     */
    public static ModelChange modelChangeRemove(final String subjUri, final String predUri, final Object obj) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_REMOVE, subjUri, predUri, null, obj, null, null);
    }

    /**
     * Create a ModelChange object representing a REMOVE operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param objUri  URI of the object
     *
     * @return
     */
    public static ModelChange modelChangeRemove(final String subjUri, final String predUri, final String objUri) {
        return modelChange(ModelChange.MODEL_CHANGE_OPERATION_REMOVE, subjUri, predUri, objUri, null, null, null);
    }

    /**
     * Create a ModelChange object representing a REMOVE operation
     *
     * @param subjUri URI of the subject
     * @param predUri URI of the predicate
     * @param objUri  URI of the object
     *
     * @return
     */
    public static ModelChange modelChange(final String operation,
                                          final String subjUri,
                                          final String predUri,
                                          final String objUri,
                                          final Object obj,
                                          final String alterUri,
                                          final Object alter) {
        return new ModelChange() {
            public String getOperation() {
                return operation;
            }

            public Object getStatementObject() {
                return obj;
            }

            public String getStatementObjectURI() {
                return objUri;
            }

            public String getStatementPredicateURI() {
                return predUri;
            }

            public String getStatementSubjectURI() {
                return subjUri;
            }

            public Object getAlterObject() {
                return alter;
            }

            public String getAlterObjectURI() {
                return alterUri;
            }

            public String toString() {
                return "[ModelChange: " + getOperation() + "; (" + getStatementSubjectURI() + ","
                       + getStatementPredicateURI()
                       + ",[" +
                       getStatementObject() + " / " + getStatementObjectURI() + "]) "
                       + (getAlterObject() != null || getAlterObjectURI() != null ? "-> " + getAlterObject() + " / "
                                                                                    + getAlterObjectURI() : "")
                       + " ]";
            }
        };
    }
}
