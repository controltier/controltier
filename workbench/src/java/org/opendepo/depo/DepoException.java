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
// $Id: DepoException.java 6782 2007-01-23 21:38:28Z gschueler $
//
package org.opendepo.depo;

/**
 * DepoException is thrown for all errors in the Depo API. It contains 
 * error codes as defined in {@link DepoErrorCodes}.
 *
 * @see org.opendepo.depo.DepoErrorCodes
 */
public final class DepoException extends Exception {
    public int errorCode = DepoErrorCodes.UNKNOWN_ERROR;
    public int vendorErrorCode = 0;

    public DepoException () {
        super();
    }

    public DepoException(String message) {
        super(message);
    }

    public DepoException(String message, Throwable e) {
        super(message, e);
    }

    public DepoException(Throwable e) {
        super(e);
    }

    public DepoException (int errorCode) {
        this(errorCode, 0, "");
    }

    public DepoException(int errorCode, Throwable e) {
        this(errorCode, 0, "", e);
    }

    public DepoException(int errorCode, String message) {
        this(errorCode, 0, message);
    }

    public DepoException(int errorCode, String message, Throwable e) {
        this(errorCode, 0, message, e);
    }

    public DepoException (int errorCode, int vendorErrorCode) {
        this(errorCode, vendorErrorCode, "");
    }

    public DepoException(int errorCode, int vendorErrorCode, Throwable e) {
        this(errorCode, vendorErrorCode, "", e);
    }

    public DepoException (int errorCode, int vendorErrorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.vendorErrorCode = vendorErrorCode;
    }

    public DepoException(int errorCode, int vendorErrorCode, String message, Throwable e) {
        super(message, e);
        this.errorCode = errorCode;
        this.vendorErrorCode = vendorErrorCode;
    }
}

