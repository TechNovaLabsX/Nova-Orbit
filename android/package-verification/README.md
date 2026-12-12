# Package verification prototype

Original Nova Orbit code. This layer checks a signed catalog and stages verified package data. It does not install, unpack, or execute a downloaded package, and is not yet connected to the release APK.

The included synthetic host test verifies that valid signed bytes become available as non-executable data and that altered bytes leave no staged file. Android and on-device `pkg install` verification remain pending.
