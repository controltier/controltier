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
 * Testo.java
 * 
 * User: greg
 * Created: Jan 3, 2005 10:45:10 AM
 * $Id: GenerateDESKey.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.utils;


import org.opendepo.utils.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.DESKeySpec;
import java.util.*;
import java.security.Key;
import java.security.NoSuchAlgorithmException;


/**
 * GenerateDESKey generates a DES key using the JCE and prints the key in Base64 encoding.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class GenerateDESKey {
    public static void main(String[] args) throws Exception{
        String keyAlg = "DES";
        Key key = getKey("DES");
        System.out.println("Key Format: " + key.getFormat());
        System.out.println("Key Algorithm: " + key.getAlgorithm());
        System.out.println("Key Encoded: " + new String(Base64.encode(key.getEncoded())));
    }

    public static Key getKey(String keytype) throws NoSuchAlgorithmException {
        KeyGenerator keygen = KeyGenerator.getInstance(keytype);
        return keygen.generateKey();
    }
}
