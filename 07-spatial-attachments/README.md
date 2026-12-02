# S07 Spatial Attachments (`07-spatial-attachments`)

> Minimal 3D-chassis native UI panel demo: content.addEntity before reparent anti-blank-screen fix, uniform meter fitPanel scaling, and 4 hollow perimeter rim grips.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-ui-attachments-3d-panel](https://darkstring.com/articles/spatial-ui-attachments-3d-panel)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-ui-attachments-3d-panel](https://darkstring.com/en/articles/spatial-ui-attachments-3d-panel)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`AttachmentPanel, attachments.entity, LocalPhysicalLengthConverter, Rim Colliders`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :07-spatial-attachments:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :07-spatial-attachments:installDebug
```
