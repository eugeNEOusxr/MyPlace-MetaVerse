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
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.model.Node
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Array
import kotlin.math.*

/**
 * MyPlace-SkyRelics Arena - 3D Hub World
 * Full 3D environment with avatar support, model loading, and AI integration
 */
class Hub3D : ApplicationAdapter(), InputProcessor {
    
    // 3D Rendering
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var cameraController: CameraInputController
    
    // 2D UI Overlay
    private lateinit var batch: SpriteBatch
    private lateinit var font: BitmapFont
    private lateinit var shapeRenderer: ShapeRenderer
    
    // 3D Models and Instances
    private val instances = Array<ModelInstance>()
    private lateinit var hubModel: Model
    private lateinit var avatarPlaceholder: Model
    private lateinit var hologramTV: Model
    
    // Avatar system
    private var playerAvatar: AvatarInstance? = null
    private val avatarService = AvatarService()
    
    // Holographic avatar display system
    private lateinit var holographicDisplay: HolographicAvatarDisplay
    
    // UI State
    private var time = 0f
    private var showMenu = false
    private var showAvatarCreator = false
    private var selectedMenuItem = 0
    
    // Menu items - Clear separation between personal avatars and combat
    private val menuItems = listOf(
        "AI Avatar Creator",      // Personal/professional avatars only
        "Combat Arena",           // Fictional characters only  
        "Training Range",         // Practice with training dummies
        "Avatar Gallery",         // Personal avatar showcase
        "Settings",
        "Exit"
    )
    
    override fun create() {
        // Initialize 3D rendering
        setup3DRenderer()
        
        // Initialize 2D UI
        batch = SpriteBatch()
        font = BitmapFont()
        shapeRenderer = ShapeRenderer()
        
        // Create 3D environment
        create3DEnvironment()
        
        // Initialize holographic avatar display
        holographicDisplay = HolographicAvatarDisplay()
        holographicDisplay.initialize()
        
        // Set up input
        cameraController = CameraInputController(camera)
        val multiplexer = com.badlogic.gdx.InputMultiplexer()
        multiplexer.addProcessor(this)
        multiplexer.addProcessor(cameraController)
        Gdx.input.inputProcessor = multiplexer
        
        println("=== MyPlace-SkyRelics Arena 3D Hub Initialized ===")
        println("Welcome to the future of avatar power testing!")
        println("🌟 HOLOGRAPHIC AVATAR SELECTION READY! 🌟")
        println()
        println("Controls:")
        println("- WASD: Move camera")
        println("- Mouse: Look around")  
        println("- LEFT/RIGHT: Select avatar on holographic platforms")
        println("- SPACE: Toggle menu")
        println("- C: Create avatar from photo")
        println()
        println("💫 Dragon Ball inspired avatars now available!")
        println("   Choose from Warrior, Prince, and Scholar types")
    }
    
