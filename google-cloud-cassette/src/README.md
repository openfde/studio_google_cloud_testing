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

[protoc]: https://developers.google.com/protocol-buffers/
