# Sensory movement in 0.1.19-dev

Visual-only Sakanade no longer interrupts an existing mob route on activation. Motor and Complete request a reachable retreat route on the horizontal plane while a mob has a live target in its level. The route update runs at most once every five ticks for each affected mob. Mounted mobs do not receive retreat routing. Sensory inversion does not replace the real target.

A mob keeps using its existing path after Sakanade only if the addon did not install that path or the native AI has already replaced it. Cleanup checks exact path identity. It runs on the next mob update after the effect ends or the target becomes invalid, and on level departure. If an unreachable destination produces no route, the addon does not install it. The existing look control remains a brief native look request.

The dedicated fixture casts Visual and Motor through the real Sakanade slot on a stone test platform. It checks the native approach route, confirms Visual leaves it intact, inspects the Motor route's direction and checks both removal cases. One preserves the target while removing the owned route. The other preserves an independently installed newer route.

The client uses NeoForge's movement input event to reverse effective horizontal directions. Minecraft 1.21.1 reads those directional booleans when a local player steers a boat. The fixture uses ordinary mapped forward input on a connected client and reads the actual boat's native inputs. This scope leaves jump, dismount, vertical flight and saved key mappings alone. Other mounts, swimming, flight, touch launchers, and physical controllers retain their earlier verification status.

On the two-client test, the boat read forward before casting, backward during the effect, and forward after its natural expiry while the same mapped action was held. The caster used the native server slot handler. This verifies the boat's directional inputs, without measuring travel distance or handling on water. Compile NetworkProbe.java and NetworkClient.java in the test-only mod and use -Dinversion.boatMotor=true on the server and clients to replay it. See evidence/perception-boat.txt.
