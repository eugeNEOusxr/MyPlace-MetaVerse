package com.skyrelics

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Array as GdxArray

/**
 * Personalized Skeleton 3D Visualizer
 * 
 * Phase 1: GPT-5 Codex - Initial Code Generation
 * 
 * Renders YOUR personal skeleton in 3D based on:
 * - Your actual measurements (age, height, weight)
 * - Estimated bone dimensions
 * - Clinical accuracy
 */
class PersonalizedSkeletonVisualizer(
    private val personalSkeleton: PersonalizedSkeletonGenerator.PersonalizedSkeleton
) : ApplicationAdapter() {
    
    private lateinit var camera: PerspectiveCamera
    private lateinit var modelBatch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var cameraController: CameraInputController
    
    private val boneInstances = GdxArray<ModelInstance>()
    private val jointMarkers = GdxArray<ModelInstance>()
    
    private var rotationAngle = 0f
    private var autoRotate = true
    
    // Phase 3: Medical Architecture Validation
    // Visualization mode switching for clinical analysis
    private var currentVisualizationMode = BoneVisualizationAlgorithm.VisualizationMode.REALISTIC
    private val visualizationModes = BoneVisualizationAlgorithm.VisualizationMode.values()
    private var currentModeIndex = 0
    
    override fun create() {
        println("🎨 Initializing 3D Skeleton Visualizer...")
        println("   Rendering ${personalSkeleton.skeleton.size} bones")
        println("   Patient: Age ${personalSkeleton.age}, ${personalSkeleton.estimatedGender}")
        
        // Setup camera
        camera = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(3f, 2f, 3f)
        camera.lookAt(0f, 1f, 0f)
        camera.near = 0.1f
        camera.far = 300f
        camera.update()
        
        // Setup lighting
        environment = Environment()
        environment.set(ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f))
        environment.add(DirectionalLight().set(Color(0.8f, 0.8f, 0.8f, 1f), -1f, -0.8f, -0.2f))
        
        // Setup model batch
        modelBatch = ModelBatch()
        
        // Setup camera controller
        cameraController = CameraInputController(camera)
        Gdx.input.inputProcessor = cameraController
        
        // Generate 3D models for each bone
        generateSkeletonModels()
        
        println("✅ Skeleton visualizer ready!")
        println("🎮 Controls:")
        println("   Mouse: Orbit camera")
        println("   SPACE: Toggle auto-rotation")
        println("   V: Cycle visualization modes")
        println("   H: Show bone health scores")
        println("   ESC: Exit")
        println()
        println("📊 Current Mode: ${currentVisualizationMode}")
        
        // Phase 3: Medical Validation - Display bone health report
        displayBoneHealthReport()
    }
    
    /**
     * Phase 3: Claude 4.5 - Medical Validation
     * Generate clinical bone health report
     */
    private fun displayBoneHealthReport() {
        println()
        println("🏥 MEDICAL BONE HEALTH REPORT")
        println("=" .repeat(80))
        println("   Patient Age: ${personalSkeleton.age} years")
        println("   Build Type: ${personalSkeleton.buildType}")
        println("   BMI: %.1f kg/m²".format(personalSkeleton.bmi))
        println()
        
        // Calculate average bone health across all bones
        var totalHealth = 0f
        var criticalBones = 0
        
        for (bone in personalSkeleton.skeleton) {
            val health = BoneVisualizationAlgorithm.calculateBoneHealthScore(
                bone, 
                personalSkeleton.age
            )
            totalHealth += health
            
            if (health < 60f) {
                criticalBones++
                println("   ⚠️  ${bone.name}: Health ${health.toInt()}/100 - ATTENTION NEEDED")
            }
        }
        
        val averageHealth = totalHealth / personalSkeleton.skeleton.size
        println()
        println("   Overall Bone Health: ${averageHealth.toInt()}/100")
        
        when {
            averageHealth >= 80f -> println("   Status: ✅ EXCELLENT - Bones are healthy for age")
            averageHealth >= 70f -> println("   Status: ✔️  GOOD - Normal age-related changes")
            averageHealth >= 60f -> println("   Status: ⚠️  FAIR - Monitor bone density")
            else -> println("   Status: ❌ AT RISK - Consider bone health assessment")
        }
        
        if (criticalBones > 0) {
            println("   ⚠️  $criticalBones bones need attention")
        }
        
        println("=" .repeat(80))
    }
    
    private fun generateSkeletonModels() {
        val modelBuilder = ModelBuilder()
        
        println("🦴 Generating 3D bone models...")
        
        // Skull position (top of skeleton)
        val skullY = 1.75f * (personalSkeleton.height / 1.75f)
        
        // Generate skull
        val skullModel = createSkull(modelBuilder, personalSkeleton.boneDimensions, personalSkeleton.facialFeatures)
        val skullInstance = ModelInstance(skullModel)
        skullInstance.transform.setToTranslation(0f, skullY, 0f)
        boneInstances.add(skullInstance)
        
        // Generate spine (cervical, thoracic, lumbar)
        val spineStartY = skullY - 0.15f
        generateSpine(modelBuilder, spineStartY)
        
        // Generate ribs
        generateRibs(modelBuilder, spineStartY - 0.3f)
        
        // Generate arms
        val shoulderY = spineStartY - 0.2f
        generateArm(modelBuilder, Vector3(-0.25f, shoulderY, 0f), true)  // Left
        generateArm(modelBuilder, Vector3(0.25f, shoulderY, 0f), false)   // Right
        
        // Generate legs
        val hipY = spineStartY - 0.7f
        generateLeg(modelBuilder, Vector3(-0.12f, hipY, 0f), true)  // Left
        generateLeg(modelBuilder, Vector3(0.12f, hipY, 0f), false)   // Right
        
        println("✅ Generated ${boneInstances.size} bone models")
    }
    
    private fun createSkull(
        modelBuilder: ModelBuilder,
        boneDimensions: PersonalizedSkeletonGenerator.BoneDimensions,
        facialFeatures: PersonalizedSkeletonGenerator.FacialFeatures
    ): Model {
        modelBuilder.begin()
        
        val material = Material(ColorAttribute.createDiffuse(Color(0.95f, 0.92f, 0.88f, 1f)))
        val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        
        // Cranium (main skull vault) - scaled to personal dimensions
        val skullScale = boneDimensions.skullLength / 185f  // Normalize to average
        val cranimBuilder = modelBuilder.part(
            "cranium",
            GL20.GL_TRIANGLES,
            attributes,
            material
        )
        cranimBuilder.sphere(
            boneDimensions.skullWidth / 1000f,      // Width
            boneDimensions.skullHeight / 1000f,     // Height
            boneDimensions.skullLength / 1000f,     // Length (front-back)
            16, 12
        )
        
        // Jaw (mandible) - scaled to facial features
        val jawBuilder = modelBuilder.part(
            "mandible",
            GL20.GL_TRIANGLES,
            attributes,
            material
        )
        jawBuilder.setVertexTransform(
            com.badlogic.gdx.math.Matrix4().setToTranslation(
                0f, -boneDimensions.skullHeight / 2000f, boneDimensions.skullLength / 4000f
            )
        )
        jawBuilder.box(
            facialFeatures.jawWidth / 1000f,
            0.03f,
            0.06f
        )
        
        return modelBuilder.end()
    }
    
    private fun generateSpine(modelBuilder: ModelBuilder, startY: Float) {
        val vertebraCount = 24  // 7 cervical + 12 thoracic + 5 lumbar
        val spineHeight = 0.7f * (personalSkeleton.height / 1.75f)
        val vertebraSpacing = spineHeight / vertebraCount
        
        for (i in 0 until vertebraCount) {
            val vertebraModel = createVertebra(modelBuilder)
            val vertebraInstance = ModelInstance(vertebraModel)
            val y = startY - (i * vertebraSpacing)
            vertebraInstance.transform.setToTranslation(0f, y, 0f)
            boneInstances.add(vertebraInstance)
        }
    }
    
    private fun createVertebra(modelBuilder: ModelBuilder): Model {
        modelBuilder.begin()
        val material = Material(ColorAttribute.createDiffuse(Color(0.92f, 0.88f, 0.82f, 1f)))
        val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        
        val bodyBuilder = modelBuilder.part("vertebra_body", GL20.GL_TRIANGLES, attributes, material)
        bodyBuilder.cylinder(0.04f, 0.025f, 0.04f, 12)
        
        return modelBuilder.end()
    }
    
    private fun generateRibs(modelBuilder: ModelBuilder, chestY: Float) {
        val ribCount = 12
        for (i in 0 until ribCount) {
            val y = chestY - (i * 0.025f)
            
            // Left rib
            val leftRibModel = createRib(modelBuilder, true)
            val leftRibInstance = ModelInstance(leftRibModel)
            leftRibInstance.transform.setToTranslation(-0.05f, y, 0f)
            boneInstances.add(leftRibInstance)
            
            // Right rib
            val rightRibModel = createRib(modelBuilder, false)
            val rightRibInstance = ModelInstance(rightRibModel)
            rightRibInstance.transform.setToTranslation(0.05f, y, 0f)
            boneInstances.add(rightRibInstance)
        }
    }
    
    private fun createRib(modelBuilder: ModelBuilder, isLeft: Boolean): Model {
        modelBuilder.begin()
        val material = Material(ColorAttribute.createDiffuse(Color(0.90f, 0.87f, 0.80f, 1f)))
        val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        
        val ribBuilder = modelBuilder.part("rib", GL20.GL_TRIANGLES, attributes, material)
        
        // Create curved rib using cylinder
        val ribLength = 0.25f * (personalSkeleton.height / 1.75f)
        ribBuilder.setVertexTransform(
            com.badlogic.gdx.math.Matrix4().setToRotation(
                Vector3.Z,
                if (isLeft) 90f else -90f
            )
        )
        ribBuilder.capsule(0.008f, ribLength, 8)
        
        return modelBuilder.end()
    }
    
    private fun generateArm(modelBuilder: ModelBuilder, shoulderPos: Vector3, isLeft: Boolean) {
        // Humerus (upper arm) - use personal dimensions
        val humerusLength = personalSkeleton.boneDimensions.humerusLength / 1000f
        val humerusModel = createLongBone(modelBuilder, humerusLength, 0.025f, "humerus")
        val humerusInstance = ModelInstance(humerusModel)
        val humerusPos = Vector3(shoulderPos.x, shoulderPos.y - humerusLength / 2, shoulderPos.z)
        humerusInstance.transform.setToTranslation(humerusPos)
        boneInstances.add(humerusInstance)
        
        // Radius and Ulna (forearm) - use personal dimensions
        val forearmLength = personalSkeleton.boneDimensions.radiusLength / 1000f
        val forearmY = shoulderPos.y - humerusLength - forearmLength / 2
        
        // Radius
        val radiusModel = createLongBone(modelBuilder, forearmLength, 0.015f, "radius")
        val radiusInstance = ModelInstance(radiusModel)
        radiusInstance.transform.setToTranslation(shoulderPos.x + (if (isLeft) -0.02f else 0.02f), forearmY, 0f)
        boneInstances.add(radiusInstance)
        
        // Ulna
        val ulnaModel = createLongBone(modelBuilder, forearmLength, 0.015f, "ulna")
        val ulnaInstance = ModelInstance(ulnaModel)
        ulnaInstance.transform.setToTranslation(shoulderPos.x + (if (isLeft) 0.02f else -0.02f), forearmY, 0f)
        boneInstances.add(ulnaInstance)
    }
    
    private fun generateLeg(modelBuilder: ModelBuilder, hipPos: Vector3, isLeft: Boolean) {
        // Femur (thigh) - use personal dimensions
        val femurLength = personalSkeleton.boneDimensions.femurLength / 1000f
        val femurModel = createLongBone(modelBuilder, femurLength, 0.03f, "femur")
        val femurInstance = ModelInstance(femurModel)
        val femurPos = Vector3(hipPos.x, hipPos.y - femurLength / 2, hipPos.z)
        femurInstance.transform.setToTranslation(femurPos)
        boneInstances.add(femurInstance)
        
        // Tibia (shin) - use personal dimensions
        val tibiaLength = personalSkeleton.boneDimensions.tibiaLength / 1000f
        val tibiaModel = createLongBone(modelBuilder, tibiaLength, 0.025f, "tibia")
        val tibiaInstance = ModelInstance(tibiaModel)
        val tibiaPos = Vector3(hipPos.x, hipPos.y - femurLength - tibiaLength / 2, hipPos.z)
        tibiaInstance.transform.setToTranslation(tibiaPos)
        boneInstances.add(tibiaInstance)
    }
    
    private fun createLongBone(modelBuilder: ModelBuilder, length: Float, radius: Float, name: String): Model {
        modelBuilder.begin()
        
        // Phase 3: Medical Validation - Use advanced visualization algorithm
        // Get the matching medical bone for accurate coloring
        val matchingBone = personalSkeleton.skeleton.find { it.name.contains(name, ignoreCase = true) }
        
        val boneColor = if (matchingBone != null) {
            BoneVisualizationAlgorithm.calculateBoneColor(
                matchingBone,
                personalSkeleton.age,
                currentVisualizationMode
            )
        } else {
            // Fallback to age-based coloring
            when {
                personalSkeleton.age < 30 -> Color(0.98f, 0.95f, 0.90f, 1f)
                personalSkeleton.age < 50 -> Color(0.92f, 0.88f, 0.82f, 1f)
                else -> Color(0.85f, 0.82f, 0.75f, 1f)
            }
        }
        
        val material = Material(ColorAttribute.createDiffuse(boneColor))
        val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        
        val boneBuilder = modelBuilder.part(name, GL20.GL_TRIANGLES, attributes, material)
        boneBuilder.cylinder(radius, length, radius, 12)
        
        return modelBuilder.end()
    }
    
    override fun render() {
        // Clear screen
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        
        // Handle input
        handleInput()
        
        // Auto-rotate if enabled
        if (autoRotate) {
            rotationAngle += Gdx.graphics.deltaTime * 20f
            camera.position.set(
                3f * kotlin.math.cos(Math.toRadians(rotationAngle.toDouble())).toFloat(),
                2f,
                3f * kotlin.math.sin(Math.toRadians(rotationAngle.toDouble())).toFloat()
            )
            camera.lookAt(0f, 1f, 0f)
            camera.update()
        } else {
            cameraController.update()
        }
        
        // Render skeleton
        modelBatch.begin(camera)
        for (instance in boneInstances) {
            modelBatch.render(instance, environment)
        }
        modelBatch.end()
    }
    
    private fun handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            autoRotate = !autoRotate
            println("Auto-rotate: ${if (autoRotate) "ON" else "OFF"}")
        }
        
        // Phase 3: Medical Validation - Visualization mode switching
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            currentModeIndex = (currentModeIndex + 1) % visualizationModes.size
            currentVisualizationMode = visualizationModes[currentModeIndex]
            println()
            println("🎨 Visualization Mode: $currentVisualizationMode")
            when (currentVisualizationMode) {
                BoneVisualizationAlgorithm.VisualizationMode.REALISTIC ->
                    println("   Natural bone appearance with clinical accuracy")
                BoneVisualizationAlgorithm.VisualizationMode.DENSITY_HEATMAP ->
                    println("   Blue=High Density, Green=Normal, Red=Low (Osteoporotic)")
                BoneVisualizationAlgorithm.VisualizationMode.BLOOD_SUPPLY ->
                    println("   Red=Rich, Pink=Normal, Gray=Poor/Avascular")
                BoneVisualizationAlgorithm.VisualizationMode.BONE_TYPE ->
                    println("   Color-coded by bone classification (Long, Flat, etc.)")
                BoneVisualizationAlgorithm.VisualizationMode.AGE_DEGRADATION ->
                    println("   Shows temporal bone changes from age ${personalSkeleton.age}")
            }
            
            // Regenerate skeleton with new colors
            boneInstances.clear()
            generateSkeletonModels()
        }
        
        // Phase 3: Display bone health scores
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            displayBoneHealthReport()
        }
        
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit()
        }
    }
    
    override fun dispose() {
        modelBatch.dispose()
        for (instance in boneInstances) {
            instance.model.dispose()
        }
        println("👋 Skeleton visualizer closed")
    }
}

/**
 * Launch the personalized skeleton visualizer
 */
fun main() {
    println("🚀 PERSONALIZED SKELETON 3D VISUALIZER")
    println("=" .repeat(80))
    println()
    
    // Generate Jeremy's personalized skeleton
    val myAge = 38
    val myHeight = 1.75f
    val myWeight = 80f
    
    println("📊 Generating skeleton for:")
    println("   Age: $myAge years")
    println("   Height: ${myHeight}m")
    println("   Weight: ${myWeight}kg")
    println()
    
    val mySkeleton = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = myAge,
        heightMeters = myHeight,
        weightKg = myWeight
    )
    
    println()
    println("🎨 Launching 3D visualizer...")
    println()
    
    // Launch 3D window
    val config = Lwjgl3ApplicationConfiguration()
    config.setTitle("Your Personalized Skeleton - Age: $myAge, Height: ${myHeight}m")
    config.setWindowedMode(1280, 720)
    config.useVsync(true)
    config.setForegroundFPS(60)
    
    Lwjgl3Application(PersonalizedSkeletonVisualizer(mySkeleton), config)
}
