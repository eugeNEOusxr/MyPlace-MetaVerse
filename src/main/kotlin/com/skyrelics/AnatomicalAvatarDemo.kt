package com.skyrelics

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Array

/**
 * Anatomical Avatar Builder Demo
 * 
 * Shows the step-by-step construction of a procedural avatar:
 * 1. Skeletal System
 * 2. Muscular System  
 * 3. Adipose Tissue
 * 4. Skin Layer
 * 5. Hair System
 */
class AnatomicalAvatarDemo : ApplicationAdapter(), InputProcessor {
    
    // 3D Rendering
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var cameraController: CameraInputController
    
    // 2D UI
    private lateinit var batch: SpriteBatch
    private lateinit var font: BitmapFont
    
    // Avatar generation
    private lateinit var avatarGenerator: ProceduralAvatarGenerator
    private var currentLayer = 0
    private val layerNames = listOf(
        "1. Skeletal System (Bones & Joints)",
        "2. Muscular System (Muscle Groups)", 
        "3. Adipose Tissue (Fat Distribution)",
        "4. Dermal System (Skin Layer)",
        "5. Hair System (Follicle Generation)",
        "6. Complete Avatar"
    )
    
    // Avatar instances for each layer
    private val avatarLayers = Array<ModelInstance>()
    private var time = 0f
    
