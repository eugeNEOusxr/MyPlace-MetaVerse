package com.skyrelics

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import kotlin.random.Random
import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Array
import kotlin.math.*

/**
 * Professional Combat Arena for MyPlace-SkyRelics
 * 
 * STRICT POLICY: Only fictional combat characters are used in fighting scenarios.
 * Real user avatars are NEVER involved in combat to maintain professionalism.
 */
class CombatArena : ApplicationAdapter(), InputProcessor {
    
    // 3D Rendering
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var cameraController: CameraInputController
    
    // UI Rendering
    private lateinit var batch: SpriteBatch
    private lateinit var font: BitmapFont
    private lateinit var shapeRenderer: ShapeRenderer
    
    // Arena Environment
    private val instances = Array<ModelInstance>()
    private lateinit var arenaFloor: Model
    private lateinit var combatPlatform: Model
    
    // Combat System
    private val characterManager = CombatCharacterManager()
    private var playerCharacter: CombatCharacter? = null
    private var opponentCharacter: CombatCharacter? = null
    
    // Combat State
    private var combatActive = false
    private var roundTimer = 0f
    private var maxRoundTime = 180f // 3 minutes per round
    
    // UI State
    private var time = 0f
    private var showCharacterSelect = true
    private var showCombatHUD = false
    private var selectedCharacterType = 0
    
    // Available character types for player selection
    private val playerCharacterTypes = listOf(
        CharacterType.CYBER_KNIGHT,
        CharacterType.ELEMENTAL_MAGE,
        CharacterType.TECH_WARRIOR,
        CharacterType.DRAGON_WARRIOR,
        CharacterType.SHADOW_ASSASSIN,
        CharacterType.CRYSTAL_ARCHER
    )
    
    override fun create() {
        setupRenderer()
        createArenaEnvironment()
        setupInputHandling()
        
        println("=== MyPlace-SkyRelics Combat Arena Initialized ===")
        println("Professional Combat Training Facility")
        println("NOTICE: Only fictional characters used in combat scenarios")
        println("Real avatars reserved for social/professional interactions")
    }
    
    private fun setupRenderer() {
        // 3D Setup
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(15f, 10f, 15f)
        camera.lookAt(0f, 0f, 0f)
        camera.near = 1f
        camera.far = 300f
        camera.update()
        
        modelBatch = ModelBatch()
        
        // Dramatic combat lighting
        environment = Environment()
        environment.set(ColorAttribute(ColorAttribute.AmbientLight, 0.2f, 0.2f, 0.3f, 1f))
        environment.add(DirectionalLight().set(0.8f, 0.6f, 0.4f, -1f, -0.8f, -0.2f))
        environment.add(DirectionalLight().set(0.4f, 0.4f, 0.8f, 1f, -0.2f, -1f))
        
        // UI Setup
        batch = SpriteBatch()
        font = BitmapFont()
        shapeRenderer = ShapeRenderer()
    }
    
