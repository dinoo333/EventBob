#!/bin/sh
# Runs the tests of io.eventbob.core in <checkout> with the agent attached, then checks the trace.
# Usage: run.sh <checkout of EventBob> <run name>
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
export JAVA_HOME=${MODEL_WRAPPER_JDK:-/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home}
TRACE="$HERE/runs/$2.jsonl"
cd "$1"
mvn -q -o -pl io.eventbob.core test -Dmaven.test.failure.ignore=true \
  -DargLine="-javaagent:$HERE/build/agent.jar=io.modelwrapper.binding.CoreBinding,$TRACE" \
  > "$HERE/runs/$2.maven.log" 2>&1 || echo "maven failed; see runs/$2.maven.log"
grep -h "Tests run" io.eventbob.core/target/surefire-reports/*.txt \
  | awk '{t+=$3; f+=$5; e+=$7} END {print "unit tests: "t" run, "f" failures, "e" errors"}' \
  > "$HERE/runs/$2.report.txt"
grep -l -E "FAILURE|ERROR" io.eventbob.core/target/surefire-reports/*.txt 2>/dev/null \
  | xargs -I{} grep -h -E "^[a-zA-Z_]+.*<<< (FAILURE|ERROR)" {} \
  | sed 's/ -- Time.*<<</ <<</' >> "$HERE/runs/$2.report.txt" || true
python3 "$HERE/check_trace.py" "$HERE/../core-conversion/theory.md" "$TRACE" >> "$HERE/runs/$2.report.txt"
grep -v "NOT BOUND  " "$HERE/runs/$2.report.txt"
