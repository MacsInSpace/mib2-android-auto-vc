# mib2h-android-auto-vc: turn arrows and track info in the Virtual Cockpit

**For VW, Skoda and SEAT with MIB2 High / MIB2.5 High (Harman).** The firmware name must start with `MHI2_`. Not for
Audi or Porsche, MIB1, MIB2 Standard, MIB3 or `MHI2Q_`.

It shows Android Auto's turn arrow, distance, road name and track info on the digital cockpit, and CarPlay's track info.
For the phone's **map** on the cockpit, see [mib2h-cluster-map](https://github.com/MacsInSpace/mib2h-cluster-map), which
includes this jar.

> [!NOTE]
> **Maintained fork** of [adi961/mib2-android-auto-vc](https://github.com/adi961/mib2-android-auto-vc). adi961 no longer
> owns the car and stopped maintaining it. This fork was called `mib2-android-auto-vc` too, until 2026-12-26.
> Report problems in [this fork's issues](https://github.com/MacsInSpace/mib2h-android-auto-vc/issues).

## What it does

- [X] Android Auto: turn arrow, distance to the turn, road name
- [X] Android Auto: title, artist, album and cover
- [X] CarPlay: title, artist and album. The cover needs mib2h-cluster-map's `carplay_cover` (`CLUSTERMAP_CARPLAY_COVER=1`;
  tested on one SEAT `P4709`)
- [X] Leaves the cockpit's view alone when a route starts: only the "turns" and "music" builds below
- [ ] ETA and arrival time: Android Auto doesn't give them to the unit this way
- [ ] CarPlay turn arrows
- [ ] Which app is playing

## The builds

| Jar | Made with | What it is |
|---|---|---|
| `VCAndroidAuto.jar` | `make jar` | Everything. During a route the cockpit goes to its arrow view, which **replaces the phone's map** on VW |
| `VCAndroidAutoTurns.jar` | `make turns` | Everything, but the cockpit keeps the view you chose: goes with the map |
| `VCAndroidAutoMusic.jar` | `make music` | Track info only |
| `VCAndroidAutoTurns_K3342.jar`, `VCAndroidAutoMusic_K3342.jar` | `make turns-k3342`, `make music-k3342` | The same two for the older software of `K3342` |

Use one at a time: they hold the same classes.

## Which cars

| Train | |
|---|---|
| `MHI2_ER_VWG13_P4521` | tested in cars: adi961's full jar, and this fork's turns build in a Golf R (November 2026; most later changes not yet) |
| SEAT (`MHI2_ER_SEG11_...`) | the full jar works, also beside the phone's map |
| `MHI2_ER_VWG13_K4525` | reported working with adi961's version |
| `MHI2_ER_VWG11_K3342` | own builds, not tested in a car yet |
| `MHI2_ER_AU43x`, `AU62x`, `AUG24` | **doesn't work**: Audi, other software |

Others may work. The jar replaces parts of the car's own menu software, so a train with different software can lose
its menu until the jar is removed: have SSH access before you try by hand.

## Installation

**With the card, no SSH:** [mib2h-cluster-map](https://github.com/MacsInSpace/mib2h-cluster-map) has all five jars. It checks the
firmware first, picks the right build, and can take it off again. In its settings:
`CLUSTERMAP_TURN_INFO=1` (arrows and track info beside the map) or `CLUSTERMAP_MUSIC_INFO=1` (track info only).
[What they do](https://github.com/MacsInSpace/mib2h-cluster-map/blob/main/docs/Settings.md).

**By hand, full jar, over SSH:** not together with mib2h-cluster-map.

1. Download [VCAndroidAuto.jar](https://github.com/MacsInSpace/mib2h-cluster-map/raw/main/thirdparty/mib2-android-auto-vc/VCAndroidAuto.jar)
   (0.1.5-beta8, the newest; this fork's own Releases page stops at beta4) and
   [installVCAndroidAuto.sh](https://github.com/MacsInSpace/mib2h-android-auto-vc/raw/main/tools/installVCAndroidAuto.sh).
2. Copy both to the root of an SD card and put it in the car.
3. Log in to the unit over [SSH](https://github.com/jilleb/mib2-toolbox/wiki/SSH-Login) and run `/fs/sda0/installVCAndroidAuto.sh`
   (`/fs/sdb0/...` for the other slot).
4. Restart the unit.

To undo: the script keeps the old start file as `lsd.sh.VCAndroidAuto.backup` beside `lsd.sh` in `/mnt/app/eso/hmi/lsd`. Put it
back, delete `jars/VCAndroidAuto.jar` there, and restart.

**Log:** `/tmp/VCAndroidAuto.log` (at most 1 MB, gone after a restart). For more detail, put a file named `MIBLogger.txt` with the
word `DEBUG` in the top folder of either SD card.

## Changes since adi961's 0.1.4

- One jar for VW and SEAT: a jar made for one lost music and arrows on the other.
- Arrows come back after the car sleeps, and for the next route after the phone gave navigation back.
- The turn picture no longer freezes, and it goes away when the route ends.
- Roundabouts: right way round in left-hand traffic, and drawn from the exit number when the phone sends no angle (Waze).
- Album covers change with the track. CarPlay track info, and covers (by Julian0021).
- Builds without the arrow view, and builds for `K3342`.
- A log file, and a log level you can set from the SD card.

Which of these a car has confirmed:
[notes per build](https://github.com/MacsInSpace/mib2h-cluster-map/blob/main/thirdparty/mib2-android-auto-vc/README.md).

## Examples

### Navigation

![Navigation](assets/Navigation.jpg)

### Current title

![Current title](assets/CurrentTitle.jpg)

## Development

Needs `make`, `java`, `docker`, `unzip`, and a Linux `sed` (on a Mac: run it in a Linux container).

1. Copy the `lsd.jxe` of a `P4521` to the root of this repository. It's firmware: never commit it (`.gitignore` leaves it out).
2. `make` converts and unpacks it, then builds the full jar in `build/out/`.
3. `make turns` and `make music` build the other two. The K3342 builds also need that train's own converted jar as
   `lsd_K3342.jar`; `variants/k3342.sh` lists what differs there.
4. To change another class of the menu software: `make extractOriginal the.class.path.ClassName`, then edit it in `src`.

Based on the great work of [grajen3](https://github.com/grajen3/mib2-lsd-patching), [andrewleech](https://github.com/andrewleech)
and [adi961](https://github.com/adi961/mib2-android-auto-vc). MIT licence.
