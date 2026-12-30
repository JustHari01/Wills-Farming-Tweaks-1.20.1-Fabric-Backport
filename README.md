# Will's Farming Tweaks (UNOFFICIAL)

Fabric 1.20.1 backport of [Will Poulson's original 1.21.1 release](https://modrinth.com/mod/wills-farming-tweaks). Based on [commit 46a74bf](https://github.com/WillPoulson/Wills-Farming-Tweaks/tree/46a74bfebf09ed35b1ca68132937880fc66483db) under the [MIT license](LICENSE). Adapted by JustHari01.

## How to play

Use a hoe on a mature crop to harvest and replant mature crops on the same level. Wood harvests one crop, stone covers 3x3, iron and gold 5x5, diamond 7x7 and netherite 9x9. Sneak for single-crop harvesting.

Bone meal targets the clicked crop first, then nearby crops in a 5x5 square with a higher chance near the center. Each successful use costs one bone meal in survival. Sneak for vanilla single-target behavior. Landing on farmland preserves the soil while retaining fall damage.

## Changes and tests

Harvesting expands from the center and stops when the tool breaks. Bone meal stops when the stack runs out. Nearby targets must be in loaded chunks and pass vanilla modification checks. The backport uses the MIT license from the source repository and Modrinth in place of the original template metadata.

A dedicated server tested wheat with all six hoes, a one-durability diamond hoe, sneaking, single and multiple bone meal, and landing on farmland. Client behavior and third-party crops are unverified.

## Build

Use Java 17 and Gradle 8.14.3. Run gradle build and install the JAR from build/libs with Fabric Loader 0.16.14+ and Fabric API for Minecraft 1.20.1.

AI tools assisted with porting, testing, icon preparation and documentation.