    override fun create() {
        // Setup 3D rendering
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(5f, 3f, 5f)
        camera.lookAt(0f, 1f, 0f)
        camera.near = 0.1f
        camera.far = 100f
        camera.update()
        
        modelBatch = ModelBatch()
        
        // Setup lighting
        environment = Environment()
        environment.set(ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f))
        environment.add(DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f))
        
        // Setup 2D UI
        batch = SpriteBatch()
        font = BitmapFont()
        
        // Setup input
        cameraController = CameraInputController(camera)
        val multiplexer = com.badlogic.gdx.InputMultiplexer()
        multiplexer.addProcessor(this)
        multiplexer.addProcessor(cameraController)
        Gdx.input.inputProcessor = multiplexer
        
        // Initialize avatar generator
        avatarGenerator = ProceduralAvatarGenerator()
        
        // Generate avatar layers
        generateAvatarLayers()
        
        println("=== Anatomical Avatar Builder Demo ===")
        println("Watch as we build an avatar layer by layer!")
        println("Controls:")
        println("- SPACE: Next anatomical layer")
        println("- BACKSPACE: Previous layer")  
        println("- WASD: Move camera")
        println("- Mouse: Look around")
        println()
        println("Starting with: ${layerNames[currentLayer]}")
    }
    
    private fun generateAvatarLayers() {
        avatarLayers.clear()
        
        // Create different blueprints showing each anatomical layer
        val baseBlueprint = ProceduralAvatarGenerator.AvatarBlueprint(
            height = 1.8f,
            build = ProceduralAvatarGenerator.BodyBuild.MESOMORPH,
            muscleDefinition = 0.7f,
            adiposeTissue = ProceduralAvatarGenerator.AdiposeTissue(bodyFatPercentage = 12f),
            skinLayer = ProceduralAvatarGenerator.SkinLayer(ProceduralAvatarGenerator.SkinTone.MEDIUM),
            hairStyle = ProceduralAvatarGenerator.HairStyle.SHORT_SPIKY,
            faceStructure = ProceduralAvatarGenerator.FaceStructure.ANGULAR
        )
        
        // Generate complete avatar model (all layers)
        val completeModel = avatarGenerator.generateAvatarModel(baseBlueprint)
        
        // Create instances for demonstration
        for (i in 0..5) {
            val instance = ModelInstance(completeModel)
            instance.transform.setToTranslation(0f, 0f, 0f)
            avatarLayers.add(instance)
        }
    }
    
    override fun render() {
        time += Gdx.graphics.deltaTime
        
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        // Update camera
        cameraController.update()
        
        // Render current anatomical layer
        modelBatch.begin(camera)
        if (currentLayer < avatarLayers.size) {
            val instance = avatarLayers[currentLayer]
            
            // Add slight rotation for better viewing
            instance.transform.setToTranslation(0f, 0f, 0f)
            instance.transform.rotate(Vector3.Y, time * 20f)
            
            modelBatch.render(instance, environment)
        }
        modelBatch.end()
        
        // Render UI
        renderUI()
    }
    
    private fun renderUI() {
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        
        batch.begin()
        
        // Title
        font.color = Color.CYAN
        font.draw(batch, "🧬 PROCEDURAL AVATAR GENERATION 🧬", 20f, Gdx.graphics.height - 20f)
        
        // Current layer info
        font.color = Color.YELLOW
        font.draw(batch, "Current Layer: ${layerNames[currentLayer]}", 20f, Gdx.graphics.height - 60f)
        
        // Layer descriptions
        font.color = Color.WHITE
        when (currentLayer) {
            0 -> {
                font.draw(batch, "• Skeletal structure with 20+ bones", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• Anatomically accurate proportions", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Joint connections and hierarchy", 20f, Gdx.graphics.height - 140f)
            }
            1 -> {
                font.draw(batch, "• 12 major muscle groups", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• Realistic muscle definition", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Pectorals, deltoids, biceps, abs, etc.", 20f, Gdx.graphics.height - 140f)
            }
            2 -> {
                font.draw(batch, "• Body fat distribution patterns", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• Apple, pear, or athletic builds", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Realistic body composition", 20f, Gdx.graphics.height - 140f)
            }
            3 -> {
                font.draw(batch, "• Smooth skin surface layer", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• Multiple skin tone options", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Age and texture variations", 20f, Gdx.graphics.height - 140f)
            }
            4 -> {
                font.draw(batch, "• Follicle-based hair generation", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• 12 different hair styles", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Spiky, wavy, long, or buzz cuts", 20f, Gdx.graphics.height - 140f)
            }
            5 -> {
                font.draw(batch, "• Complete anatomical avatar!", 20f, Gdx.graphics.height - 100f)
                font.draw(batch, "• All systems integrated", 20f, Gdx.graphics.height - 120f)
                font.draw(batch, "• Ready for animation and interaction", 20f, Gdx.graphics.height - 140f)
            }
        }
        
        // Controls
        font.color = Color.LIGHT_GRAY
        font.draw(batch, "SPACE: Next Layer  |  BACKSPACE: Previous Layer", 20f, 60f)
        font.draw(batch, "WASD + Mouse: Camera Control", 20f, 40f)
        
        // Progress bar
        drawProgressBar()
        
        batch.end()
    }
    
    private fun drawProgressBar() {
        val barWidth = 300f
        val barHeight = 20f
        val barX = 20f
        val barY = 100f
        
        // Background
        font.color = Color.DARK_GRAY
        font.draw(batch, "█".repeat(30), barX, barY)
        
        // Progress
        font.color = Color.GREEN
        val progress = (currentLayer + 1).toFloat() / layerNames.size
        val progressChars = (progress * 30).toInt()
        font.draw(batch, "█".repeat(progressChars), barX, barY)
        
        // Label
        font.color = Color.WHITE
        font.draw(batch, "Construction Progress: ${((currentLayer + 1) * 100 / layerNames.size)}%", barX + barWidth + 20f, barY)
    }
    
    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.SPACE -> {
                currentLayer = (currentLayer + 1) % layerNames.size
                println("Now showing: ${layerNames[currentLayer]}")
            }
            Input.Keys.BACKSPACE -> {
                currentLayer = if (currentLayer == 0) layerNames.size - 1 else currentLayer - 1
                println("Now showing: ${layerNames[currentLayer]}")
            }
            Input.Keys.ESCAPE -> {
                Gdx.app.exit()
            }
        }
        return false
    }
    
    override fun dispose() {
        modelBatch.dispose()
        batch.dispose()
        font.dispose()
        avatarLayers.forEach { it.model.dispose() }
    }
    
    // Input processor methods (unused)
    override fun keyUp(keycode: Int): Boolean = false
    override fun keyTyped(character: Char): Boolean = false
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean = false
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean = false
}

// Main function to run the anatomical demo
fun main() {
    val config = Lwjgl3ApplicationConfiguration()
    config.setTitle("🧬 Procedural Avatar Generation - Anatomical Builder")
    config.setWindowedMode(1024, 768)
    config.useVsync(true)
    config.setForegroundFPS(60)
    
    Lwjgl3Application(AnatomicalAvatarDemo(), config)
}