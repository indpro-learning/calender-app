#!/usr/bin/env sh

APP_HOME=$(dirname "$0")
APP_HOME=$(cd "$APP_HOME" && pwd)

DEFAULT_JVM_OPTS="-Xmx64m" 

GRADLE_WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$GRADLE_WRAPPER_JAR" ]; then
  echo "Gradle wrapper JAR not found at $GRADLE_WRAPPER_JAR" >&2
  exit 1
fi

java $DEFAULT_JVM_OPTS -classpath "$GRADLE_WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
