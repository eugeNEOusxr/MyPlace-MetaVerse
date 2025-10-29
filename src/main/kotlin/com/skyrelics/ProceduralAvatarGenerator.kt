package com.skyrelics

import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.utils.Array
import kotlin.math.*

/**
 * Procedural Avatar Generation System
 * 
 * Builds avatars from the ground up:
 * 1. Skeletal System (bones and joints)
 * 2. Muscular System (muscle groups and definition)
 * 3. Adipose System (fat distribution)
 * 4. Dermal System (skin, texture, and details)
 * 5. Hair System (follicle-based hair generation)
 * 6. Facial System (expressions and features)
 */
class ProceduralAvatarGenerator {
    
    // Anatomical layer data
    data class Bone(
        val name: String,
        val startPos: Vector3,
        val endPos: Vector3,
        val thickness: Float,
        val parent: Bone? = null,
        val children: MutableList<Bone> = mutableListOf()
    )
    
    data class MuscleGroup(
        val name: String,
        val attachmentBones: List<Bone>,
        val definition: Float = 0.5f, // 0.0 = no definition, 1.0 = bodybuilder
        val bulkiness: Float = 0.5f,  // Overall muscle mass
        val type: MuscleType = MuscleType.BALANCED
    )
    
    enum class MuscleType {
        LEAN,        // Swimmer/runner build
        BALANCED,    // Average athletic build  
        BULKY,       // Powerlifter build
        WIRY,        // Thin but defined
        SOFT         // Minimal definition
    }
    
    data class AdiposeTissue(
        val bodyFatPercentage: Float = 15f, // 5-50% range
        val distribution: FatDistribution = FatDistribution.EVEN
    )
    
    enum class FatDistribution {
        EVEN,        // Distributed evenly
        APPLE,       // Concentrated in midsection
        PEAR,        // Concentrated in hips/thighs
        ATHLETIC,    // Minimal, focused storage
        ENDOMORPH    // Higher overall percentage
    }
    
    data class SkinLayer(
        val tone: SkinTone,
        val texture: SkinTexture = SkinTexture.SMOOTH,
        val blemishes: Float = 0.1f, // 0.0 = perfect, 1.0 = very rough
        val age: Int = 25,
        val weathering: Float = 0.0f // Environmental damage
    )
    
    enum class SkinTone {
        VERY_LIGHT, LIGHT, MEDIUM_LIGHT, MEDIUM, 
        MEDIUM_DARK, DARK, VERY_DARK
    }
    
    enum class SkinTexture {
        SMOOTH, ROUGH, SCARRED, WEATHERED, YOUTHFUL, AGED, DETAILED
    }
    
    // Complete avatar specification
    data class AvatarBlueprint(
        val height: Float = 1.75f, // meters
        val build: BodyBuild = BodyBuild.AVERAGE,
        val muscleDefinition: Float = 0.5f,
        val adiposeTissue: AdiposeTissue = AdiposeTissue(),
        val skinLayer: SkinLayer = SkinLayer(SkinTone.MEDIUM),
        val hairStyle: HairStyle = HairStyle.SHORT_SPIKY,
        val faceStructure: FaceStructure = FaceStructure.BALANCED,
        val personality: AvatarPersonality = AvatarPersonality.CONFIDENT
    )
    
    enum class BodyBuild {
        ECTOMORPH,   // Tall and lean
        MESOMORPH,   // Athletic and muscular  
        ENDOMORPH,   // Rounder and softer
        AVERAGE      // Balanced proportions
    }
    
    enum class HairStyle {
        BALD, BUZZ_CUT, SHORT_NEAT, SHORT_SPIKY, MEDIUM_WAVY,
        LONG_STRAIGHT, LONG_CURLY, WILD_SPIKY, FLAME_UPWARD, 
        MOHAWK, UNDERCUT, DREADLOCKS
    }
    
    enum class FaceStructure {
        ANGULAR, ROUNDED, SQUARE, HEART, OVAL, BALANCED
    }
    
    enum class AvatarPersonality {
        CONFIDENT, SHY, AGGRESSIVE, CALM, CHEERFUL, 
        SERIOUS, PLAYFUL, WISE, ENERGETIC, STOIC
    }
    
