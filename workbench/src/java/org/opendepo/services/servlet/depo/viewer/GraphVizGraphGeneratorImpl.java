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
 * GraphUtil.java
 *
 * Created on October 22, 2002, 5:01 PM
 * $Id: GraphVizGraphGeneratorImpl.java 8009 2008-03-31 21:19:40Z gschueler $
 */

//package org.opendepo.services.viewer;
package org.opendepo.services.servlet.depo.viewer;


import org.apache.log4j.Logger;

import java.io.*;
import java.util.HashMap;
import java.util.Map;


/**
 * GraphGenerator implementation that uses an external executable from the GraphViz application.
 *
 * @author greg
 * @see {@link GraphVizDataGeneratorImpl}
 */
class GraphVizGraphGeneratorImpl implements GraphGenerator {


    private static HashMap imageFormatsMap;

    static {
        imageFormatsMap = new HashMap();
        imageFormatsMap.put("jpg", "image/jpeg");
        imageFormatsMap.put("gif", "image/gif");
        imageFormatsMap.put("png", "image/png");
        imageFormatsMap.put("dot", "text/plain");
        imageFormatsMap.put("svg", "image/svg+xml");
    }

    /**
     * return map of supported image identifiers to mime types
     *
     * @return
     */
    public static Map supportedImageFormatsMap() {
        return new HashMap(imageFormatsMap);
    }

    Logger logger = Logger.getLogger(GraphVizGraphGeneratorImpl.class);


    public static String DOT = "dot";

    public static int MAXIMAGESIZE = 1024 * 500; //max image file size in bytes

    private String docPath;
    private String baseURL;
    private String fontPath;
    private String fontName;
    private String fontSize;

    private boolean printDotErr = true;


    /**
     * Creates a new instance of GraphVizGraphGeneratorImpl The various font properties are set dynamically based on
     * certain system properties.
     * <p/>
     * org.opendepo.depo.DepoConstants.OS_FONT_PATH (if unset or incorrect, generated images will use a default font)
     * <br> org.opendepo.services.servlet.depo.viewer.fontName (default "times")<br>
     * org.opendepo.services.servlet.depo.viewer.fontSize (default "10")<br>
     */
    public GraphVizGraphGeneratorImpl() {
        //TODO
        //configuration of fontName and fontSize...dynamic? static?
        
        fontPath = org.opendepo.depo.DepoConstants.OS_FONT_PATH;
        //fontPath = "/usr/share/fonts/msttcorefonts";
        fontName = System.getProperty("org.opendepo.services.servlet.depo.viewer.fontName", "arial");
        fontSize = System.getProperty("org.opendepo.services.servlet.depo.viewer.fontSize", "10");

    }

    /**
     * get data generator instance
     */
    GraphVizDataGenerator getGenerator() {
        return new GraphVizDataGeneratorImpl(getFontPath(), getFontSize(), getFontName());
    }

    /**
     * set real filesystem path for local files
     */
    public void setDocPath(String path) {
        docPath = path;
    }

    /**
     * get the filesystem path for local files
     */
    public String getDocPath() {
        return docPath;
    }

    /**
     * set baseURL
     */
    public void setBaseURL(String url) {
        baseURL = url;
    }

    /**
     * get the baseURL
     */
    public String getBaseURL() {
        return baseURL;
    }


    /**
     * set the path to look for fonts (used by dot)
     */
    public void setFontPath(String fontPath) {
        this.fontPath = fontPath;
    }

    /**
     * get the path to look for fonts  (used by dot)
     */
    public String getFontPath() {
        return fontPath;
    }


    /**
     * set the name of the font to use (used by dot)
     */
    public void setFontName(String fontName) {
        this.fontName = fontName;
    }

    /**
     * get the name of the font to use (used by dot)
     */
    public String getFontName() {
        return fontName;
    }

    /**
     * set the size of the font to use (as string)(used by dot)
     */
    public void setFontSize(String fontSize) {
        this.fontSize = fontSize;
    }