    private fun createArenaEnvironment() {
        val modelBuilder = ModelBuilder()
        
        // Dark arena floor with combat grid
        val floorMaterial = Material(ColorAttribute.createDiffuse(Color.DARK_GRAY))
        arenaFloor = modelBuilder.createBox(50f, 0.5f, 50f, 
            floorMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        instances.add(ModelInstance(arenaFloor, 0f, -0.25f, 0f))
        
        // Central combat platform
        val platformMaterial = Material(ColorAttribute.createDiffuse(Color.GRAY))
        combatPlatform = modelBuilder.createCylinder(20f, 1f, 20f, 32,
            platformMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        instances.add(ModelInstance(combatPlatform, 0f, 0.5f, 0f))
        
        // Arena barriers/walls
        val barrierMaterial = Material(ColorAttribute.createDiffuse(Color.BLUE))
        val barrierModel = modelBuilder.createBox(2f, 8f, 2f,
            barrierMaterial,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong())
        
        // Place barriers in a circle around the arena
        for (i in 0 until 8) {
            val angle = i * 2.0 * PI / 8.0
            val x = cos(angle) * 25.0
            val z = sin(angle) * 25.0
            instances.add(ModelInstance(barrierModel, x.toFloat(), 4f, z.toFloat()))
        }
    }
    
    private fun setupInputHandling() {
        cameraController = CameraInputController(camera)
        val multiplexer = com.badlogic.gdx.InputMultiplexer()
        multiplexer.addProcessor(this)
        multiplexer.addProcessor(cameraController)
        Gdx.input.inputProcessor = multiplexer
    }
    
    override fun render() {
        time += Gdx.graphics.deltaTime
        
        // Update combat systems
        updateCombat(Gdx.graphics.deltaTime)
        
        // Render 3D scene
        render3DScene()
        
        // Render UI
        renderUI()
    }
    
    private fun updateCombat(deltaTime: Float) {
        characterManager.updateAll(deltaTime)
        
        if (combatActive) {
            roundTimer += deltaTime
            
            // Check for round timeout
            if (roundTimer >= maxRoundTime) {
                endCombatRound("Time's up! Round draw.")
            }
            
            // Update character AI
            opponentCharacter?.let { opponent ->
                updateAI(opponent, deltaTime)
            }
        }
    }
    
    private fun updateAI(opponent: CombatCharacter, deltaTime: Float) {
        // Simple AI behavior based on difficulty and personality
        val actionChance = opponent.aiDifficulty * deltaTime
        
        if (Random.nextFloat() < actionChance) {
            when (opponent.personality) {
                CharacterPersonality.AGGRESSIVE -> {
                    if (Random.nextFloat() < 0.7f) {
                        opponent.castPower((0 until opponent.equippedPowers.size).random())
                    }
                }
                CharacterPersonality.DEFENSIVE -> {
                    if (Random.nextFloat() < 0.3f) {
                        opponent.castPower(0) // Use first power defensively
                    }
                }
                CharacterPersonality.CHAOTIC -> {
                    if (Random.nextFloat() < 0.5f) {
                        if (Random.nextFloat() < 0.1f) {
                            opponent.castUltimate()
                        } else {
                            opponent.castPower((0 until opponent.equippedPowers.size).random())
                        }
                    }
                }
                else -> {
                    if (Random.nextFloat() < 0.4f) {
                        opponent.castPower((0 until opponent.equippedPowers.size).random())
                    }
                }
            }
        }
    }
    
    private fun render3DScene() {
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        cameraController.update()
        
        // Render arena environment
        modelBatch.begin(camera)
        modelBatch.render(instances, environment)
        
        // Render character models (when available)
        playerCharacter?.modelInstance?.let { instance ->
            modelBatch.render(instance, environment)
        }
        opponentCharacter?.modelInstance?.let { instance ->
            modelBatch.render(instance, environment)
        }
        
        modelBatch.end()
    }
    
    private fun renderUI() {
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        
        if (showCharacterSelect) {
            renderCharacterSelection()
        } else if (showCombatHUD) {
            renderCombatHUD()
        }
        
        renderInstructions()
    }
    
    private fun renderCharacterSelection() {
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f
        
        // Background
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0.2f, 0.8f)
        shapeRenderer.rect(centerX - 300f, centerY - 250f, 600f, 500f)
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
        
        batch.begin()
        font.color = Color.YELLOW
        font.draw(batch, "SELECT YOUR COMBAT CHARACTER", centerX - 120, centerY + 220)
        
        font.color = Color.WHITE
        font.draw(batch, "Choose a fictional fighter for arena combat:", centerX - 140, centerY + 180)
        font.draw(batch, "(Real avatars are used only for social interactions)", centerX - 150, centerY + 160)
        
        // Character options
        for (i in playerCharacterTypes.indices) {
            val y = centerY + 100 - i * 30f
            val characterType = playerCharacterTypes[i]
            
            if (i == selectedCharacterType) {
                font.color = Color.CYAN
                font.draw(batch, "> ${characterType.name.replace("_", " ")} <", centerX - 100, y)
                
                // Show character description
                font.color = Color.LIGHT_GRAY
                val description = getCharacterDescription(characterType)
                font.draw(batch, description, centerX - 200, y - 20)
            } else {
                font.color = Color.WHITE
                font.draw(batch, characterType.name.replace("_", " "), centerX - 80, y)
            }
        }
        
        font.color = Color.YELLOW
        font.draw(batch, "UP/DOWN: Select | ENTER: Confirm | ESC: Back to Hub", centerX - 180, centerY - 200)
        
        batch.end()
    }
    
    private fun renderCombatHUD() {
        batch.begin()
        
        // Player character status
        playerCharacter?.let { player ->
            font.color = Color.GREEN
            font.draw(batch, "Player: ${player.name}", 20f, Gdx.graphics.height - 20f)
            font.draw(batch, "Health: ${player.health.toInt()}/${player.maxHealth.toInt()}", 20f, Gdx.graphics.height - 40f)
            font.draw(batch, "Energy: ${player.energy.toInt()}/${player.maxEnergy.toInt()}", 20f, Gdx.graphics.height - 60f)
            
            // Player powers
            font.color = Color.CYAN
            font.draw(batch, "Powers: 1-${player.equippedPowers.size}, U for Ultimate", 20f, Gdx.graphics.height - 100f)
        }
        
        // Opponent character status
        opponentCharacter?.let { opponent ->
            font.color = Color.RED
            font.draw(batch, "Opponent: ${opponent.name}", Gdx.graphics.width - 200f, Gdx.graphics.height - 20f)
            font.draw(batch, "Health: ${opponent.health.toInt()}/${opponent.maxHealth.toInt()}", Gdx.graphics.width - 200f, Gdx.graphics.height - 40f)
            font.draw(batch, "Type: ${opponent.type.name.replace("_", " ")}", Gdx.graphics.width - 200f, Gdx.graphics.height - 60f)
        }
        
        // Round timer
        font.color = Color.YELLOW
        val timeLeft = maxRoundTime - roundTimer
        font.draw(batch, "Time: ${timeLeft.toInt()}s", Gdx.graphics.width / 2f - 40f, Gdx.graphics.height - 20f)
        
        batch.end()
    }
    
    private fun renderInstructions() {
        batch.begin()
        font.color = Color(1f, 1f, 1f, 0.6f)
        font.draw(batch, "Professional Combat Arena - Fictional Characters Only", 10f, 50f)
        font.draw(batch, "Real avatars reserved for networking and social features", 10f, 30f)
        font.draw(batch, "ESC: Return to Hub | WASD: Camera | Mouse: Look", 10f, 10f)
        batch.end()
    }
    
    private fun getCharacterDescription(type: CharacterType): String {
        return when (type) {
            CharacterType.CYBER_KNIGHT -> "Tech warrior with plasma abilities"
            CharacterType.ELEMENTAL_MAGE -> "Master of fire, ice, and lightning"
            CharacterType.TECH_WARRIOR -> "High-tech combat specialist"
            CharacterType.DRAGON_WARRIOR -> "Fierce melee and fire fighter"
            CharacterType.SHADOW_ASSASSIN -> "Stealth and psychic powers"
            CharacterType.CRYSTAL_ARCHER -> "Precision ranged combat"
            else -> "Balanced combat character"
        }
    }
    
    private fun startCombat() {
        if (playerCharacter != null) {
            // Create opponent
            val characterFactory = CombatCharacterFactory()
            opponentCharacter = characterFactory.createRandomOpponent(1)
            characterManager.addCharacter(opponentCharacter!!)
            
            // Position characters
            playerCharacter!!.position = Vector3(-8f, 1f, 0f)
            opponentCharacter!!.position = Vector3(8f, 1f, 0f)
            
            combatActive = true
            roundTimer = 0f
            showCharacterSelect = false
            showCombatHUD = true
            
            println("Combat started: ${playerCharacter!!.name} vs ${opponentCharacter!!.name}")
        }
    }
    
    private fun endCombatRound(result: String) {
        combatActive = false
        showCombatHUD = false
        println("Combat ended: $result")
        
        // Reset for next round
        opponentCharacter?.let {
            characterManager.removeCharacter(it.id)
        }
        opponentCharacter = null
        
        showCharacterSelect = true
    }
    
    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.ESCAPE -> {
                if (combatActive) {
                    endCombatRound("Player retreated")
                } else {
                    // Return to hub
                    Gdx.app.exit()
                }
            }
            
            Input.Keys.UP -> {
                if (showCharacterSelect) {
                    selectedCharacterType = (selectedCharacterType - 1 + playerCharacterTypes.size) % playerCharacterTypes.size
                }
            }
            
            Input.Keys.DOWN -> {
                if (showCharacterSelect) {
                    selectedCharacterType = (selectedCharacterType + 1) % playerCharacterTypes.size
                }
            }
            
            Input.Keys.ENTER -> {
                if (showCharacterSelect) {
                    // Create player character
                    val characterFactory = CombatCharacterFactory()
                    val selectedType = playerCharacterTypes[selectedCharacterType]
                    
                    playerCharacter = CombatCharacter(
                        id = "player_${System.currentTimeMillis()}",
                        name = "Player Champion",
                        type = selectedType,
                        personality = CharacterPersonality.BALANCED
                    )
                    characterManager.addCharacter(playerCharacter!!)
                    
                    startCombat()
                }
            }
            
            // Combat controls
            Input.Keys.NUM_1 -> {
                if (combatActive && playerCharacter != null) {
                    playerCharacter!!.castPower(0)
                }
            }
            Input.Keys.NUM_2 -> {
                if (combatActive && playerCharacter != null) {
                    playerCharacter!!.castPower(1)
                }
            }
            Input.Keys.NUM_3 -> {
                if (combatActive && playerCharacter != null) {
                    playerCharacter!!.castPower(2)
                }
            }
            Input.Keys.NUM_4 -> {
                if (combatActive && playerCharacter != null) {
                    playerCharacter!!.castPower(3)
                }
            }
            Input.Keys.U -> {
                if (combatActive && playerCharacter != null) {
                    playerCharacter!!.castUltimate()
                }
            }
        }
        return true
    }
    
    override fun dispose() {
        modelBatch.dispose()
        batch.dispose()
        font.dispose()
        shapeRenderer.dispose()
        arenaFloor.dispose()
        combatPlatform.dispose()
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