    private fun setup3DRenderer() {
        // Create 3D camera
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(10f, 10f, 10f)
        camera.lookAt(0f, 0f, 0f)
        camera.near = 1f
        camera.far = 300f
        camera.update()
        
        // Create model batch for 3D rendering
        modelBatch = ModelBatch()
        
        // Set up environment and lighting
        environment = Environment()
        environment.set(ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f))
        environment.add(DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f))
    }
    
    private fun create3DEnvironment() {
        val modelBuilder = ModelBuilder()
        
        // Create white shell hub environment
        val shellMaterial = Material(ColorAttribute.createDiffuse(Color.WHITE))
        shellMaterial.set(FloatAttribute.createShininess(100f))
        
        // Main hub floor (white plastic with shimmer)
        hubModel = modelBuilder.createCylinder(30f, 1f, 30f, 32, 
            shellMaterial, 
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        instances.add(ModelInstance(hubModel, 0f, 0f, 0f))
        
        // Holographic TV (oval shaped)
        val tvMaterial = Material(ColorAttribute.createDiffuse(Color.CYAN))
        tvMaterial.set(FloatAttribute.createAlphaTest(0.5f))
        hologramTV = modelBuilder.createSphere(8f, 6f, 4f, 16, 16,
            tvMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        val tvInstance = ModelInstance(hologramTV, 0f, 8f, 0f)
        tvInstance.transform.scl(1.5f, 1f, 1f) // Make it oval
        instances.add(tvInstance)
        
        // Avatar placeholder (where player avatar will appear)
        val avatarMaterial = Material(ColorAttribute.createDiffuse(Color.LIGHT_GRAY))
        avatarPlaceholder = modelBuilder.createCapsule(1f, 3f, 16,
            avatarMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        val avatarInstance = ModelInstance(avatarPlaceholder, 5f, 1.5f, 0f)
        instances.add(avatarInstance)
        
        // Power testing pedestals
        val pedestalMaterial = Material(ColorAttribute.createDiffuse(Color.GOLD))
        val pedestalModel = modelBuilder.createCylinder(2f, 2f, 2f, 8,
            pedestalMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        
        // Arrange pedestals in a circle
        for (i in 0 until 8) {
            val angle = i * 2.0 * PI / 8.0
            val x = cos(angle) * 12.0
            val z = sin(angle) * 12.0
            instances.add(ModelInstance(pedestalModel, x.toFloat(), 1f, z.toFloat()))
        }
    }
    
    override fun render() {
        time += Gdx.graphics.deltaTime
        
        // Update avatar animations
        updateAvatars(Gdx.graphics.deltaTime)
        
        // Update holographic displays
        holographicDisplay.update(Gdx.graphics.deltaTime)
        
        // Update environment effects
        updateEnvironmentEffects()
        
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        // Update camera
        cameraController.update()
        
        // Render 3D scene
        modelBatch.begin(camera)
        modelBatch.render(instances, environment)
        
        // Render holographic avatar displays
        holographicDisplay.render(modelBatch)
        
        modelBatch.end()
        
        // Render 2D UI overlay
        render2DUI()
    }
    
    private fun updateAvatars(deltaTime: Float) {
        playerAvatar?.update(deltaTime)
    }
    
    private fun updateEnvironmentEffects() {
        // Update holographic TV with shimmer effect
        val tvInstance = instances[1] // TV is second instance
        val shimmer = sin(time * 3.0).toFloat() * 0.1f + 1f
        tvInstance.transform.setToTranslation(0f, 8f + sin(time * 2.0).toFloat() * 0.2f, 0f)
        tvInstance.transform.scl(1.5f * shimmer, 1f, 1f)
        
        // Update ambient lighting for white shell effect
        val ambientStrength = 0.4f + sin(time * 1.5).toFloat() * 0.1f
        environment.set(ColorAttribute(ColorAttribute.AmbientLight, 
            ambientStrength, ambientStrength, ambientStrength + 0.1f, 1f))
    }
    
    private fun render2DUI() {
        // Switch to 2D rendering
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        
        // Draw holographic displays
        drawHolographicDisplays()
        
        // Draw menu if active
        if (showMenu) {
            drawMainMenu()
        }
        
        // Draw avatar creator if active
        if (showAvatarCreator) {
            drawAvatarCreator()
        }
        
        // Draw UI info
        drawUIInfo()
    }
    
    private fun drawHolographicDisplays() {
        batch.begin()
        
        // Project 3D TV position to 2D screen coordinates
        val tvWorldPos = Vector3(0f, 8f, 0f)
        val screenPos = Vector3()
        camera.project(screenPos.set(tvWorldPos))
        
        // Draw holographic content on the TV
        val alpha = 0.7f + sin(time * 2.0).toFloat() * 0.3f
        font.color = Color(0.3f, 1f, 0.8f, alpha)
        font.draw(batch, "MYPLACE-SKYRELICS", screenPos.x - 80, screenPos.y + 60)
        font.draw(batch, "3D Avatar Arena", screenPos.x - 60, screenPos.y + 40)
        font.draw(batch, "Choose Your Avatar", screenPos.x - 70, screenPos.y + 20)
        
        // Show selected avatar info
        val selectedTemplate = holographicDisplay.getSelectedTemplate()
        if (selectedTemplate != null) {
            font.color = Color.GOLD
            font.draw(batch, "Selected: ${selectedTemplate.name}", screenPos.x - 80, screenPos.y - 10)
            font.color = Color.CYAN
            font.draw(batch, "Type: ${selectedTemplate.baseType}", screenPos.x - 70, screenPos.y - 30)
            font.draw(batch, "Hair: ${selectedTemplate.hairStyle}", screenPos.x - 70, screenPos.y - 50)
            font.draw(batch, "Face Variant: ${selectedTemplate.faceVariant}", screenPos.x - 80, screenPos.y - 70)
        }
        
        // Avatar selection controls
        font.color = Color.WHITE
        font.draw(batch, "← → : Select Avatar", 20f, Gdx.graphics.height - 20f)
        font.draw(batch, "SPACE: Menu", 20f, Gdx.graphics.height - 40f)
        
        batch.end()
    }
    
    private fun drawMainMenu() {
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f
        
        // Semi-transparent background
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        
        shapeRenderer.projectionMatrix = batch.projectionMatrix
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.8f)
        shapeRenderer.rect(centerX - 200f, centerY - 150f, 400f, 300f)
        shapeRenderer.end()
        
        // Menu border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        shapeRenderer.color = Color.CYAN
        shapeRenderer.rect(centerX - 200f, centerY - 150f, 400f, 300f)
        shapeRenderer.end()
        
        Gdx.gl.glDisable(GL20.GL_BLEND)
        
        // Menu items
        batch.begin()
        font.color = Color.YELLOW
        font.draw(batch, "MAIN MENU", centerX - 50, centerY + 120)
        
        for (i in menuItems.indices) {
            val y = centerY + 80 - i * 30f
            if (i == selectedMenuItem) {
                font.color = Color.CYAN
                font.draw(batch, "> ${menuItems[i]} <", centerX - 80, y)
            } else {
                font.color = Color.WHITE
                font.draw(batch, menuItems[i], centerX - 60, y)
            }
        }
        batch.end()
    }
    
    private fun drawAvatarCreator() {
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f
        
        // Background
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0.1f, 0.1f, 0.3f, 0.9f)
        shapeRenderer.rect(centerX - 250f, centerY - 200f, 500f, 400f)
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
        
        batch.begin()
        font.color = Color.CYAN
        font.draw(batch, "PROFESSIONAL AI AVATAR CREATOR", centerX - 120, centerY + 180)
        
        font.color = Color.WHITE
        font.draw(batch, "Create your personal avatar for professional use:", centerX - 160, centerY + 140)
        font.color = Color.LIGHT_GRAY
        font.draw(batch, "• Business networking and meetings", centerX - 150, centerY + 120)
        font.draw(batch, "• Social interactions and showcases", centerX - 150, centerY + 100)
        font.draw(batch, "• Avatar galleries and customization", centerX - 150, centerY + 80)
        
        font.color = Color.WHITE
        font.draw(batch, "Supported AI Services:", centerX - 150, centerY + 50)
        font.draw(batch, "• Ready Player Me", centerX - 130, centerY + 20)
        font.draw(batch, "• Luma AI Photo-to-3D", centerX - 130, centerY - 10)
        font.draw(batch, "• MetaHuman Creator", centerX - 130, centerY - 40)
        font.draw(batch, "• MMgene Pipeline", centerX - 130, centerY - 70)
        font.draw(batch, "• Custom Photo Upload", centerX - 130, centerY - 100)
        
        font.color = Color.RED
        font.draw(batch, "NOTE: Personal avatars never used in combat", centerX - 150, centerY - 130)
        
        font.color = Color.YELLOW
        font.draw(batch, "Press 1-5 to select service, ESC to cancel", centerX - 160, centerY - 160)
        
        batch.end()
    }
    
    private fun drawUIInfo() {
        batch.begin()
        
        // 3D rendering info
        font.color = Color(1f, 1f, 1f, 0.6f)
        font.draw(batch, "MyPlace-SkyRelics Arena 3D v1.0", 10f, Gdx.graphics.height - 10f)
        font.draw(batch, "Camera: (${camera.position.x.toInt()}, ${camera.position.y.toInt()}, ${camera.position.z.toInt()})", 10f, Gdx.graphics.height - 30f)
        font.draw(batch, "Models: ${instances.size}", 10f, Gdx.graphics.height - 50f)
        
        // Controls
        font.draw(batch, "WASD: Move | Mouse: Look | SPACE: Menu | C: Avatar Creator", 10f, 30f)
        font.draw(batch, "ESC: Close Menu | Arrow Keys: Navigate Menu", 10f, 10f)
        
        batch.end()
    }
    
    override fun dispose() {
        modelBatch.dispose()
        batch.dispose()
        font.dispose()
        shapeRenderer.dispose()
        
        // Dispose models
        hubModel.dispose()
        avatarPlaceholder.dispose()
        hologramTV.dispose()
        
        // Dispose holographic display system
        holographicDisplay.dispose()
    }
    
    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.SPACE -> {
                showMenu = !showMenu
                showAvatarCreator = false
            }
            Input.Keys.C -> {
                showAvatarCreator = !showAvatarCreator
                showMenu = false
            }
            Input.Keys.ESCAPE -> {
                if (showMenu || showAvatarCreator) {
                    showMenu = false
                    showAvatarCreator = false
                } else {
                    Gdx.app.exit()
                }
            }
            Input.Keys.UP -> {
                if (showMenu) {
                    selectedMenuItem = (selectedMenuItem - 1 + menuItems.size) % menuItems.size
                }
            }
            Input.Keys.DOWN -> {
                if (showMenu) {
                    selectedMenuItem = (selectedMenuItem + 1) % menuItems.size
                }
            }
            Input.Keys.ENTER -> {
                if (showMenu) {
                    handleMenuSelection()
                }
            }
            // Avatar selection controls
            Input.Keys.LEFT -> {
                val selectedTemplate = holographicDisplay.selectPrevious()
                selectedTemplate?.let {
                    println("Selected Avatar: ${it.name} - ${it.baseType}")
                    println("Hair: ${it.hairStyle}, Face: ${it.faceVariant}")
                }
            }
            Input.Keys.RIGHT -> {
                val selectedTemplate = holographicDisplay.selectNext()
                selectedTemplate?.let {
                    println("Selected Avatar: ${it.name} - ${it.baseType}")
                    println("Hair: ${it.hairStyle}, Face: ${it.faceVariant}")
                }
            }
            // Avatar creator options
            Input.Keys.NUM_1 -> {
                if (showAvatarCreator) {
                    println("Ready Player Me integration - Coming Soon!")
                    avatarService.createAvatarFromService(AvatarService.Service.READY_PLAYER_ME)
                }
            }
            Input.Keys.NUM_2 -> {
                if (showAvatarCreator) {
                    println("Luma AI Photo-to-3D - Coming Soon!")
                    avatarService.createAvatarFromService(AvatarService.Service.LUMA_AI)
                }
            }
            Input.Keys.NUM_3 -> {
                if (showAvatarCreator) {
                    println("MetaHuman Creator - Coming Soon!")
                    avatarService.createAvatarFromService(AvatarService.Service.METAHUMAN)
                }
            }
            Input.Keys.NUM_4 -> {
                if (showAvatarCreator) {
                    println("MMgene Pipeline - Ready for integration!")
                    avatarService.createAvatarFromService(AvatarService.Service.MMGENE_PIPELINE)
                }
            }
            Input.Keys.NUM_5 -> {
                if (showAvatarCreator) {
                    println("Custom Photo Upload - Coming Soon!")
                    avatarService.createAvatarFromPhoto("path/to/photo.jpg")
                }
            }
        }
        return true
    }
    
    private fun handleMenuSelection() {
        when (selectedMenuItem) {
            0 -> { // Avatar Creator
                showAvatarCreator = true
                showMenu = false
                println("Opening AI Avatar Creator - For personal/professional avatars only")
            }
            1 -> { // Power Testing
                println("Launching Combat Arena with fictional characters...")
                println("NOTE: Personal avatars are never used in combat scenarios")
                // Launch combat arena with fictional characters
                launchCombatArena()
            }
            2 -> { // Shooting Range
                println("Launching 3D Shooting Range with training characters...")
                // TODO: Switch to 3D shooting range with training dummies
            }
            3 -> { // 3D Gallery
                println("Opening 3D Avatar Gallery - Personal/Professional avatars only...")
                // TODO: Show gallery of created personal avatars (non-combat)
            }
            4 -> { // Settings
                println("Opening 3D Settings...")
                // TODO: 3D settings interface
            }
            5 -> { // Exit
                Gdx.app.exit()
            }
        }
    }
    
    private fun launchCombatArena() {
        // Switch to combat arena with professional separation
        dispose()
        val config = com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration()
        config.setTitle("MyPlace-SkyRelics Combat Arena - Fictional Characters Only")
        config.setWindowedMode(1200, 800)
        config.useVsync(true)
        
        com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application(CombatArena(), config)
    }
    
    // Required InputProcessor methods
    override fun keyUp(keycode: Int) = false
    override fun keyTyped(character: Char) = false
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int) = false
    override fun mouseMoved(screenX: Int, screenY: Int) = false
    override fun scrolled(amountX: Float, amountY: Float) = false
}

fun main() {
    val config = Lwjgl3ApplicationConfiguration()
    config.setTitle("MyPlace-SkyRelics Arena 3D")
    config.setWindowedMode(1200, 800)
    config.useVsync(true)
    config.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4) // Enable anti-aliasing
    
    Lwjgl3Application(Hub3D(), config)
}