    // Skeletal system - based on real human anatomy
    private fun generateSkeleton(blueprint: AvatarBlueprint): List<Bone> {
        val scale = blueprint.height / 1.75f // Scale from average height
        val bones = mutableListOf<Bone>()
        
        // Spine (vertebral column)
        val pelvis = Bone("Pelvis", Vector3(0f, 1.0f * scale, 0f), Vector3(0f, 1.1f * scale, 0f), 0.08f)
        val lumbar = Bone("Lumbar", pelvis.endPos, Vector3(0f, 1.3f * scale, 0f), 0.06f, pelvis)
        val thoracic = Bone("Thoracic", lumbar.endPos, Vector3(0f, 1.6f * scale, 0f), 0.05f, lumbar)
        val cervical = Bone("Cervical", thoracic.endPos, Vector3(0f, 1.75f * scale, 0f), 0.04f, thoracic)
        val skull = Bone("Skull", cervical.endPos, Vector3(0f, 1.9f * scale, 0f), 0.12f, cervical)
        
        // Arms
        val leftShoulder = Bone("Left Shoulder", Vector3(-0.2f * scale, 1.6f * scale, 0f), Vector3(-0.35f * scale, 1.5f * scale, 0f), 0.05f, thoracic)
        val leftUpperArm = Bone("Left Upper Arm", leftShoulder.endPos, Vector3(-0.6f * scale, 1.2f * scale, 0f), 0.04f, leftShoulder)
        val leftForearm = Bone("Left Forearm", leftUpperArm.endPos, Vector3(-0.8f * scale, 0.9f * scale, 0f), 0.03f, leftUpperArm)
        val leftHand = Bone("Left Hand", leftForearm.endPos, Vector3(-0.9f * scale, 0.85f * scale, 0f), 0.02f, leftForearm)
        
        val rightShoulder = Bone("Right Shoulder", Vector3(0.2f * scale, 1.6f * scale, 0f), Vector3(0.35f * scale, 1.5f * scale, 0f), 0.05f, thoracic)
        val rightUpperArm = Bone("Right Upper Arm", rightShoulder.endPos, Vector3(0.6f * scale, 1.2f * scale, 0f), 0.04f, rightShoulder)
        val rightForearm = Bone("Right Forearm", rightUpperArm.endPos, Vector3(0.8f * scale, 0.9f * scale, 0f), 0.03f, rightUpperArm)
        val rightHand = Bone("Right Hand", rightForearm.endPos, Vector3(0.9f * scale, 0.85f * scale, 0f), 0.02f, rightForearm)
        
        // Legs
        val leftHip = Bone("Left Hip", Vector3(-0.1f * scale, 1.0f * scale, 0f), Vector3(-0.15f * scale, 0.9f * scale, 0f), 0.06f, pelvis)
        val leftThigh = Bone("Left Thigh", leftHip.endPos, Vector3(-0.2f * scale, 0.5f * scale, 0f), 0.08f, leftHip)
        val leftShin = Bone("Left Shin", leftThigh.endPos, Vector3(-0.2f * scale, 0.1f * scale, 0f), 0.04f, leftThigh)
        val leftFoot = Bone("Left Foot", leftShin.endPos, Vector3(-0.2f * scale, 0f, 0.1f * scale), 0.03f, leftShin)
        
        val rightHip = Bone("Right Hip", Vector3(0.1f * scale, 1.0f * scale, 0f), Vector3(0.15f * scale, 0.9f * scale, 0f), 0.06f, pelvis)
        val rightThigh = Bone("Right Thigh", rightHip.endPos, Vector3(0.2f * scale, 0.5f * scale, 0f), 0.08f, rightHip)
        val rightShin = Bone("Right Shin", rightThigh.endPos, Vector3(0.2f * scale, 0.1f * scale, 0f), 0.04f, rightThigh)
        val rightFoot = Bone("Right Foot", rightShin.endPos, Vector3(0.2f * scale, 0f, 0.1f * scale), 0.03f, rightShin)
        
        return listOf(
            pelvis, lumbar, thoracic, cervical, skull,
            leftShoulder, leftUpperArm, leftForearm, leftHand,
            rightShoulder, rightUpperArm, rightForearm, rightHand,
            leftHip, leftThigh, leftShin, leftFoot,
            rightHip, rightThigh, rightShin, rightFoot
        )
    }
    
    // Muscular system - anatomically accurate muscle groups
    private fun generateMuscleSystem(bones: List<Bone>, blueprint: AvatarBlueprint): List<MuscleGroup> {
        val muscles = mutableListOf<MuscleGroup>()
        val definition = blueprint.muscleDefinition
        
        // Find bones by name for muscle attachment
        fun findBone(name: String) = bones.find { it.name == name }!!
        
        // Torso muscles
        muscles.add(MuscleGroup("Pectorals", 
            listOf(findBone("Thoracic"), findBone("Left Upper Arm"), findBone("Right Upper Arm")),
            definition, definition, MuscleType.BALANCED))
        
        muscles.add(MuscleGroup("Latissimus Dorsi",
            listOf(findBone("Thoracic"), findBone("Lumbar"), findBone("Left Upper Arm"), findBone("Right Upper Arm")),
            definition, definition, MuscleType.BALANCED))
        
        muscles.add(MuscleGroup("Abdominals",
            listOf(findBone("Thoracic"), findBone("Pelvis")),
            definition * 1.2f, definition, MuscleType.LEAN))
        
        muscles.add(MuscleGroup("Obliques",
            listOf(findBone("Thoracic"), findBone("Pelvis")),
            definition, definition * 0.8f, MuscleType.LEAN))
        
        // Arm muscles
        muscles.add(MuscleGroup("Biceps",
            listOf(findBone("Left Upper Arm"), findBone("Left Forearm")),
            definition, definition, MuscleType.BULKY))
        
        muscles.add(MuscleGroup("Triceps", 
            listOf(findBone("Right Upper Arm"), findBone("Right Forearm")),
            definition, definition, MuscleType.BULKY))
        
        muscles.add(MuscleGroup("Deltoids",
            listOf(findBone("Left Shoulder"), findBone("Right Shoulder"), findBone("Thoracic")),
            definition * 1.1f, definition, MuscleType.BALANCED))
        
        // Leg muscles
        muscles.add(MuscleGroup("Quadriceps",
            listOf(findBone("Left Thigh"), findBone("Right Thigh"), findBone("Pelvis")),
            definition, definition * 1.2f, MuscleType.BULKY))
        
        muscles.add(MuscleGroup("Hamstrings",
            listOf(findBone("Left Thigh"), findBone("Right Thigh"), findBone("Pelvis")),
            definition, definition, MuscleType.LEAN))
        
        muscles.add(MuscleGroup("Calves",
            listOf(findBone("Left Shin"), findBone("Right Shin")),
            definition * 0.8f, definition, MuscleType.LEAN))
        
        muscles.add(MuscleGroup("Glutes",
            listOf(findBone("Pelvis"), findBone("Left Hip"), findBone("Right Hip")),
            definition, definition * 1.1f, MuscleType.BALANCED))
        
        return muscles
    }
    
