# Feature roadmap and compatibility

The project starts with a CameraX-based baseline. A feature is only considered supported after capability detection and testing on the target device.

| Feature | Status | Notes |
|---|---|---|
| Camera preview and JPEG capture | Initial implementation | CameraX; test on physical devices |
| Front/back camera | Initial implementation | Depends on camera availability |
| Flash Off/Auto/On | Initial implementation | Back-camera flash may be required |
| Zoom, exposure compensation | Implemented in UI | CameraX linear zoom and device-reported exposure compensation range; requires device validation |
| Manual ISO, shutter, focus, white balance | Planned | Requires supported Camera2 hardware levels and ranges |
| RAW/DNG | Planned | Requires RAW-capable camera and DNG pipeline |
| HDR multi-frame / Night mode | Planned | Requires a real multi-frame pipeline; not equivalent to a filter |
| Portrait / background blur | Planned | Requires segmentation/depth support and tuning |
| Astrophotography and star alignment | Planned | Requires long exposures, alignment, stacking, and thermal testing |
| Motion Photo | Planned | Requires synchronized image/video capture |
| Focus peaking, zebra, histogram | Planned | Preview analysis and overlays |
| QR scanner | Planned | Can be added with ML Kit or CameraX analysis |
| Video, 4K, high FPS, timelapse | Planned | Output sizes/FPS are device and encoder dependent |
| XML config import/export and Config Hub | Planned | App-specific schema; GCam XML files are not universally portable |
| AI photo editor | Planned | Requires model/runtime and device-performance evaluation |

## Compatibility policy

No app can guarantee every GCam feature on every Android phone. The app must query camera capabilities at runtime, hide or disable unsupported controls, and provide clear explanations. TECNO KJ7 / Android 14 is the first target for validation; no device testing has been completed yet.

## Build environment

- Android Studio with JDK 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9 or compatible wrapper
- Android SDK platform 35
- Minimum Android API 26
