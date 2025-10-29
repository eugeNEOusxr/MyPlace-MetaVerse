package com.skyrelics

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.BitmapFont

class CompleteSkeletonTest : ApplicationAdapter() {
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var cameraController: CameraInputController
    private lateinit var skeletonInstance: ModelInstance
    private lateinit var completeSkeleton: CompleteSkeleton
    
    private lateinit var batch: SpriteBatch
    private lateinit var font: BitmapFont
    
    override fun create() {
        // Setup camera
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(3f, 1.5f, 3f)
        camera.lookAt(0f, 1f, 0f)
        camera.near = 0.1f
        camera.far = 300f
        camera.update()
        
        // Setup rendering
        modelBatch = ModelBatch()
        batch = SpriteBatch()
        font = BitmapFont()
        
        // Setup camera controller
        cameraController = CameraInputController(camera)
        Gdx.input.inputProcessor = cameraController
        
        println("🦴 COMPLETE HUMAN SKELETON GENERATOR 🦴")
        println("=======================================")
        
        // Create complete skeleton system
        completeSkeleton = CompleteSkeleton()
        
        // Generate a complete human skeleton with custom parameters
        val blueprint = CompleteSkeleton.SkeletalBlueprint(
            height = 1.75f,                    // 5'9" average height
            age = 35,                          // Adult with mature bone density
            gender = CompleteSkeleton.Gender.MALE,
            build = CompleteSkeleton.Build.ATHLETIC,
            pathology = listOf(
                CompleteSkeleton.BonePathology("Femur_Left", CompleteSkeleton.PathologyType.FRACTURE_HISTORY, 0.7f),
                CompleteSkeleton.BonePathology("Radius_Right", CompleteSkeleton.PathologyType.STRESS_FRACTURE, 0.4f)
            )
        )
        
        println("Generating complete anatomical skeleton...")
        val skeletonModel = completeSkeleton.generateCompleteSkeleton(blueprint)
        skeletonInstance = ModelInstance(skeletonModel)
        
        println()
        println("🎯 SKELETON STATISTICS:")
        println("📊 Total bones: ${completeSkeleton.getBoneCount()}")
        println("🔗 Total joints: ${completeSkeleton.getJointCount()}")
        println()
        
        // Print bone counts by type
        RealisticBoneSystem.BoneType.values().forEach { type ->
            val count = completeSkeleton.getBonesByType(type).size
            if (count > 0) {
                println("   ${type.name}: $count bones")
            }
        }
        
        println()
        println("🏗️ BONE REGIONS:")
        val regions = listOf("skull", "spine", "ribs", "arms", "hands", "pelvis", "legs", "feet")
        regions.forEach { region ->
            val bones = completeSkeleton.getBonesInRegion(region)
            println("   ${region.uppercase()}: ${bones.size} bones")
        }
        
        println()
        println("🎮 CONTROLS:")
        println("   Mouse: Orbit around skeleton")
        println("   WASD: Move camera")
        println("   Scroll: Zoom in/out")
        println()
        println("🔬 This is a medically accurate human skeleton!")
        println("   All 206 bones with realistic proportions")
        println("   Connected joints and anatomical hierarchy") 
        println("   Age, gender, and build variations")
        println("   Fracture history and pathology simulation")
    }
    
    override fun render() {
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        // Update camera
        cameraController.update()
        
        // Render skeleton
        modelBatch.begin(camera)
        modelBatch.render(skeletonInstance)
        modelBatch.end()
        
        // Render UI
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        batch.begin()
        
        font.color = Color.CYAN
        font.draw(batch, "🦴 COMPLETE HUMAN SKELETON", 20f, Gdx.graphics.height - 20f)
        
        font.color = Color.YELLOW  
        font.draw(batch, "Bones: ${completeSkeleton.getBoneCount()}", 20f, Gdx.graphics.height - 50f)
        font.draw(batch, "Joints: ${completeSkeleton.getJointCount()}", 20f, Gdx.graphics.height - 70f)
        
        font.color = Color.WHITE
        font.draw(batch, "Athletic Male, Age 35, 175cm", 20f, Gdx.graphics.height - 100f)
        font.draw(batch, "Previous fractures in left femur", 20f, Gdx.graphics.height - 120f)
        font.draw(batch, "Stress fractures in right radius", 20f, Gdx.graphics.height - 140f)
        
        batch.end()
    }
    
    override fun dispose() {
        modelBatch.dispose()
        batch.dispose()
        font.dispose()
    }
}

fun main() {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("🦴 Complete Human Skeleton - 206 Bones Connected!")
        setWindowedMode(1400, 900)
        useVsync(true)
        setForegroundFPS(60)
    }
    
    Lwjgl3Application(CompleteSkeletonTest(), config)
}