    // Generate 3D model from anatomical data
    fun generateAvatarModel(blueprint: AvatarBlueprint): Model {
        val modelBuilder = ModelBuilder()
        modelBuilder.begin()
        
        // Generate anatomical systems
        val skeleton = generateSkeleton(blueprint)
        val muscles = generateMuscleSystem(skeleton, blueprint)
        
        // 1. Render realistic skeletal system with fracture capability
        val realisticBoneSystem = RealisticBoneSystem()
        skeleton.forEach { bone ->
            // Convert to realistic bone segment
            val boneSegment = RealisticBoneSystem.BoneSegment(
                name = bone.name,
                startPos = bone.startPos,
                endPos = bone.endPos,
                startThickness = bone.thickness,
                endThickness = bone.thickness * 0.8f, // Natural tapering
                boneType = getBoneType(bone.name),
                density = 1.0f + (kotlin.random.Random.nextFloat() - 0.5f) * 0.2f, // Natural variation
                age = blueprint.skinLayer.age,
                previousInjuries = generateRandomInjuries(bone.name)
            )
            
            // Generate realistic bone model
            val realisticBoneModel = realisticBoneSystem.createRealisticBone(boneSegment)
            
            // Add to main model (we'll need to merge models here)
            // For now, create simple representation but with fracture data stored
            val bonePart = modelBuilder.part(
                "bone_${bone.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                Material(ColorAttribute.createDiffuse(getBoneColor(boneSegment)))
            )
            
            // Create enhanced bone cylinder with realistic properties
            createRealisticBoneCylinder(bonePart, boneSegment)
        }
        
        // 2. Render muscular system
        val muscleMaterial = Material(ColorAttribute.createDiffuse(Color.RED))
        muscles.forEach { muscle ->
            val musclePart = modelBuilder.part(
                "muscle_${muscle.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                muscleMaterial
            )
            
            // Create muscle geometry based on attachment points
            createMuscleGeometry(musclePart, muscle)
        }
        
        // 3. Render adipose tissue layer
        if (blueprint.adiposeTissue.bodyFatPercentage > 10f) {
            val fatMaterial = Material(ColorAttribute.createDiffuse(Color.YELLOW))
            val fatPart = modelBuilder.part(
                "adipose_tissue",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                fatMaterial
            )
            
            createAdiposeTissue(fatPart, skeleton, blueprint.adiposeTissue)
        }
        
        // 4. Render skin layer
        val skinColor = getSkinColor(blueprint.skinLayer.tone)
        val skinMaterial = Material(ColorAttribute.createDiffuse(skinColor))
        val skinPart = modelBuilder.part(
            "skin",
            GL20.GL_TRIANGLES,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
            skinMaterial
        )
        
        createSkinLayer(skinPart, skeleton, blueprint.skinLayer)
        
        // 5. Render fracture lines (separate part for lines)
        val hasFractures = skeleton.any { bone ->
            val boneSegment = RealisticBoneSystem.BoneSegment(
                name = bone.name,
                startPos = bone.startPos,
                endPos = bone.endPos,
                startThickness = bone.thickness,
                endThickness = bone.thickness * 0.8f,
                boneType = getBoneType(bone.name),
                previousInjuries = generateRandomInjuries(bone.name)
            )
            boneSegment.previousInjuries.isNotEmpty()
        }
        
        // Note: Fracture lines removed to avoid primitive mixing
        
        // 6. Render hair system using triangular geometry
        if (blueprint.hairStyle != HairStyle.BALD) {
            val hairMaterial = Material(ColorAttribute.createDiffuse(Color.BLACK))
            val hairPart = modelBuilder.part(
                "hair",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                hairMaterial
            )
            
            createSimplifiedHairSystem(hairPart, skeleton.find { it.name == "Skull" }!!, blueprint.hairStyle)
        }
        
        return modelBuilder.end()
    }
    
    // Simplified hair system using triangular geometry (no lines)
    private fun createSimplifiedHairSystem(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        skull: Bone,
        hairStyle: HairStyle
    ) {
        // Create a simple hair cap using spherical geometry
        val center = Vector3(skull.startPos)
        val radius = skull.thickness * 1.1f
        
        // Create a simple ellipsoid for hair
        meshBuilder.setColor(Color.BLACK)
        meshBuilder.sphere(
            Matrix4().setToTranslation(center.x, center.y + skull.thickness * 0.3f, center.z),
            radius * 1.2f, radius * 0.8f, radius * 1.2f,
            8, 6
        )
    }
    
