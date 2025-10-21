# 🐦 Flappy Bird: Modern Edition (Built with AI)

This is a custom, modernized version of Flappy Bird — rebuilt from scratch in Java with enhanced visuals, power-ups, sound integration, and pixel-perfect UI. The project was developed by Melvin, an independent game developer, with full support from Microsoft Copilot AI.

---

## 🚀 Features

- Modular Java architecture with clean folder structure
- Dynamic bird skins with skin switching logic
- Power-ups: Shield, Revive, Double Points, Slow Motion, Pipe Skip
- Sound effects for flap, power-up, game over, and revive
- Retro-style UI with centered buttons and custom fonts
- Responsive layout with dynamic resizing support
- High score tracking and display on the start screen
- Simplified HUD with centered power-up status labels

---

## 🧠 Development Journey

This project began as a simple Flappy Bird clone, but quickly evolved into a polished, feature-rich game. Here's how we built it — and what we overcame:

### ✅ Core Game Loop
- Implemented bird physics, pipe generation, and collision detection
- Refined scoring logic to handle edge cases like pipe skips and double points

### 🎨 Visual Design
- Integrated multiple bird skins using `SkinManager.java`
- Debugged missing skin issues caused by hardcoded array limits
- Styled buttons with retro fonts and centered text
- Added high score display centered on the start screen

### 🔊 Sound Integration
- Converted sound files to WAV (PCM) using **Audacity**
- Used `SoundManager` to trigger effects for all major events
- Ensured compatibility and fallback logic for missing assets

### 🛠 UI & UX Polish
- Refactored HUD to show simplified power-up labels: `Shield`, `2x`, `Slow`, `Dash`, `Angel`
- Centered all status text using `FontMetrics`
- Added revive logic with temporary invincibility and pipe clearing

### 🐞 Debugging & Edge Cases
- Fixed false collision detection with precise bounding boxes
- Handled dynamic window resizing and layout adaptation
- Ensured score increments correctly during power-up effects

---

## 🤖 Built with AI

Every step of this project was guided by Microsoft Copilot — from debugging logic and styling UI to integrating sound and refining gameplay. Copilot remembered Melvin’s workflow, offered modular code fixes, and anticipated edge-case bugs to ensure a fair and polished player experience.

---

## 📁 Folder Structure

