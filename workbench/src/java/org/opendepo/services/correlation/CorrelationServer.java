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
 * CorrelationServer.java
 * 
 * User: greg
 * Created: Jun 23, 2005 3:08:56 PM
 * $Id: CorrelationServer.java 9981 2010-05-14 16:32:03Z gschueler $
 */
package org.opendepo.services.correlation;


import com.controltier.shared.reports.Constants;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.MDC;
import org.apache.log4j.net.SocketNode;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;


/**
 * CorrelationServer is a small daemon thread which listens on a specific port, and uses {@link SocketNode}
 * to log incoming Log4j events.  
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9981 $
 */
public class CorrelationServer {
    public static final Logger log = Logger.getLogger(CorrelationServer.class);
    private static boolean finished = false;
    private static Thread serverThread;

    private static class worker implements Runnable{
        private ServerSocket serverSocket;
        private worker(ServerSocket serverSocket) throws IOException {
            this.serverSocket = serverSocket;
        }
        public void run() {

            while (!finished) {
                try {
                    if (Thread.interrupted()) {
                        continue;//check interrupt before waiting for socket accept
                    }
                    Socket socket = serverSocket.accept();
                    MDC.put(Constants.MDC_REMOTE_HOST_KEY, socket.getInetAddress().getHostName());
                    new Thread(new SocketNode(socket,
                                              LogManager.getLoggerRepository())).start();
                    MDC.remove(Constants.MDC_REMOTE_HOST_KEY);
                    
                } catch (SocketTimeoutException e) {
                    //accept() method timed out.
                } catch (Exception e) {
                    log.info("Exception during correlation server thread: " + e.getMessage(), e);
                }
            }
            try {
                serverSocket.close();
            } catch (IOException e) {

            }
        }
    }
    /**
     * Begin the server on the given port if it has not already been started.
     * @param port
     * @throws IOException
     */
    public synchronized static void begin(int port) throws IOException {
        if (null == serverThread) {
            finished = false;
            log.info("Listening on port " + port);
            ServerSocket serverSocket = new ServerSocket(port);
            serverSocket.setSoTimeout(5000);
            serverThread = new Thread(new worker(serverSocket));
            serverThread.start();
        }
    }

    /**
     * interrupt the server and finish.
     */
    public synchronized static void finish() {
        finished = true;
        if (null != serverThread) {
            serverThread.interrupt();
        }
        serverThread = null;
    }
}