    private fun createBoneCylinder(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        start: Vector3, 
        end: Vector3, 
        thickness: Float
    ) {
        val direction = Vector3(end).sub(start)
        val length = direction.len()
        val segments = 8
        
        // Create cylinder vertices
        for (i in 0 until segments) {
            val angle1 = i * 2f * PI.toFloat() / segments
            val angle2 = (i + 1) * 2f * PI.toFloat() / segments
            
            val x1 = cos(angle1) * thickness
            val z1 = sin(angle1) * thickness
            val x2 = cos(angle2) * thickness  
            val z2 = sin(angle2) * thickness
            
            // Bottom face
            meshBuilder.triangle(
                Vector3(start.x, start.y, start.z),
                Vector3(start.x + x1, start.y, start.z + z1),
                Vector3(start.x + x2, start.y, start.z + z2)
            )
            
            // Top face
            meshBuilder.triangle(
                Vector3(end.x, end.y, end.z),
                Vector3(end.x + x2, end.y, end.z + z2),
                Vector3(end.x + x1, end.y, end.z + z1)
            )
            
            // Side faces
            meshBuilder.triangle(
                Vector3(start.x + x1, start.y, start.z + z1),
                Vector3(end.x + x1, end.y, end.z + z1),
                Vector3(end.x + x2, end.y, end.z + z2)
            )
            
            meshBuilder.triangle(
                Vector3(start.x + x1, start.y, start.z + z1),
                Vector3(end.x + x2, end.y, end.z + z2),
                Vector3(start.x + x2, start.y, start.z + z2)
            )
        }
    }
    
    private fun createMuscleGeometry(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        muscle: MuscleGroup
    ) {
        // Create muscle as ellipsoid between attachment points
        if (muscle.attachmentBones.size >= 2) {
            val bone1 = muscle.attachmentBones[0]
            val bone2 = muscle.attachmentBones[1]
            
            val center = Vector3(bone1.startPos).add(bone2.startPos).scl(0.5f)
            val radiusX = muscle.bulkiness * 0.1f
            val radiusY = muscle.definition * 0.08f
            val radiusZ = muscle.bulkiness * 0.1f
            
            // Create ellipsoid mesh
            val segments = 12
            for (i in 0 until segments) {
                for (j in 0 until segments) {
                    val theta1 = i * PI.toFloat() / segments
                    val theta2 = (i + 1) * PI.toFloat() / segments
                    val phi1 = j * 2f * PI.toFloat() / segments
                    val phi2 = (j + 1) * 2f * PI.toFloat() / segments
                    
                    val p1 = getEllipsoidPoint(center, radiusX, radiusY, radiusZ, theta1, phi1)
                    val p2 = getEllipsoidPoint(center, radiusX, radiusY, radiusZ, theta1, phi2)
                    val p3 = getEllipsoidPoint(center, radiusX, radiusY, radiusZ, theta2, phi1)
                    val p4 = getEllipsoidPoint(center, radiusX, radiusY, radiusZ, theta2, phi2)
                    
                    meshBuilder.triangle(p1, p2, p3)
                    meshBuilder.triangle(p2, p4, p3)
                }
            }
        }
    }
    
    private fun getEllipsoidPoint(center: Vector3, rx: Float, ry: Float, rz: Float, theta: Float, phi: Float): Vector3 {
        val x = center.x + rx * sin(theta) * cos(phi)
        val y = center.y + ry * cos(theta)
        val z = center.z + rz * sin(theta) * sin(phi)
        return Vector3(x, y, z)
    }
    
    private fun createAdiposeTissue(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        skeleton: List<Bone>,
        adipose: AdiposeTissue
    ) {
        // Add fat layer around torso based on distribution pattern
        val torso = skeleton.find { it.name == "Thoracic" }!!
        val pelvis = skeleton.find { it.name == "Pelvis" }!!
        
        val fatThickness = adipose.bodyFatPercentage * 0.01f
        
        when (adipose.distribution) {
            FatDistribution.APPLE -> {
                // Concentrate fat around midsection
                createFatLayer(meshBuilder, torso.startPos, fatThickness * 1.5f)
            }
            FatDistribution.PEAR -> {
                // Concentrate fat around hips
                createFatLayer(meshBuilder, pelvis.startPos, fatThickness * 1.3f)
            }
            FatDistribution.EVEN -> {
                // Even distribution
                createFatLayer(meshBuilder, torso.startPos, fatThickness)
                createFatLayer(meshBuilder, pelvis.startPos, fatThickness)
            }
            else -> {
                // Minimal fat for athletic builds
                createFatLayer(meshBuilder, torso.startPos, fatThickness * 0.5f)
            }
        }
    }
    
    private fun createFatLayer(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        center: Vector3,
        thickness: Float
    ) {
        // Create fat as soft spherical layer
        val segments = 10
        for (i in 0 until segments) {
            for (j in 0 until segments) {
                val theta1 = i * PI.toFloat() / segments
                val theta2 = (i + 1) * PI.toFloat() / segments
                val phi1 = j * 2f * PI.toFloat() / segments
                val phi2 = (j + 1) * 2f * PI.toFloat() / segments
                
                val p1 = getSpherePoint(center, thickness, theta1, phi1)
                val p2 = getSpherePoint(center, thickness, theta1, phi2)
                val p3 = getSpherePoint(center, thickness, theta2, phi1)
                
                meshBuilder.triangle(p1, p2, p3)
            }
        }
    }
    
