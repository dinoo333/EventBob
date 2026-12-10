#!/bin/sh
# Builds build/agent.jar: the agent and the core binding. Needs JDK 25 (java.lang.classfile).
set -e
cd "$(dirname "$0")"
JAVA_HOME=${MODEL_WRAPPER_JDK:-/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home}
rm -rf build && mkdir build
"$JAVA_HOME/bin/javac" -Xlint:all -Werror -d build/classes $(find agent binding -name "*.java")
printf 'Premain-Class: io.modelwrapper.agent.Agent\n' > build/manifest.txt
"$JAVA_HOME/bin/jar" cfm build/agent.jar build/manifest.txt -C build/classes .
