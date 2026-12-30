# otel-honeycomb-dbm

A stand-alone Java echo server whose socket handler is instrumented with
OpenTelemetry and feature flags, sending traces to Honeycomb.

Each connection is one `echo` span carrying the flag treatments as
`split.*` attributes. When `next_step` is `on`, every line received adds a
`next_step` child span.

## Feature flags

The Split SDK has been replaced by `SplitStub`, which serves `on` for every
flag unless `flags.properties` says otherwise. The file is re-read on each
connection, so you can flip a flag and reconnect without restarting.

## Run

1. Build: `mvn clean package`
2. Download the Honeycomb agent into the project root as
   `honeycomb-opentelemetry-javaagent.jar`
   ([releases](https://github.com/honeycombio/honeycomb-opentelemetry-java/releases)).
3. `export HONEYCOMB_API_KEY=<your ingest key>`
4. `./run.bash`
5. In another terminal: `nc localhost 5009`, type lines, then `QUIT`.

Traces appear in the Honeycomb dataset `my-split-service`.