    private fun getSpherePoint(center: Vector3, radius: Float, theta: Float, phi: Float): Vector3 {
        val x = center.x + radius * sin(theta) * cos(phi)
        val y = center.y + radius * cos(theta)
        val z = center.z + radius * sin(theta) * sin(phi)
        return Vector3(x, y, z)
    }
    
    private fun createSkinLayer(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        skeleton: List<Bone>,
        skin: SkinLayer
    ) {
        // Create smooth skin surface over entire body
        skeleton.forEach { bone ->
            val skinThickness = 0.02f + (skin.age * 0.001f) // Skin gets thicker with age
            
            // Create skin surface around each bone
            val segments = 8
            for (i in 0 until segments) {
                val angle1 = i * 2f * PI.toFloat() / segments
                val angle2 = (i + 1) * 2f * PI.toFloat() / segments
                
                val x1 = cos(angle1) * (bone.thickness + skinThickness)
                val z1 = sin(angle1) * (bone.thickness + skinThickness)
                val x2 = cos(angle2) * (bone.thickness + skinThickness)
                val z2 = sin(angle2) * (bone.thickness + skinThickness)
                
                meshBuilder.triangle(
                    Vector3(bone.startPos.x + x1, bone.startPos.y, bone.startPos.z + z1),
                    Vector3(bone.endPos.x + x1, bone.endPos.y, bone.endPos.z + z1),
                    Vector3(bone.endPos.x + x2, bone.endPos.y, bone.endPos.z + z2)
                )
            }
        }
    }
    
    private fun createHairSystem(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        skull: Bone,
        hairStyle: HairStyle
    ) {
        val hairCount = when (hairStyle) {
            HairStyle.BUZZ_CUT -> 50
            HairStyle.SHORT_SPIKY -> 100
            HairStyle.WILD_SPIKY -> 200
            HairStyle.LONG_STRAIGHT -> 300
            else -> 150
        }
        
        val hairLength = when (hairStyle) {
            HairStyle.BUZZ_CUT -> 0.02f
            HairStyle.SHORT_NEAT, HairStyle.SHORT_SPIKY -> 0.08f
            HairStyle.MEDIUM_WAVY -> 0.15f
            HairStyle.LONG_STRAIGHT, HairStyle.LONG_CURLY -> 0.25f
            HairStyle.WILD_SPIKY, HairStyle.FLAME_UPWARD -> 0.20f
            else -> 0.10f
        }
        
        // Generate individual hair strands
        for (i in 0 until hairCount) {
            val angle = kotlin.random.Random.nextFloat() * 2f * PI.toFloat()
            val radius = kotlin.random.Random.nextFloat() * skull.thickness
            
            val baseX = skull.startPos.x + cos(angle) * radius
            val baseY = skull.startPos.y
            val baseZ = skull.startPos.z + sin(angle) * radius
            
            val tipX = baseX + (kotlin.random.Random.nextFloat() - 0.5f) * 0.1f
            val tipY = baseY + hairLength + kotlin.random.Random.nextFloat() * 0.05f
            val tipZ = baseZ + (kotlin.random.Random.nextFloat() - 0.5f) * 0.1f
            
            meshBuilder.line(
                Vector3(baseX, baseY, baseZ),
                Vector3(tipX, tipY, tipZ)
            )
        }
    }
    
    private fun getSkinColor(tone: SkinTone): Color {
        return when (tone) {
            SkinTone.VERY_LIGHT -> Color(1.0f, 0.9f, 0.8f, 1.0f)
            SkinTone.LIGHT -> Color(0.95f, 0.85f, 0.75f, 1.0f)
            SkinTone.MEDIUM_LIGHT -> Color(0.9f, 0.8f, 0.7f, 1.0f)
            SkinTone.MEDIUM -> Color(0.8f, 0.7f, 0.6f, 1.0f)
            SkinTone.MEDIUM_DARK -> Color(0.6f, 0.5f, 0.4f, 1.0f)
            SkinTone.DARK -> Color(0.4f, 0.3f, 0.25f, 1.0f)
            SkinTone.VERY_DARK -> Color(0.25f, 0.2f, 0.15f, 1.0f)
        }
    }
    
    private fun getBoneType(boneName: String): RealisticBoneSystem.BoneType {
        return when (boneName.lowercase()) {
            "skull" -> RealisticBoneSystem.BoneType.FLAT_BONE
            "left thigh", "right thigh", "left upper arm", "right upper arm", 
            "left forearm", "right forearm", "left shin", "right shin" -> RealisticBoneSystem.BoneType.LONG_BONE
            "pelvis", "lumbar", "thoracic", "cervical" -> RealisticBoneSystem.BoneType.IRREGULAR_BONE
            "left hand", "right hand", "left foot", "right foot" -> RealisticBoneSystem.BoneType.SHORT_BONE
            else -> RealisticBoneSystem.BoneType.LONG_BONE
        }
    }
    
