# Avyra Engine

**A High-Performance Visual Novel Engine for the JVM.**

Avyra is a cross-platform narrative engine built entirely in **Java** using the **LibGDX** framework. It is designed to combine the ease of script-based storytelling with the strict performance and portability of the Java Virtual Machine (JVM).

## 🚀 Features (Planned & In-Development)
* **Intuitive Scripting:** Write stories using simple, human-readable text commands (scenes, dialogue, choices) without recompiling Java code.
* **Cross-Platform:** Write once, run everywhere. Supports **Windows, Linux, macOS, and Android**.
* **High Performance:** Powered by LibGDX (OpenGL ES) for hardware-accelerated 2D rendering.
* **Crisp Typography:** Integrated **Freetype** support for high-quality, scalable text rendering on any resolution.
* **Asset Management:** Efficient lazy-loading of character sprites, backgrounds, and audio.

## 🛠 Tech Stack
* **Language:** Java 17+
* **Core Framework:** [LibGDX](https://libgdx.com/)
* **Build System:** Gradle
* **Extensions:** `gdx-freetype` (Font rendering), `gdx-tools` (Texture packing)

## 📂 Project Structure
* `core/`: The heart of the engine. Contains the Script Parser, State Machine, and Game Logic. Shared by all platforms.
* `lwjgl3/`: The Desktop launcher (Windows/Mac/Linux) using LWJGL3.
* `android/`: The Android launcher.

## 💻 Getting Started

### Prerequisites
* **JDK 17** or higher installed.
* **IntelliJ IDEA** (Recommended) or Eclipse.

### How to Run (Desktop)
1.  Clone or download this repository.
2.  Open the project in IntelliJ IDEA.
3.  Open the **Gradle** tab on the right side.
4.  Navigate to `Avyra > lwjgl3 > Tasks > application`.
5.  Double-click **`run`**.

Alternatively, via terminal:
```bash
./gradlew lwjgl3:run
