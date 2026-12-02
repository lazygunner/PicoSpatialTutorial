# S01 Spatial Containers (`01-spatial-containers`)

> Minimal tri-container demo (2D Window, 3D Volumetric Box, Full-Room Stage) sharing one StateFlow store and single-owner 1x simulation clock.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-containers-multi-window](https://darkstring.com/articles/spatial-containers-multi-window)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-containers-multi-window](https://darkstring.com/en/articles/spatial-containers-multi-window)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`DefaultWindowContainer, WindowContainer(Volumetric), Stage, LocalSpatialNavigator`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :01-spatial-containers:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :01-spatial-containers:installDebug
```