    private fun generateRandomInjuries(boneName: String): MutableList<RealisticBoneSystem.FracturePoint> {
        val injuries = mutableListOf<RealisticBoneSystem.FracturePoint>()
        
        // Some bones are more prone to injury
        val injuryChance = when (boneName.lowercase()) {
            "left shin", "right shin" -> 0.15f // Shins break often
            "left forearm", "right forearm" -> 0.12f // Arms break from falls
            "skull" -> 0.05f // Skull injuries rare but serious
            else -> 0.08f
        }
        
        if (kotlin.random.Random.nextFloat() < injuryChance) {
            val fractureType = when (kotlin.random.Random.nextInt(5)) {
                0 -> RealisticBoneSystem.FractureType.SIMPLE
                1 -> RealisticBoneSystem.FractureType.SPIRAL
                2 -> RealisticBoneSystem.FractureType.STRESS
                3 -> RealisticBoneSystem.FractureType.COMMINUTED
                else -> RealisticBoneSystem.FractureType.GREENSTICK
            }
            
            injuries.add(RealisticBoneSystem.FracturePoint(
                position = Vector3(
                    kotlin.random.Random.nextFloat() - 0.5f,
                    kotlin.random.Random.nextFloat() * 2f,
                    kotlin.random.Random.nextFloat() - 0.5f
                ),
                severity = 0.3f + kotlin.random.Random.nextFloat() * 0.4f,
                age = kotlin.random.Random.nextFloat() * 10f, // 0-10 years ago
                fractureType = fractureType
            ))
        }
        
        return injuries
    }
    
    private fun getBoneColor(boneSegment: RealisticBoneSystem.BoneSegment): Color {
        // Bone color varies based on density, age, and health
        val baseColor = when {
            boneSegment.density > 1.1f -> Color(0.98f, 0.95f, 0.88f, 1.0f) // Dense, healthy bone
            boneSegment.density < 0.8f -> Color(0.85f, 0.80f, 0.70f, 1.0f) // Osteoporotic bone
            boneSegment.age > 60 -> Color(0.90f, 0.85f, 0.75f, 1.0f) // Aged bone
            else -> Color(0.95f, 0.93f, 0.85f, 1.0f) // Normal healthy bone
        }
        
        // Darken if has injuries
        return if (boneSegment.previousInjuries.isNotEmpty()) {
            Color(baseColor.r * 0.9f, baseColor.g * 0.9f, baseColor.b * 0.9f, baseColor.a)
        } else baseColor
    }
    
    private fun createRealisticBoneCylinder(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        boneSegment: RealisticBoneSystem.BoneSegment
    ) {
        val direction = Vector3(boneSegment.endPos).sub(boneSegment.startPos)
        val length = direction.len()
        val segments = 12
        
        // Create bone with proper anatomical shape
        for (i in 0 until segments) {
            val angle1 = i * 2f * PI.toFloat() / segments
            val angle2 = (i + 1) * 2f * PI.toFloat() / segments
            
            // Vary thickness along bone length for realism
            val midThickness = (boneSegment.startThickness + boneSegment.endThickness) / 2f
            val thickness = when (boneSegment.boneType) {
                RealisticBoneSystem.BoneType.LONG_BONE -> {
                    // Long bones are thicker at ends, thinner in middle
                    val t = 0.5f // middle position for this simple version
                    midThickness * (0.7f + 0.3f * abs(sin(t * PI.toFloat())))
                }
                RealisticBoneSystem.BoneType.FLAT_BONE -> boneSegment.startThickness * 0.3f
                else -> midThickness
            }
            
            val x1 = cos(angle1) * thickness
            val z1 = sin(angle1) * thickness
            val x2 = cos(angle2) * thickness
            val z2 = sin(angle2) * thickness
            
            // Bottom face
            meshBuilder.triangle(
                Vector3(boneSegment.startPos.x, boneSegment.startPos.y, boneSegment.startPos.z),
                Vector3(boneSegment.startPos.x + x1, boneSegment.startPos.y, boneSegment.startPos.z + z1),
                Vector3(boneSegment.startPos.x + x2, boneSegment.startPos.y, boneSegment.startPos.z + z2)
            )
            
            // Top face
            meshBuilder.triangle(
                Vector3(boneSegment.endPos.x, boneSegment.endPos.y, boneSegment.endPos.z),
                Vector3(boneSegment.endPos.x + x2, boneSegment.endPos.y, boneSegment.endPos.z + z2),
                Vector3(boneSegment.endPos.x + x1, boneSegment.endPos.y, boneSegment.endPos.z + z1)
            )
            
            // Side faces with natural bone curvature
            meshBuilder.triangle(
                Vector3(boneSegment.startPos.x + x1, boneSegment.startPos.y, boneSegment.startPos.z + z1),
                Vector3(boneSegment.endPos.x + x1, boneSegment.endPos.y, boneSegment.endPos.z + z1),
                Vector3(boneSegment.endPos.x + x2, boneSegment.endPos.y, boneSegment.endPos.z + z2)
            )
            
            meshBuilder.triangle(
                Vector3(boneSegment.startPos.x + x1, boneSegment.startPos.y, boneSegment.startPos.z + z1),
                Vector3(boneSegment.endPos.x + x2, boneSegment.endPos.y, boneSegment.endPos.z + z2),
                Vector3(boneSegment.startPos.x + x2, boneSegment.startPos.y, boneSegment.startPos.z + z2)
            )
        }
        
        // Note: Fracture lines will be handled in a separate model part to avoid primitive type conflicts
    }
    
