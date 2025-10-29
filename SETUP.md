# MyPlace-SkyRelics Arena - Local Setup Guide

## 🚀 Running on Your Local Machine

### Prerequisites
- **Java 21** (JDK 21 recommended)
- **Graphics drivers** (NVIDIA, AMD, or Intel integrated graphics)
- **Git** for cloning the repository

### Quick Start

1. **Clone the repository:**
```bash
git clone https://github.com/eugeNEOusxr/SkyRelics.git
cd SkyRelics
```

2. **Run the 3D Arena:**
```bash
# On Windows
./gradlew.bat run

# On macOS/Linux
./gradlew run
```

3. **Expected Result:**
- 1200x800 window opens with "MyPlace-SkyRelics Arena 3D"
- Beautiful white shell 3D environment
- Holographic TV with floating animations
- Interactive camera controls

### Controls
- **WASD**: Move camera around the 3D world
- **Mouse**: Look around (360° rotation)
- **SPACE**: Toggle main menu
- **C**: Open AI Avatar Creator
- **Arrow Keys**: Navigate menus
- **ESC**: Close menus or exit

### Troubleshooting

#### Graphics Issues
```bash
# Check Java version
java --version

# Update graphics drivers
# NVIDIA: GeForce Experience
# AMD: Radeon Software
# Intel: Intel Graphics Command Center
```

#### Build Issues
```bash
# Clean build
./gradlew clean build

# Check dependencies
./gradlew dependencies
```

### Performance Tips
- **High-end GPU**: Enable 4x anti-aliasing (already configured)
- **Integrated Graphics**: Application will automatically optimize
- **4K Displays**: Window scales automatically

## 🎮 What You'll See

### 3D Hub World
- Futuristic white shell environment
- Floating holographic TV with cyan glow
- 8 golden power testing pedestals in a circle
- Smooth camera movement and lighting effects

### Interactive Elements
- **Holographic Displays**: Show "MYPLACE-SKYRELICS" branding
- **Avatar Zone**: Where your AI-generated avatar will appear
- **Menu System**: Overlay UI for avatar creation and settings

### AI Avatar Creator (Coming Soon)
- Ready Player Me integration
- Luma AI Photo-to-3D
- MetaHuman Creator
- Custom photo upload

## 🔧 Development Mode

If you want to modify the code:

```bash
# Auto-rebuild on changes
./gradlew -t run

# Build only
./gradlew build

# Generate distribution
./gradlew distZip
```

---

**Ready to experience the future of avatar testing in 3D!** 🌟