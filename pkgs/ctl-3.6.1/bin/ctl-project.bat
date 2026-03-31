:: depot-setup.bat
::
:: $Revision: 1084 $
::
@ECHO off
setlocal
GOTO:Start

:Start

IF DEFINED USER (
   set USER_NAME=%USER%
) ELSE (
   set USER_NAME=%USERNAME%
)


IF NOT DEFINED CTL_HOME (
   ECHO CTL_HOME not set
   GOTO:EOF
)

IF NOT DEFINED CTL_BASE (
   ECHO CTL_BASE not set
   GOTO:EOF
)


IF "%CTL_HOME%"=="%CTL_BASE%" (
   ECHO CTL_HOME and CTL_BASE cannot be the same directory path, CTL_HOME and CTL_BASE are set to %CTL_HOME%
   GOTO:EOF
)

IF NOT EXIST "%CTL_BASE%\etc\profile.bat" (
   ECHO Unable to source %CTL_BASE%\etc\profile.bat
   GOTO:EOF
) ELSE (
	CALL "%CTL_BASE%\etc\profile.bat"
)

IF NOT DEFINED ANT_HOME (
	SET ANT_HOME=%CTL_HOME%\pkgs\apache-ant-1.8.1
)

IF "%JAVA_HOME%" =="" (
   echo JAVA_HOME not set
   GOTO:EOF
)
IF NOT EXIST "%JAVA_HOME%\bin\java.exe" (
   ECHO JAVA_HOME not set or set incorrectly
   GOTO:EOF
)


set Path=%JAVA_HOME%\bin:%ANT_HOME%\bin:%Path%

CALL %JAVA_HOME%\bin\java "-Dant.home=%ANT_HOME%" ^
                          "-Dctl.home=%CTL_HOME%" ^
                          "-Dctl.base=%CTL_BASE%" ^
                          "-Duser.name=%USER_NAME%" ^
                           -Djava.protocol.handler.pkgs="com.sun.net.ssl.internal.www.protocol"  ^
                           -Djavax.net.ssl.trustStore="%CTL_BASE%\etc\truststore" ^
                           -Djavax.net.ssl.trustStoreType="jks"  ^
                          -cp "%CTL_HOME%\classes;%ANT_HOME%\lib\xerces-2.6.0.jar;%ANT_HOME%\lib\xml-apis.jar" ^
                          launcher.CtlProjectLauncher %*

IF NOT "%ERRORLEVEL%"=="0" GOTO:EXITSetup



:EXITSetup

EXIT /B %ERRORLEVEL%