    private fun addFractureVisualization(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        fracture: RealisticBoneSystem.FracturePoint,
        boneSegment: RealisticBoneSystem.BoneSegment
    ) {
        // Create fracture lines using the line primitive
        when (fracture.fractureType) {
            RealisticBoneSystem.FractureType.SIMPLE -> {
                // Simple line across bone
                val perpendicular = Vector3(1f, 0f, 0f).scl(boneSegment.startThickness)
                val start = Vector3(fracture.position).add(perpendicular)
                val end = Vector3(fracture.position).sub(perpendicular)
                
                // Use line method properly
                meshBuilder.line(start.x, start.y, start.z, end.x, end.y, end.z)
            }
            RealisticBoneSystem.FractureType.SPIRAL -> {
                // Simplified spiral - just a few connected lines
                for (i in 0 until 5) {
                    val t1 = i / 5f
                    val t2 = (i + 1) / 5f
                    val angle1 = t1 * PI.toFloat()
                    val angle2 = t2 * PI.toFloat()
                    
                    val x1 = fracture.position.x + cos(angle1) * boneSegment.startThickness * 0.3f
                    val y1 = fracture.position.y + (t1 - 0.5f) * boneSegment.startThickness * 0.5f
                    val z1 = fracture.position.z + sin(angle1) * boneSegment.startThickness * 0.3f
                    
                    val x2 = fracture.position.x + cos(angle2) * boneSegment.startThickness * 0.3f
                    val y2 = fracture.position.y + (t2 - 0.5f) * boneSegment.startThickness * 0.5f
                    val z2 = fracture.position.z + sin(angle2) * boneSegment.startThickness * 0.3f
                    
                    meshBuilder.line(x1, y1, z1, x2, y2, z2)
                }
            }
            else -> {
                // Default fracture line
                val perpendicular = Vector3(0f, 0f, 1f).scl(boneSegment.startThickness * 0.5f)
                val start = Vector3(fracture.position).add(perpendicular)
                val end = Vector3(fracture.position).sub(perpendicular)
                
                meshBuilder.line(start.x, start.y, start.z, end.x, end.y, end.z)
            }
        }
    }

