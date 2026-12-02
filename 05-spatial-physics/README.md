# S05 Spatial Physics (`05-spatial-physics`)

> Minimal real-world collision demo: thick static floor collider, continuous dynamic rigid-body spheres, collision counter, and full-velocity-reset projectile pool.

## 配套图解文章 / Illustrated Guides
- 中文图解（暗弦科技）：[https://darkstring.com/articles/spatial-physics-real-world-collision](https://darkstring.com/articles/spatial-physics-real-world-collision)
- English Guide (DarkString): [https://darkstring.com/en/articles/spatial-physics-real-world-collision](https://darkstring.com/en/articles/spatial-physics-real-world-collision)

## 演示核心 API / Key PICO Spatial SDK 6.1.9 APIs
`RigidBodyComponent, PhysicsVelocityComponent, CollisionEvents.Enter, Object Pool`

## 运行方式 / Build & Install
```bash
# Compile only this minimal demo module
./gradlew :05-spatial-physics:compileDebugKotlin

# Install onto a connected PICO OS 6 headset or emulator
./gradlew :05-spatial-physics:installDebug
```
