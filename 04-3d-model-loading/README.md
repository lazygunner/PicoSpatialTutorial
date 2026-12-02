# S04 3D Model Loading (`04-3d-model-loading`)

> Minimal GLB/USDZ async loading & zero-gap grounding demo: instant proxy swap, runtime maxExtent meter normalization, and y = -bounds.min.y flush seating.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-3d-model-loading-glb-usdz](https://darkstring.com/articles/spatial-3d-model-loading-glb-usdz)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-3d-model-loading-glb-usdz](https://darkstring.com/en/articles/spatial-3d-model-loading-glb-usdz)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`Entity.loadSuspend, getVisualBounds, noCompress, Uniform Meter Normalization`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :04-3d-model-loading:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :04-3d-model-loading:installDebug
```
