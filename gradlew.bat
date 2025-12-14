@echo off
set DIR=%~dp0
set APP_HOME=%DIR:~0,-1%
set DEFAULT_JVM_OPTS=-Xmx64m
set GRADLE_WRAPPER_JAR=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar
if not exist "%GRADLE_WRAPPER_JAR%" (
    echo Gradle wrapper JAR not found at %GRADLE_WRAPPER_JAR%
    exit /b 1
)
java %DEFAULT_JVM_OPTS% -classpath "%GRADLE_WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
