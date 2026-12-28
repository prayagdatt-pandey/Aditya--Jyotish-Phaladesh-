# Swiss Ephemeris Android Integration Assessment

Date: 2026-12-28

## Verified upstream information

- Astrodienst's current Swiss Ephemeris documentation identifies the dual licensing choices as AGPL or the Swiss Ephemeris Professional License. Under the AGPL route, the complete software project must be under AGPL-3.0 or a compatible license.
- Astrodienst's current licensing notes explicitly list `krymlov/swe-jni-lib` as a Java JNI binding that honors the same dual licensing model.
- The JNI binding repository currently declares AGPL-3.0-or-later and includes C sources plus a Windows-oriented CMake configuration. Its current CMake file is not an Android NDK build configuration.
- Astrodienst's official Swiss Ephemeris repository contains an Android JNI contribution, but its Android makefiles identify version 2.10.03. It must not be silently mixed with the newer 2.10.04 JNI sources.
- The official download documentation also mentions Thomas Mack's Java port and warns that additional author terms may apply. This project will not use that older port without reviewing those terms.

## Project compatibility status

The app repository currently has a GPL-3.0 LICENSE file. The selected Swiss Ephemeris JNI binding is AGPL-3.0-or-later. Before distributing a combined app, the project owner must ensure that the app's licensing and corresponding source distribution satisfy the AGPL route. The current LICENSE file has not been changed in this commit.

## Android integration decision

Do not add the Windows DLL or the old Java JAR to the Android app. Neither is an acceptable substitute for an Android ABI build.

The next implementation step is to build the JNI native library with Android NDK/CMake for the target Android ABIs (at minimum arm64-v8a, then assess armeabi-v7a), expose a small Java wrapper for:
- setting the ephemeris data directory;
- selecting Lahiri sidereal mode;
- converting local birth date/time and timezone to UT and Julian day;
- computing geocentric sidereal longitudes and speeds for Sun, Moon, Mercury, Venus, Mars, Jupiter, Saturn, Rahu and Ketu;
- computing the Ascendant and house cusps for supplied latitude/longitude.

The app must bundle or install the required ephemeris data for offline use. Data-file redistribution terms, package size, and exact upstream version must be checked before bundling.

## Accuracy gates before showing a chart

- Cross-check sample planetary positions against the matching upstream `swetest` build and documented settings.
- Test Lahiri sidereal conversion, date/time conversion, node handling, and house calculations.
- Feed the verified sidereal Moon longitude into the existing `VimshottariDasha` class.
- Never show placeholder or estimated planetary values as a calculated horoscope.

## Sources checked

- Swiss Ephemeris licensing and technical overview: https://www.astro.com/swisseph/swephinfo_e.htm
- Current licensing notes, including listed Java JNI binding: https://www.astro.com/swisseph/secont_e_2609.pdf
- Official source and contributed Android JNI files: https://github.com/aloistr/swisseph/tree/master/contrib/android/jni
- JNI binding repository: https://github.com/krymlov/swe-jni-lib
- Official download notes: https://www.astro.com/swisseph/swedownload_e.htm