    /**
     * get the size of the font to use (as string)(used by dot)
     */
    public String getFontSize() {
        return fontSize;
    }

    /**
     * set whether to print STDERR output from executing dot to STDERR
     */
    public void setPrintDotErr(boolean print) {
        printDotErr = print;
    }

    /**
     * get whether to print STDERR output from executing dot to STDERR
     */
    public boolean getPrintDotErr() {
        return printDotErr;
    }

    /**
     * generate graph data before rendering.
     *
     * @param params query parameters
     * @param cached GraphData instance
     *
     * @throws GeneratorException if the GraphData instance is not a GraphVizData instance
     */
    public GraphData generate(GraphQueryParameters params, GraphData cached) throws GeneratorException {
        if (cached != null && !(cached instanceof GraphVizData)) {
            throw new IntException("GraphData instance must also conform to GraphVizData interface");
        }
        return getDotInput(params, (GraphVizData) cached);
    }

    /**
     * get dot language data
     *
     * @param gp   the parameters for generating the graph
     * @param data any pre-cached data, which may be returned in lieu of re-generating the data
     *
     * @return the dot data
     */
    private GraphVizData getDotInput(GraphQueryParameters gp, GraphVizData data) throws GeneratorException {
        if (data != null && data.getDot() != null) {
            return data;
        } else {
            GraphVizDataGenerator gg = getGenerator();
            try {
                return gg.generate(gp, data);
            } catch (GeneratorException ex) {
                throw new IntException("Couldn't generate graph data", ex);
            }
        }
    }


    /**
     * render the image from graph data
     *
     * @param gp      parameters for graph generation
     * @param iParams parameters for image generation
     * @param data    GraphData instance containing the generated graphData
     *
     * @return ImageGraphData instance containing the image data
     *
     * @throws GeneratorException if the GraphData instance is not also a GraphVizData instance
     */
    public ImageGraphData renderImage(GraphQueryParameters gp, GraphImageParameters iParams, GraphData data)
        throws GeneratorException {
        if (!(data instanceof GraphVizData)) {
            throw new IntException("GraphData instance must also conform to GraphVizData interface");
        }
        logger.debug("GraphUtil.renderImage() start, format: " + iParams.getFormat());
        Process proc = runDot("-T" + iParams.getFormat(), getDotInput(gp, (GraphVizData) data));
        //InputStream bis = new BufferedInputStream(proc.getInputStream());
        GraphVizGraphGeneratorImpl.procWaiter wait = new GraphVizGraphGeneratorImpl.procWaiter(proc,
                                                                                               Thread.currentThread(),
                                                                                               10 * 1000);
        wait.start();
        //java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        //writeImage(baos,proc.getInputStream());
        byte[] id = getImageData(proc.getInputStream());
        //byte[] id = baos.toByteArray();
        try {
            logger.debug("GraphUtil.renderImage(), rcvd Image, waiting for proc death");
            proc.waitFor();
        } catch (InterruptedException exc) {

        }
        wait.setFinished(true);
        logErrorStream(proc);
        logger.debug("GraphUtil.renderImage() returning " + id.length + " bytes");
        return GraphDataImpl.ImageGraphDataFromGraphData(data, id, null);
    }

    /**
     * read image data from 'dot' pipe
     *
     * @param dotRead the input stream from the execution pipe of 'dot'
     *
     * @return the image byte array
     *
     * @throws IntException if there is an error
     * @deprecated
     */
    private void writeImage(OutputStream output, InputStream dotRead) throws GeneratorException {
        if (dotRead == null) {
            throw new IntException("Image input stream was null");
        }
        byte[] data = new byte[MAXIMAGESIZE];
        int offset = 0;
        int size = 0;
        try {
            while (size >= 0) {
                size = dotRead.read(data);
                if (size < 0) {
                    break;
                }
                offset += size;
                output.write(data, 0, size);
            }
            output.flush();
            output.close();
            dotRead.close();
        } catch (IOException ex) {
            throw new IntException("IO Error reading Image from pipe:" + ex);
        }
    }

