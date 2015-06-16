# Cassette

You play, We replay (by recording manual test and converting it to test code)


## Intermediate Representation

Package `com.google.gct.cassette.ir` corresponds to the intermediate
representation (IR in short) that represents UI events on the (virtual/real)
device (`ui_event.proto`) and user's post manipulations, such as adding
assertions (TBD).


### Compilation

IntelliJ will identify `.proto` files and recommends to use `Protobuf Facet`.
After install that plugin, right-click `.proto` files then you can see
`Compile ...proto` item.

Another harder way is to compile `.proto` files by hand.
Install [Protocol Buffer][protoc].  After checking `protoc` compiler is
available anywhere, run the following:

    <idea> $ cd ../studio/google/cloud/testing/google-cloud-cassette/
    <cassette> $ protoc --java_out=src src/com/google/gct/cassette/ir/ui_event.proto

It will generate `IR.java` under package `com.google.gct.cassette.ir`.


## Logging Service

Directory `logging-service/` itself includes an Android Studio project
for Cassette Logging Service.  You can compile, assemble, and copy
the generated `.dex` file to `resources` folder by:

    <idea> $ cd ../studio/google/cloud/testing/google-cloud-cassette/logging-service
    <logging> $ gradle copyDex

Refer to the top-level `build.gradle` file in `logging-service/` for more details.


### Dependency

This logging service relies on IR, as it will generate event logs based on
that representation.  That IR in turn depends on the Protocol Buffer.
The source path towards `IR.java` (`sourceSets`) and
the compile dependency on protobuf-2.5.0 (`dependencies`) are
set in `build.gradle` file under `logging-service/app/` folder.


[protoc]: https://developers.google.com/protocol-buffers/