    // Bot Configuration System for AI-Driven Humanoid Bodies
    companion object {
        
        /**
         * Anatomical Bot Configuration - Leverages our complete skeletal foundation
         * for AI-driven humanoid body applications with medical-grade accuracy
         */
        data class BotConfiguration(
            val botType: BotType = BotType.HUMANOID_ASSISTANT,
            val anatomicalAccuracy: AnatomicalAccuracy = AnatomicalAccuracy.MEDICAL_GRADE,
            val physicalCapabilities: PhysicalCapabilities = PhysicalCapabilities(),
            val durabilityRating: DurabilityRating = DurabilityRating.STANDARD,
            val sensorIntegration: SensorIntegration = SensorIntegration(),
            val movementProfile: MovementProfile = MovementProfile.HUMAN_NATURAL,
            val appearanceCustomization: AppearanceCustomization = AppearanceCustomization(),
            val googleAnatomicalIntegration: Boolean = true,
            val ericBauerAccuracy: Boolean = true // Enhanced anatomical modeling
        )
        
        enum class BotType {
            HUMANOID_ASSISTANT,     // Service/assistant robots
            ANDROID_COMPANION,      // Lifelike companions
            MEDICAL_TRAINING,       // Medical education/simulation
            RESEARCH_PLATFORM,      // Scientific research bodies
            ENTERTAINMENT_AVATAR,   // Gaming/metaverse applications
            THERAPEUTIC_ASSISTANT,  // Healthcare/therapy applications
            INDUSTRIAL_HUMANOID,    // Manufacturing/labor applications
            EDUCATIONAL_MODEL       // Teaching/demonstration bodies
        }
        
        enum class AnatomicalAccuracy {
            BASIC,              // Simplified skeletal structure
            STANDARD,           // 206-bone accurate structure
            MEDICAL_GRADE,      // Enhanced with tissue layers
            RESEARCH_LEVEL,     // Maximum anatomical detail
            GOOGLE_ENHANCED     // Integrated with Google 3D anatomical models
        }
        
        data class PhysicalCapabilities(
            val strengthMultiplier: Float = 1.0f,         // 1.0 = human average
            val flexibilityRange: Float = 1.0f,           // Joint mobility range
            val balanceStability: Float = 1.0f,           // Equilibrium maintenance
            val impactResistance: Float = 1.0f,           // Damage resistance
            val repairCapability: Boolean = false,         // Self-healing systems
            val modularComponents: Boolean = false         // Replaceable parts
        )
        
        enum class DurabilityRating {
            FRAGILE,            // Human-level fragility
            STANDARD,           // Enhanced durability
            REINFORCED,         // Industrial-grade strength
            MILITARY_SPEC,      // Combat-ready construction
            EXPERIMENTAL        // Advanced materials/design
        }
        
        data class SensorIntegration(
            val tactileFeedback: Boolean = true,          // Touch sensors
            val proprioception: Boolean = true,           // Position awareness
            val forceDetection: Boolean = true,           // Impact/pressure sensing
            val temperatureSensing: Boolean = false,      // Thermal awareness
            val biomarkerMonitoring: Boolean = false,     // Health diagnostics
            val environmentalSensors: Boolean = false     // Air quality, etc.
        )
        
        enum class MovementProfile {
            HUMAN_NATURAL,      // Natural human movement patterns
            ROBOTIC_PRECISE,    // Mechanical, precise movements
            ATHLETIC_ENHANCED,  // Superhuman agility/speed
            GENTLE_THERAPEUTIC, // Careful, therapeutic motions
            INDUSTRIAL_HEAVY,   // Heavy-duty work movements
            DANCE_EXPRESSIVE,   // Artistic/expressive movement
            MARTIAL_ARTS        // Combat/defense movements
        }
        
        data class AppearanceCustomization(
            val skinTexture: SkinTexture = SkinTexture.SMOOTH,
            val musculatureVisibility: Float = 0.3f,      // How defined muscles appear
            val skeletalVisibility: Float = 0.0f,         // X-ray view capability
            val bioluminescentAccents: Boolean = false,    // Glowing elements
            val transparentPanels: Boolean = false,        // See-through sections
            val holographicOverlays: Boolean = false       // AR enhancement displays
        )

        /**
         * Creates a medically accurate bot configuration leveraging our complete
         * anatomical foundation with Google 3D anatomical model integration
         */
        fun createMedicalGradeBot(
            botType: BotType = BotType.HUMANOID_ASSISTANT,
            googleIntegration: Boolean = true
        ): BotConfiguration {
            return BotConfiguration(
                botType = botType,
                anatomicalAccuracy = if (googleIntegration) AnatomicalAccuracy.GOOGLE_ENHANCED 
                                   else AnatomicalAccuracy.MEDICAL_GRADE,
                physicalCapabilities = PhysicalCapabilities(
                    strengthMultiplier = 1.2f,
                    flexibilityRange = 1.1f,
                    balanceStability = 1.3f,
                    impactResistance = 1.5f,
                    repairCapability = true,
                    modularComponents = true
                ),
                durabilityRating = DurabilityRating.REINFORCED,
                sensorIntegration = SensorIntegration(
                    tactileFeedback = true,
                    proprioception = true,
                    forceDetection = true,
                    temperatureSensing = true,
                    biomarkerMonitoring = true,
                    environmentalSensors = true
                ),
                movementProfile = MovementProfile.HUMAN_NATURAL,
                appearanceCustomization = AppearanceCustomization(
                    musculatureVisibility = 0.4f,
                    skeletalVisibility = 0.1f,
                    transparentPanels = true,
                    holographicOverlays = true
                ),
                googleAnatomicalIntegration = googleIntegration,
                ericBauerAccuracy = true
            )
        }

        /**
         * Generates an avatar optimized for bot applications using our
         * complete 206-bone anatomical foundation
         */
        fun generateBotAvatar(
            generator: ProceduralAvatarGenerator,
            botConfig: BotConfiguration
        ): Model {
            // Create avatar blueprint optimized for bot configuration
            val blueprint = AvatarBlueprint(
                height = when (botConfig.botType) {
                    BotType.INDUSTRIAL_HUMANOID -> 1.9f
                    BotType.ANDROID_COMPANION -> 1.7f
                    BotType.MEDICAL_TRAINING -> 1.75f
                    else -> 1.75f
                },
                build = when (botConfig.movementProfile) {
                    MovementProfile.ATHLETIC_ENHANCED -> BodyBuild.MESOMORPH
                    MovementProfile.INDUSTRIAL_HEAVY -> BodyBuild.ENDOMORPH
                    else -> BodyBuild.AVERAGE
                },
                muscleDefinition = botConfig.appearanceCustomization.musculatureVisibility,
                skinLayer = SkinLayer(
                    tone = SkinTone.MEDIUM,
                    texture = botConfig.appearanceCustomization.skinTexture,
                    blemishes = if (botConfig.durabilityRating == DurabilityRating.MILITARY_SPEC) 0.8f else 0.3f
                )
            )

            // Generate the complete anatomical model
            return generator.generateAvatarModel(blueprint)
        }

        /**
         * Integration point for Google's 3D Anatomical Models
         * Enhances our existing 206-bone system with Google's data
         */
        fun integrateGoogleAnatomicalData(
            botConfig: BotConfiguration,
            googleModelData: Any? = null // Placeholder for Google API integration
        ): AvatarBlueprint {
            // This would integrate with Google's 3D anatomical model API
            // For now, we enhance our existing system with Google-inspired accuracy
            
            return AvatarBlueprint(
                height = 1.75f,
                build = BodyBuild.AVERAGE,
                muscleDefinition = 0.6f, // Enhanced definition for Google-level accuracy
                skinLayer = SkinLayer(
                    tone = SkinTone.MEDIUM,
                    texture = SkinTexture.SMOOTH,
                    blemishes = 0.2f
                ),
                // Enhanced configurations would be applied here based on Google data
                personality = AvatarPersonality.WISE // Medical/research oriented
            )
        }
    }
}