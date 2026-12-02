# S03 Spatial Portal (`03-spatial-portal`)

> Minimal desk portal demo: isolate a miniature 3D city inside PortalWorldComponent, bind a clipping PortalComponent aperture, and toggle crossing state.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-portal-window](https://darkstring.com/articles/spatial-portal-window)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-portal-window](https://darkstring.com/en/articles/spatial-portal-window)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`PortalWorldComponent, PortalComponent, PortalCrossableComponent`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :03-spatial-portal:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :03-spatial-portal:installDebug
```
