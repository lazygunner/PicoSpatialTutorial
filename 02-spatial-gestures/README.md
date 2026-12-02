# S02 Spatial Gestures (`02-spatial-gestures`)

> Minimal eye-hand pinch-drag demo: Collision + InputTarget prerequisites, parent-space delta math via ViewCoordinateSpace.Local, and rollback-safe grab transaction.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-gestures-eye-hand-interaction](https://darkstring.com/articles/spatial-gestures-eye-hand-interaction)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-gestures-eye-hand-interaction](https://darkstring.com/en/articles/spatial-gestures-eye-hand-interaction)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`detectSpatialDragGesture, CollisionComponent, InteractableComponent, convertPosition`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :02-spatial-gestures:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :02-spatial-gestures:installDebug
```
