These tests run through Fabric Loader's JUnit integration on each Fabric target. Minecraft's
`PlayerList` is transformed by the production tkChat mixin before its real broadcast methods run.
The server and recipients are mocks, so tests can assert that neither native logging nor player
delivery occurs without opening a network listener. Console, system, overlay, and lifecycle messages
exercise the surrounding paths as well.

The test-only dependency override removes SignedVelocity from the test runtime's requirements.
`ChatCoordinationMixin` models its `HEAD` injection at priority 1 and verifies that a decision is
consumed before tkChat suppresses delivery. This catches an early `ALLOW_CHAT_MESSAGE` cancellation
that would otherwise strand decisions. It does not replace a gameplay test with real SignedVelocity
and authenticated clients. The override and probe are never included in release jars.

Run all Fabric targets, including the 26.4 RC 1 preview, with:

```sh
./gradlew :fabric-1-21:test :fabric-26-1:test :fabric-26-2:test :fabric-26-3:test :fabric-26-4-rc-1:test
```
