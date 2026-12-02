# S08 Spatial Visual AI (`08-spatial-ml-privacy`)

> Minimal SpatialML privacy boundary demo: separates SELECTED vs CONFIRMED mode, blocks pixel readback in SecureMR, and degrades gracefully on emulator or missing VQA key.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-visual-ai-securemr-visionos](https://darkstring.com/articles/spatial-visual-ai-securemr-visionos)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-visual-ai-securemr-visionos](https://darkstring.com/en/articles/spatial-visual-ai-securemr-visionos)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`SecureMR vs RelaxMR State Machine, Camera Permission Gate, VQA Degradation`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :08-spatial-ml-privacy:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :08-spatial-ml-privacy:installDebug
```
