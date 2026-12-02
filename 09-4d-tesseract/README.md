# S09 4D Tesseract (`09-4d-tesseract`)

> Series finale procedural mesh demo: real 16-vertex 32-edge 4D rotation & safe-pole projection (d=2.4), crossed soft light ribbons, and golden reference edge #0.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-4d-tesseract-visualization](https://darkstring.com/articles/spatial-4d-tesseract-visualization)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-4d-tesseract-visualization](https://darkstring.com/en/articles/spatial-4d-tesseract-visualization)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`TesseractProjection (4D→3D), MeshModel, MeshResource.createWithMeshModel, UnlitMaterial`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :09-4d-tesseract:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :09-4d-tesseract:installDebug
```
