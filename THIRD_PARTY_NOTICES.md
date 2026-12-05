# Third-party notices

StoryFlow's original source and vectors are MIT licensed. Dependencies and build tools keep their own licenses; this file does not relicense them.

| Dependency family | Use | License / primary source |
| --- | --- | --- |
| AndroidX Activity, Compose, Material 3, Lifecycle, Core and related AndroidX components | Native UI and state/lifecycle | [Apache-2.0](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/LICENSE.txt) |
| AndroidX Media3 and its AndroidX components | Playback, transformation and MP4 export | [Apache-2.0](https://github.com/androidx/media/blob/release/LICENSE) |
| Kotlin standard library and Kotlin coroutines | Kotlin runtime and structured concurrency | [Kotlin Apache-2.0](https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt), [coroutines Apache-2.0](https://github.com/Kotlin/kotlinx.coroutines/blob/master/LICENSE.txt) |
| Gradle wrapper | Build bootstrap, distributed as a JAR in this repository | [Apache-2.0](https://github.com/gradle/gradle/blob/master/LICENSE) |
| JUnit 4.13.2 | Local tests, not app runtime | [EPL-1.0](https://github.com/junit-team/junit4/blob/main/LICENSE-junit.txt) |
| Hamcrest (JUnit dependency) | Test assertions | [BSD-3-Clause](https://github.com/hamcrest/JavaHamcrest/blob/master/LICENSE.txt) |

The Apache license text is included in `licenses/Apache-2.0.txt`; the app also packages `assets/OPEN_SOURCE_NOTICES.txt`. Upstream notices and license metadata are not intentionally stripped from packaged libraries. The table is a guide to the main dependency families, not a substitute for reviewing the complete resolved graph when changing dependencies:

```sh
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
./gradlew :app:dependencies --configuration debugUnitTestRuntimeClasspath
```

No proprietary app package, decompiled code, third-party branding or private test media is distributed in this repository.
