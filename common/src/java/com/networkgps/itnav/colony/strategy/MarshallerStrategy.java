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
 * Marshaller.java
 *
 * Created on December 18, 2003, 10:58 AM
 * $Id: MarshallerStrategy.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.strategy;

import com.networkgps.itnav.colony.*;

import java.io.Reader;

/**
 *
 * @author  greg
 */
public interface MarshallerStrategy {
    public String marshall(Marshallable bean) throws MarshallException;
    public Marshallable unmarshall(String ser) throws MarshallException;

    /**
     * Unmarshall XML into a bean from a reader source.
     *
     * @throws com.networkgps.itnav.colony.MarshallException if input is null, if there was a Castor exception, or if the unmarshalled object was
     *                           null or not a Marshallable instance.
     */
    public Marshallable unmarshall(Reader reader) throws MarshallException;
}
