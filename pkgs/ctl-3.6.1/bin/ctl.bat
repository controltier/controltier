:: ad.bat
::
:: $Revision: 1022 $
::
@ECHO off
setlocal

IF DEFINED USER (
   set USER_NAME=%USER%
) ELSE (
   set USER_NAME=%USERNAME%
)

IF NOT DEFINED CTL_BASE (
   ECHO CTL_BASE not set
   GOTO:EOF
)

IF NOT EXIST "%CTL_BASE%\etc\profile.bat" (
   ECHO Unable to source %CTL_BASE%\etc\profile.bat
   GOTO:EOF
) ELSE (
	CALL "%CTL_BASE%\etc\profile.bat"
)

IF NOT EXIST "%ANT_HOME%\bin\ant.bat" (
    ECHO ANT_HOME not configured or non-existent.
   GOTO:EOF
)

IF NOT DEFINED CTIER_USER_FILE (
   set ctier_userinfo_file=%USERPROFILE%\.frameworkUser
) ELSE (
   set ctier_userinfo_file=%CTIER_USER_FILE%
)


::echo Classpath is %cp%
SET cp=%CTL_HOME%\classes;%ANT_HOME%\lib\xerces-2.6.0.jar;%ANT_HOME%\lib\xml-apis.jar;%ANT_HOME%\lib\java-mail-1.4.jar;%ANT_HOME%\lib\java-activation-1.1.jar



::
:: run Commander
::
call "%JAVA_HOME%\bin\java.exe" ^
        -Xms64m -Xmx128m ^
	-classpath "%cp%" ^
        -Dcmdr.classname=%CMDR_CLASSNAME% ^
        -Djava.protocol.handler.pkgs="com.sun.net.ssl.internal.www.protocol"  ^
        -Djavax.net.ssl.trustStore="%CTL_BASE%\etc\truststore" ^
        -Djavax.net.ssl.trustStoreType="jks"  ^
	-Dctl.base="%CTL_BASE%" ^
	-Dctl.home="%CTL_HOME%" ^
	-Dant.home="%ANT_HOME%" ^
	-Dcontext.user="%USER_NAME%" ^
	-Duser.name="%USER_NAME%" ^
	-Dframework.userinfo="%ctier_userinfo_file%" ^
        -Dctl.traceExceptions="%CTL_TRACE_EXCEPTIONS%" ^
        -Dctl.cli.terse="%CTL_CLI_TERSE%" ^
	launcher.CtlLauncher %*
