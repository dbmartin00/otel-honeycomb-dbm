#!/bin/bash
# The key comes from the environment; checked before set -x so it is never echoed.
: "${HONEYCOMB_API_KEY:?set HONEYCOMB_API_KEY before running, e.g. export HONEYCOMB_API_KEY=...}"
set -x
export SERVICE_NAME=my-split-service
export HONEYCOMB_API_KEY
export HONEYCOMB_DATASET=split-dbm
java -javaagent:honeycomb-opentelemetry-javaagent.jar -jar target/honeycomb-0.0.1-SNAPSHOT.jar
