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
import com.badlogic.gdx.math.Vector3

class BoneSystemTest : ApplicationAdapter() {
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var cameraController: CameraInputController
    private lateinit var boneInstance: ModelInstance
    
    override fun create() {
        // Setup camera
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(2f, 2f, 2f)
        camera.lookAt(0f, 0f, 0f)
        camera.near = 1f
        camera.far = 300f
        camera.update()
        
        // Setup model batch
        modelBatch = ModelBatch()
        
        // Setup camera controller
        cameraController = CameraInputController(camera)
        Gdx.input.inputProcessor = cameraController
        
        // Create a realistic bone system
        val boneSystem = RealisticBoneSystem()
        
        // Create a test bone segment (femur - thigh bone)
        val femurSegment = RealisticBoneSystem.BoneSegment(
            name = "Femur",
            startPos = Vector3(0f, 0f, 0f),
            endPos = Vector3(0f, 0.5f, 0f),
            startThickness = 0.03f,
            endThickness = 0.025f,
            boneType = RealisticBoneSystem.BoneType.LONG_BONE,
            density = 1.0f,
            age = 25,
            previousInjuries = mutableListOf(
                RealisticBoneSystem.FracturePoint(
                    position = Vector3(0f, 0.25f, 0f),
                    severity = 0.8f,  // Severe break
                    age = 365f,       // 365 days ago
                    fractureType = RealisticBoneSystem.FractureType.SIMPLE
                )
            )
        )
        
        // Generate the realistic bone model
        val boneModel = boneSystem.createRealisticBone(femurSegment)
        boneInstance = ModelInstance(boneModel)
        
        println("🦴 Realistic Bone System Test")
        println("Created femur bone with:")
        println("- Multiple anatomical layers (periosteum, cortical, cancellous)")
        println("- Previous fracture history")
        println("- Age-appropriate density")
        println()
        println("Controls:")
        println("- Mouse: Look around")
        println("- WASD: Move camera")
    }
    
    override fun render() {
        // Clear screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        // Update camera
        cameraController.update()
        
        // Render bone
        modelBatch.begin(camera)
        modelBatch.render(boneInstance)
        modelBatch.end()
    }
    
    override fun dispose() {
        modelBatch.dispose()
    }
}

fun main() {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("🦴 Realistic Bone System Test")
        setWindowedMode(1200, 800)
        useVsync(true)
    }
    
    Lwjgl3Application(BoneSystemTest(), config)
}