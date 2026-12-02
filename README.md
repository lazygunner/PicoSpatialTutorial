# PicoSpatialTutorial — 暗弦科技（DarkString）PICO Spatial SDK 6.1.9 配套独立最小 Demo 集

> 与暗弦科技官网 [**「空间计算双视角图解系列（S00–S09）」**](https://darkstring.com/pico-dev) 严格一一对应的 **10 个独立可编译最小工程**。每个模块聚焦一个核心空间能力，拒绝臃肿模板代码，方便开发者直接打开、运行、拆解与复用。

English summary: 10 minimal, independent Android Studio / Gradle modules targeting **PICO Spatial SDK BOM `6.1.9`** (Kotlin `2.1.20`, AGP `8.13.2`, `compileSdk 36`, `minSdk 35`), paired 1-to-1 with DarkString's bilingual Spatial Computing Illustrated Series on [darkstring.com](https://darkstring.com/en/pico-dev).

---

## 系列总览与文章对照（S00 – S09）

| 编号 | 独立 Demo 模块 | 配套双语图解文章 | 核心 PICO 6.1.9 API |
| :--- | :--- | :--- | :--- |
| **S00** | [`00-plane-detection`](./00-plane-detection) | [中文图解](https://darkstring.com/articles/pico-plane-detection-debug) · [EN Guide](https://darkstring.com/en/articles/pico-plane-detection-debug) | `PlaneTrackingManager, PlaneAnchor, AnchorUpdate, CollisionComponent` |
| **S01** | [`01-spatial-containers`](./01-spatial-containers) | [中文图解](https://darkstring.com/articles/spatial-containers-multi-window) · [EN Guide](https://darkstring.com/en/articles/spatial-containers-multi-window) | `DefaultWindowContainer, WindowContainer(Volumetric), Stage, LocalSpatialNavigator` |
| **S02** | [`02-spatial-gestures`](./02-spatial-gestures) | [中文图解](https://darkstring.com/articles/spatial-gestures-eye-hand-interaction) · [EN Guide](https://darkstring.com/en/articles/spatial-gestures-eye-hand-interaction) | `detectSpatialDragGesture, CollisionComponent, InteractableComponent, convertPosition` |
| **S03** | [`03-spatial-portal`](./03-spatial-portal) | [中文图解](https://darkstring.com/articles/spatial-portal-window) · [EN Guide](https://darkstring.com/en/articles/spatial-portal-window) | `PortalWorldComponent, PortalComponent, PortalCrossableComponent` |
| **S04** | [`04-3d-model-loading`](./04-3d-model-loading) | [中文图解](https://darkstring.com/articles/spatial-3d-model-loading-glb-usdz) · [EN Guide](https://darkstring.com/en/articles/spatial-3d-model-loading-glb-usdz) | `Entity.loadSuspend, getVisualBounds, noCompress, Uniform Meter Normalization` |
| **S05** | [`05-spatial-physics`](./05-spatial-physics) | [中文图解](https://darkstring.com/articles/spatial-physics-real-world-collision) · [EN Guide](https://darkstring.com/en/articles/spatial-physics-real-world-collision) | `RigidBodyComponent, PhysicsVelocityComponent, CollisionEvents.Enter, Object Pool` |
| **S06** | [`06-spatial-audio`](./06-spatial-audio) | [中文图解](https://darkstring.com/articles/spatial-audio-hrtf-focus) · [EN Guide](https://darkstring.com/en/articles/spatial-audio-hrtf-focus) | `ObjectAudioComponent, AudioResource, prepareAudio, AudioManager FocusRequest` |
| **S07** | [`07-spatial-attachments`](./07-spatial-attachments) | [中文图解](https://darkstring.com/articles/spatial-ui-attachments-3d-panel) · [EN Guide](https://darkstring.com/en/articles/spatial-ui-attachments-3d-panel) | `AttachmentPanel, attachments.entity, LocalPhysicalLengthConverter, Rim Colliders` |
| **S08** | [`08-spatial-ml-privacy`](./08-spatial-ml-privacy) | [中文图解](https://darkstring.com/articles/spatial-visual-ai-securemr-visionos) · [EN Guide](https://darkstring.com/en/articles/spatial-visual-ai-securemr-visionos) | `SecureMR vs RelaxMR State Machine, Camera Permission Gate, VQA Degradation` |
| **S09** | [`09-4d-tesseract`](./09-4d-tesseract) | [中文图解](https://darkstring.com/articles/spatial-4d-tesseract-visualization) · [EN Guide](https://darkstring.com/en/articles/spatial-4d-tesseract-visualization) | `TesseractProjection (4D→3D), MeshModel, MeshResource.createWithMeshModel, UnlitMaterial` |

---

## 快速运行（Quick Start）

### 1. 环境要求
- Android Studio Ladybug / Meerkat+（JDK 17+，AGP `8.13.2`）
- Android SDK Platform **36**（`minSdk 35`）
- PICO OS 6 Emulator 或 PICO OS 6 真机（`arm64-v8a`）

### 2. 编译全部 10 个模块
```bash
git clone https://github.com/lazygunner/PicoSpatialTutorial.git
cd PicoSpatialTutorial
./gradlew compileDebugKotlin
```

### 3. 安装并运行任意单个独立 Demo
每个目录都是独立的 `com.android.application` 模块，互不干扰，可单独打包安装：
```bash
# 示例：安装运行 S09 四维超立方体 Demo
./gradlew :09-4d-tesseract:installDebug

# 示例：安装运行 S00 平面检测 Demo
./gradlew :00-plane-detection:installDebug
```

---

## 模拟器与真机边界说明（Honest Verification Boundary）

- **S00–S07 & S09**：可在 Android Studio / PICO OS 6 模拟器与真机验证完整界面、ECS 场景图、碰撞物理与程序化网格逻辑（其中 S00 平面检测在模拟器需使用预置房间环境，真机可扫描真实墙桌）。
- **S08 (`08-spatial-ml-privacy`)**：PICO 官方明确说明 **PICO Emulator 不支持 SpatialML NPU 推理**。该模块在模拟器中完整演示「未确认 / 已确认」隐私状态机、SecureMR 禁读回契约与无后端 VQA Key 优雅降级；完整相机超分推理与读回须在 **PICO OS 6 真机**验证。

---

## 关于暗弦科技（DarkString）

- 官网与全部空间计算图解文章：[https://darkstring.com/pico-dev](https://darkstring.com/pico-dev)
- visionOS 开源手势包：[SpatialGestures](https://github.com/lazygunner/SpatialGestures)
- 开源许可：MIT License
