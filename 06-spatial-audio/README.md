# S06 Spatial Audio (`06-spatial-audio`)

> Minimal spatial audio & focus demo: orbiting 3D mono point-source emitter with HRTF attenuation + polite Android AudioFocus request, ducking, and teardown.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-audio-hrtf-focus](https://darkstring.com/articles/spatial-audio-hrtf-focus)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-audio-hrtf-focus](https://darkstring.com/en/articles/spatial-audio-hrtf-focus)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`ObjectAudioComponent, AudioResource, prepareAudio, AudioManager FocusRequest`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :06-spatial-audio:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :06-spatial-audio:installDebug
```