    /**
     * read image data from 'dot' pipe
     *
     * @param dotRead the input stream from the execution pipe of 'dot'
     *
     * @return the image byte array
     *
     * @throws IntException if there is an error
     */
    private byte[] getImageData(InputStream dotRead) throws GeneratorException {
        logger.debug("Generator.getImageData(InputStream) start");
        if (dotRead == null) {
            throw new IntException("Image input stream was null");
        }
        byte[] data = new byte[MAXIMAGESIZE];
        int offset = 0;
        int size = 0;
        int totsize = 0;
        try {
            logger.debug("starting image data read...");
            while (size >= 0) {
                size = dotRead.read(data, offset, MAXIMAGESIZE - totsize);
                if (size < 0) {
                    break;
                }
                offset += size;
                totsize += size;
            }

            logger.debug("ended image data read..., size:" + size + " offset: " + offset + " totsize: " + totsize);
            if (totsize == MAXIMAGESIZE && dotRead.available() > 0) {
                logger.warn("Image data larger than " + MAXIMAGESIZE + " bytes, truncating");
            }
            dotRead.close();
            if (totsize == 0) {
                throw new IntException("Read 0 bytes for Image data");
            }
            byte[] r = new byte[totsize];
            System.arraycopy(data, 0, r, 0, totsize);
            logger.debug("Generator.getImageData(InputStream) return OK");
            return r;
        } catch (IOException ex) {
            throw new IntException("IO Error reading Image from pipe", ex);
        }
    }

    private static interface streamReader {
        public void setInputStream(InputStream stream);
    }

    private class cmapStreamReader extends Thread implements streamReader {
        String cmap;
        InputStream stream;

        public cmapStreamReader() {
        }

        public void setInputStream(InputStream stream) {
            this.stream = stream;
        }

        public void run() {
            //cmap = getCMAP(stream);
        }

        public String getCMAP() {
            return cmap;
        }
    }

    /**
     * return the client-side image map HTML for the given input
     *
     * @param params query parameters
     * @param data   GraphData instance containing the generated graph data
     *
     * @return CMAPGraphData instance containing the CMAP data
     *
     * @throws GeneratorException if the GraphData instance is not also a GraphVizData instance
     */
    public CMAPGraphData renderCMAP(GraphQueryParameters params, GraphData data) throws GeneratorException {
        if (!(data instanceof GraphVizData)) {
            throw new IntException("GraphData instance must also conform to GraphVizData interface");
        }
        Process proc = runDot("-Tcmap", getDotInput(params, (GraphVizData) data));
        GraphVizGraphGeneratorImpl.procWaiter wait = new GraphVizGraphGeneratorImpl.procWaiter(proc,
                                                                                               Thread.currentThread(),
                                                                                               2 * 1000);
        wait.start();

        String cmap = getCMAP(proc.getInputStream());
        try {
            logger.debug("GraphUtil.renderCMAP(), rcvd Image, waiting for proc death");
            //streamer.join(2*1000);
            proc.waitFor();
        } catch (InterruptedException exc) {

        }
        wait.setFinished(true);
        wait.interrupt();
        logErrorStream(proc);
        logger.debug("CMAP data received: " + cmap.length() + " characters");
        //logger.debug("CMAP data received: "+cmap);
        return GraphDataImpl.CMAPGraphDataFromGraphData(data, cmap);
    }

    /**
     * read cmap data from 'dot' pipe
     *
     * @param dotRead the input stream from the execution pipe of 'dot'
     *
     * @return the cmap string
     *
     * @throws IntException if there is an error
     */
    private String getCMAP(InputStream dotRead) throws GeneratorException {
        logger.debug("Generator.getCMAP(InputStream) start");
        if (dotRead == null) {
            return null;
        }
        BufferedReader brin = new BufferedReader(new InputStreamReader(dotRead));
        StringBuffer sb = new StringBuffer();
        String line = "";
        try {
            while (line != null) {
                line = brin.readLine();
                if (line != null) {
                    sb.append(line);
                }
            }
            if ("".equals(line)) {
                throw new IntException("Got no CMAP data");
            }
            logger.debug("Generator.getCMAP(InputStream) end OK");
            return sb.toString();
        } catch (IOException ex) {
            throw new IntException("Error reading pipe: " + ex);
        }
    }

