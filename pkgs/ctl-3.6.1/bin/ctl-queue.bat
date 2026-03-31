:: Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
::
:: Licensed under the Apache License, Version 2.0 (the "License");
:: you may not use this file except in compliance with the License.
:: You may obtain a copy of the License at
::
::     http://www.apache.org/licenses/LICENSE-2.0
::
:: Unless required by applicable law or agreed to in writing, software
:: distributed under the License is distributed on an "AS IS" BASIS,
:: WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
:: See the License for the specific language governing permissions and
:: limitations under the License.
:: $RCSfile$
::
:: $Revision: 1084 $
::
@ECHO off
setlocal
GOTO:Start

:Start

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
                          "-Duser.java_home=%JAVA_HOME%" ^
                          "-Dctl.home=%CTL_HOME%" ^
                          "-Dctl.base=%CTL_BASE%" ^
                          -cp "%CTL_HOME%\classes;%ANT_HOME%\lib\ant.jar;%ANT_HOME%\lib\ant-launcher.jar;%ANT_HOME%\lib\regexp-1.5.jar;%ANT_HOME%\lib\ant-apache-regexp.jar" ^
                          launcher.CtlQueueLauncher %*

IF NOT "%ERRORLEVEL%"=="0" GOTO:EXITSetup



:EXITSetup

EXIT /B %ERRORLEVEL%



