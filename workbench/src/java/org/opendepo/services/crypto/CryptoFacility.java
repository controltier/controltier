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
 * CryptoFacility.java
 * 
 * User: greg
 * Created: Dec 20, 2004 5:34:05 PM
 * $Id: CryptoFacility.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.crypto;


import java.util.*;
import java.util.jar.JarFile;
import java.security.*;
import java.security.spec.KeySpec;
import java.security.spec.DSAPrivateKeySpec;
import java.security.cert.*;
import java.io.*;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.DESKeySpec;

import org.opendepo.utils.Base64;
import org.apache.log4j.Logger;

/**
 * CryptoFacility provides methods to encrypt and decrypt using the secret key
 * defined in a properties file named "crypto.properties".
 * This properties file is expected to contain:
 * <ul>
 * <li>workbench.crypto.namedKeys=storage</li>
 * <li>workbench.crypto.storage.key=<i>&lt;DES key as Base64 text&gt;</i></li>
 * </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class CryptoFacility {
    private static Logger logger = Logger.getLogger(CryptoFacility.class.getName());
    private static CryptoFacility instance=null;
    private static Properties cryptoProps=null;
    private static KeyStore keystore=null;
    private static Key secretKey=null;
    private static String cipherName = null;
    private static final String DEFAULT_CIPHER_NAME= "DES";
    private static final String DEFAULT_KEY_ALGORITHM= "DES";
    private static final String PROPERTIES_FILE = "crypto.properties";
    private static final String NAMEDKEYS_PROPERTY_NAME = "workbench.crypto.namedKeys";
    private static final String KEYSTORE_PROPERTY_NAME = "workbench.crypto.keystore";
    private static final String KEYSTORE_PASSWD_PROPERTY_NAME = "workbench.crypto.keystore.password";
    private static final String JARSIGNING_ALIAS_PROPERTY_NAME = "workbench.crypto.jarSigning.keystoreAlias";
    private static JARVerifier jarVerifier;
    private static final String JARSIGNING_ENABLED_PROPERTY_NAME = "workbench.crypto.jarSigning.enabled";

    /**
     * Return the singleton instance of CryptoFacility.
     * @return
     */
    public static synchronized CryptoFacility instance(){
        if(null==instance){
            instance = new CryptoFacility();
        }
        return instance;
    }

    private CryptoFacility(){

    }

    /**
     * An exception of the crypto facility.
     */
    public static final class CryptoException extends Exception{
        public CryptoException(String s) {
            super(s);
        }

        public CryptoException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public CryptoException(Throwable throwable) {
            super(throwable);
        }

        public CryptoException() {
            super();
        }
    }

    /**
     * Encrypt a String and return a Base64 encoded ciphertext string
     * @param input the cleartext string
     * @return A String with Base64 ciphertext
     * @throws CryptoException
     */
    public final String encryptString(String input) throws CryptoException{
        try {
            logger.debug("encrypting string: " + input);
            byte[] ciphertext = encryptInternal(input.getBytes());
            return new String(Base64.encode(ciphertext));
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Unable to encrypt string", e);
        }
    }

    /**
     * Encrypt data and return the encrypted data
     * @param input cleartext data
     * @return ciphertext data
     * @throws CryptoException
     */
    public final byte[] encryptBytes(byte[] input) throws CryptoException{
        try {
            return encryptInternal(input);
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Unable to encrypt data", e);
        }
    }

    /**
     * Decrypt a Base64 encoded ciphertext and return the cleartext as a String.
     * @param input ciphertext encoded as a String in Base64
     * @return decrypted cleartext as a String
     * @throws CryptoException
     */
    public final String decryptString(String input) throws CryptoException{
        if(!Base64.isBase64(input)){
            throw new CryptoException("Input is not Base64");
        }
        try {
            byte[] cleartext = decryptInternal(Base64.decode(input.getBytes()));
            return new String(cleartext);
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Unable to decrypt string", e);
        }
    }

    /**
     * Decrypt data and return the unencrypted data
     *
     * @param input ciphertext data
     *
     * @return cleartext data
     *
     * @throws CryptoException
     */
    public final byte[] decryptBytes(byte[] input) throws CryptoException {
        try {
            return decryptInternal(input);
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Unable to decrypt data", e);
        }
    }

    private static synchronized  Properties loadProps() throws CryptoException{
        if(null==cryptoProps){
            cryptoProps = new Properties();
            //load crypto.properties
            java.net.URL mod = CryptoFacility.class.getClassLoader().getResource(PROPERTIES_FILE);
            if (null == mod) {
                logger.warn("Unable to find plugin modules configuration file: " + PROPERTIES_FILE);
            } else {
                try {
                    cryptoProps.load(mod.openStream());
                } catch (IOException e) {
                    logger.fatal("Exception during crypto properties file loading", e);
                    throw new CryptoException("Unable to load properties file: " + e.getMessage(), e);
                }
            }
            logger.debug("CryptoFacility loaded properties: " + cryptoProps.keySet());
        }
        return cryptoProps;
    }

    private static synchronized String getJARSigningAlias() throws CryptoException{
        Properties p = loadProps();
        String signingAlias = p.getProperty(JARSIGNING_ALIAS_PROPERTY_NAME);
        if (null == signingAlias) {
            throw new CryptoException(
                "Keystore alias to sign jar files not found in properties: " + JARSIGNING_ALIAS_PROPERTY_NAME);
        }
        return signingAlias;
    }

    private static synchronized KeyStore getKeyStore() throws CryptoException{
        if(keystore==null){
            try {
                Properties p = loadProps();
                String keystoreLoc = p.getProperty(KEYSTORE_PROPERTY_NAME);
                if(null==keystoreLoc){
                    throw new CryptoException("Keystore file property not found: " + KEYSTORE_PROPERTY_NAME);
                }
                String passwdStr = p.getProperty(KEYSTORE_PASSWD_PROPERTY_NAME);
                if(null==passwdStr){
                    logger.warn("Keystore password property not found: " + KEYSTORE_PASSWD_PROPERTY_NAME);
                }

                InputStream fileIn = CryptoFacility.class.getClassLoader().getResourceAsStream(keystoreLoc);
                if(null==fileIn){
                    throw new CryptoException("Unable to read keystore file.");
                }
                keystore = KeyStore.getInstance("JKS");
                char[] keystorePassword = passwdStr == null ? null : passwdStr.toCharArray();
                keystore.load(fileIn, keystorePassword);
                fileIn.close();
            }catch(CryptoException e){
                throw e;
            } catch (Exception e) {
                logger.error("Could not load keystore: " + e.getMessage());
                throw new CryptoException("Could not load keystore: " + e.getMessage(), e);
            }
        }
        return keystore;
    }

    private static synchronized JARVerifier getJARVerifier() throws CryptoException{
        if(null==jarVerifier){
            KeyStore keyStore = getKeyStore();
            String alias = getJARSigningAlias();
            try {
                java.security.cert.Certificate[] chain = keyStore.getCertificateChain(alias);
                if (chain == null) {
                    throw new CryptoException("Certificate chain for alias " + alias + " was not found");
                }
                X509Certificate certChain[] = new X509Certificate[chain.length];


                CertificateFactory cf = CertificateFactory.getInstance("X.509");
                for (int count = 0; count < chain.length; count++) {
                    ByteArrayInputStream certIn = new ByteArrayInputStream(chain[0].getEncoded());
                    X509Certificate cert = (X509Certificate) cf.generateCertificate(certIn);
                    certChain[count] = cert;
                }

                jarVerifier = new JARVerifier(certChain);
                return jarVerifier;
            } catch (Exception e) {
                logger.error("Could not create JARVerifier: " + e.getMessage(), e);
                throw new CryptoException("Could not create JARVerifier: " + e.getMessage(), e);
            }
        }else{
            return jarVerifier;
        }
    }

    /**
     * Return true if JAR signing is enabled.
     * @return
     * @throws CryptoException
     */
    public final boolean isEnabledJarSigning() throws CryptoException {
        return false;
//        Properties p = loadProps();
//        String keysgnProp = p.getProperty(JARSIGNING_ENABLED_PROPERTY_NAME);
//        if(null==keysgnProp)
//            return false;
//        return new Boolean(keysgnProp).booleanValue();
    }
    /**
     * Verify that a JAR file is signed
     * @param input the JAR file to verify
     * @throws CryptoException if there is an error trying to verify
     * @throws JARVerifier.VerifierException if the JAR failed verification
     * @throws IOException if there was an error trying to verify
     * @throws CertificateException if there was a certificate error
     */
    public final void verifyJarFile(JarFile input) throws CryptoException, JARVerifier.VerifierException,
                                                                 IOException, CertificateException {
        JARVerifier jarVerifier = getJARVerifier();

        jarVerifier.verifySingleJarFile(input);

    }
    /**
     * Sign a JAR file and write the output to the outputstream.
     * @param input JAR file to sign.
     * @param output OutputStream to write to.  Stream is not closed by this method.
     * @throws CryptoException
     */
    public final void signJarFile(JarFile input, OutputStream output) throws CryptoException {
        throw new UnsupportedOperationException("jar signing is not available");
//        JARSigner jarSigner = getJARSigner();
//
//        try {
//            jarSigner.signJarFile(input, output);
//        } catch (Exception e) {
//            throw new CryptoException("Unable to sign JAR file: " + e.getMessage(), e);
//        }
    }

    private static synchronized Key getKey() throws CryptoException {
        if (null == secretKey) {

            try {
                Properties p = loadProps();
                String apps = p.getProperty(NAMEDKEYS_PROPERTY_NAME);
                if (null != apps) {
                    String[] appAr = apps.split(",");
                    for (int i = 0; i < appAr.length; i++) {
                        String name = appAr[i].trim();
                        if ("storage".equals(name)) {
                            logger.debug("reading key \"storage\"");
                            //only key name at the moment.
                            cipherName = p.getProperty("workbench.crypto." + name + ".cipher");
                            if (null == cipherName) {
                                cipherName = DEFAULT_CIPHER_NAME;
                            }
                            Cipher cipher = Cipher.getInstance(cipherName);
                            String keyAlg = p.getProperty("workbench.crypto." + name + ".keyAlgorithm");
                            if (null == keyAlg) {
                                keyAlg = DEFAULT_KEY_ALGORITHM;
                            }
//                                String keyWrapped = p.getProperty("workbench.crypto." + name + ".keyWrapped");
//                                if (null != keyWrapped && !Base64.isBase64(keyWrapped)) {
//                                    throw new CryptoException("Secret key (wrapped) is invalid (not base 64)");
//                                }
//                                if (null != keyWrapped && Base64.isBase64(keyWrapped)) {
//
//                                    cipher.init(Cipher.UNWRAP_MODE, (Key) null);
//                                    secretKey
//                                    = cipher.unwrap(Base64.decode(keyWrapped), keyAlg, Cipher.SECRET_KEY);
//                                } else {

                            String keyStr = p.getProperty("workbench.crypto." + name + ".key");
                            if (null == keyStr) {
                                throw new CryptoException("No secret key named \"storage\" defined");
                            }
                            if (!Base64.isBase64(keyStr)) {
                                throw new CryptoException("Secret key is invalid (not base 64)");
                            }
                            byte[] keyData = Base64.decode(keyStr);
//                                SecretKeySpec secretKeySpec = new SecretKeySpec(keyData, keyAlg);

                            DESKeySpec secretKeySpec = new DESKeySpec(keyData);
                            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(keyAlg);
                            secretKey = keyFactory.generateSecret(secretKeySpec);
                            logger.debug("created key for storage");
//                                }

                        }
                    }

                }
            } catch (GeneralSecurityException e) {
                throw new CryptoException("Error loading key:" + e.getMessage(), e);
            }

        }
        return secretKey;

    }

    private byte[] encryptInternal(byte[] cleartext) throws NoSuchAlgorithmException, NoSuchPaddingException,
                                                                  BadPaddingException,
                                                                  IllegalBlockSizeException, InvalidKeyException,
                                                                  CryptoException {
        Cipher cipher;
        Key key = getKey();

        // Create the cipher
        cipher = Cipher.getInstance(cipherName);


        // Initialize the cipher for encryption
        cipher.init(Cipher.ENCRYPT_MODE, key);


        // Encrypt the cleartext
        return cipher.doFinal(cleartext);

    }
    private byte[] decryptInternal(byte[] ciphertext) throws NoSuchAlgorithmException, NoSuchPaddingException,
                                                                   BadPaddingException,
                                                                   IllegalBlockSizeException, InvalidKeyException,
                                                                   CryptoException {
        Cipher cipher;
        Key key = getKey();

        // Create the cipher
        cipher = Cipher.getInstance(cipherName);


        // Initialize the cipher for decryption
        cipher.init(Cipher.DECRYPT_MODE, key);

        // Decrypt the ciphertext
        return cipher.doFinal(ciphertext);
    }
}
