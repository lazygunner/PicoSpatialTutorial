# S00 Plane Detection (`00-plane-detection`)

> Minimal PICO Spatial SDK 6.1.9 demo: start PlaneTrackingManager, lock the first FLOOR anchor, seat a 3D console flush at y=0, and stop scanning cleanly.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/pico-plane-detection-debug](https://darkstring.com/articles/pico-plane-detection-debug)
- English Guide (DarkString): [https://darkstring.com/en/articles/pico-plane-detection-debug](https://darkstring.com/en/articles/pico-plane-detection-debug)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`PlaneTrackingManager, PlaneAnchor, AnchorUpdate, CollisionComponent`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :00-plane-detection:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :00-plane-detection:installDebug
```
