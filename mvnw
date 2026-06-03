#!/usr/bin/env sh
# Minimal Maven Wrapper script
PRG="$0"
# resolve symlinks
while [ -h "$PRG" ]; do
  ls=$(ls -ld "$PRG")
  link=$(expr "$ls" : '.*-> \(.*\)$')
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG=$(dirname "$PRG")"/"$link
  fi
done
SCRIPT_DIR=$(cd "$(dirname "$PRG")" && pwd -P)
WRAPPER_JAR="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_MULTI_MODULE_PROP="-Dmaven.multiModuleProjectDirectory=$SCRIPT_DIR"
if [ ! -f "$WRAPPER_JAR" ]; then
  echo "maven-wrapper.jar not found in .mvn/wrapper/."
  echo "Run the included PowerShell helper 'scripts\download-maven-wrapper.ps1' or generate the wrapper locally with Maven."
  exit 1
fi
exec java $MAVEN_MULTI_MODULE_PROP -cp "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"
