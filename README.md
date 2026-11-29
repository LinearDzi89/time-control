# Time Control

A Java Mindustry mod that adds a movable time-control panel during live gameplay.

## Controls

- Drag the panel by its **TIME CONTROL** header.
- Use the slider or **− / +** buttons to set simulation speed from **1/256x** through **256x** (powers of two; slider supports fractional steps).
- Use **Pause / Resume** to pause or resume at the selected speed.
- The panel is available during gameplay. In network games, only the server/host can change the local simulation time scale; clients see the panel disabled.

## Build

Requires Java 17 and Gradle. Build the desktop mod JAR with:

```sh
gradle jar
```

The output is `build/libs/time-controlDesktop.jar`. Copy it into Mindustry's `mods` folder. This is a Java mod, so Android support depends on the game's Java-mod support and compatible build environment.