    /**
     * Thread to monitor the externally executed process. If the timeout expires, the process is killed and the parent
     * thread is interrupted.
     */
    private class procWaiter extends Thread {
        Process proc;
        volatile boolean finished;
        Thread watched;
        long timeout;

        public procWaiter(Process p, Thread watched, long timeout) {
            proc = p;
            finished = false;
            this.watched = watched;
            this.timeout = timeout;
        }

        public void run() {
            long start = System.currentTimeMillis();
            long cur = System.currentTimeMillis();
            while (cur - start < timeout && !isFinished()) {
                try {
                    Thread.currentThread().sleep(cur - start);
                } catch (InterruptedException exc) {
                    break;
                }
                cur = System.currentTimeMillis();
            }
            if (!isFinished()) {
                //attempt to kill the other thread
                logger.warn("*** procWaiter *** ended after " + timeout + "ms, proc is not finished. destroying..");
                proc.destroy();
                watched.interrupt();
            } else {
                logger.debug("--- procWaiter: ended after " + (cur - start) + "ms, proc is finished.");
            }
        }

        public synchronized void setFinished(boolean finished) {
            this.finished = finished;
        }

        public synchronized boolean isFinished() {
            return finished;
        }
    }

    /**
     * Start an external process executing the GraphViz "dot" command with given command line params, and write the
     * input data to STDIN of the process.
     *
     * @param params The command line flags for 'dot'
     * @param data   GraphVizData containing data for dot
     *
     * @return Process the executing process
     *
     * @throws GeneratorException if an IOException is thrown, or the input data is not present.
     */
    private Process runDot(String params, GraphVizData data) throws GeneratorException {
        if (data.getDot() == null) {
            throw new IntException("dot data not present, cannot run external dot process");
        }

        try {
            //logger.debug("GraphUtil.runDot(), running: " + DOT+" "+params);
            Process p = Runtime.getRuntime().exec(DOT + " " + params);
            //logger.debug("GraphUtil.runDot(), before calling getOutputStream()");
            OutputStreamWriter progOut = new OutputStreamWriter(p.getOutputStream());
            InputStream is = p.getInputStream();//open input stream
            //logger.debug("GraphUtil.runDot(), after calling getOutputStream(). writing data: "+data.getDot());
            
            progOut.write(data.getDot());

            progOut.flush();
            progOut.close();
            logger.debug("wrote " + data.getDot().length() + " chars to pipe");
            //dotInput.close();
            
            //try{ Thread.currentThread().sleep(1000); }catch (InterruptedException exc){}
            
            return p;

        } catch (IOException ex) {
            ex.printStackTrace();
            throw new IntException("Error reading from file or writing to pipe: " + ex);
        }
    }

    /**
     * log any output from STDERR of the given process.
     */
    private void logErrorStream(Process p) {

        if (printDotErr) {
            try {
                InputStream err = p.getErrorStream();
                BufferedReader bread = new BufferedReader(new InputStreamReader(err));
                String l = "";
                while (bread.ready()) {
                    l = bread.readLine();
                    logger.debug(DOT + ":ERROUT: " + l);
                }
                err.close();
            } catch (IOException e) {
                logger.debug("Error reading STDERR stream from dot: " + e);
            }
        }
    }

    /**
     * Exception for GraphVizGraphGeneratorImpl
     */
    public class IntException extends GeneratorException {
        public IntException() {
            super();
        }

        public IntException(String msg) {
            super(msg);
        }

        public IntException(String msg, Throwable source) {
            super(msg, source);
        }

        public IntException(Throwable source) {
            super(source);
        }
    }
}
