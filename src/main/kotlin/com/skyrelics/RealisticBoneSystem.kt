package com.skyrelics

import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.Matrix4
import kotlin.math.*

/**
 * Realistic Bone System
 * 
 * Creates anatomically accurate bones with:
 * - Proper bone density variations
 * - Cortical and cancellous bone layers
 * - Realistic fracture points
 * - Age-related bone changes
 * - Impact damage modeling
 */
class RealisticBoneSystem {
    
    data class BoneSegment(
        val name: String,
        val startPos: Vector3,
        val endPos: Vector3,
        val startThickness: Float,
        val endThickness: Float,
        val boneType: BoneType,
        val density: Float = 1.0f,        // 0.5 = osteoporotic, 1.0 = normal, 1.2 = very dense
        val age: Int = 25,                // Affects brittleness
        val previousInjuries: MutableList<FracturePoint> = mutableListOf()
    )
    
    enum class BoneType {
        LONG_BONE,      // Femur, tibia, humerus - hollow with marrow
        FLAT_BONE,      // Skull, ribs - thin but strong
        SHORT_BONE,     // Wrist, ankle - compact and dense
        IRREGULAR_BONE, // Vertebrae - complex shape
        SESAMOID_BONE   // Kneecap - embedded in tendons
    }
    
    data class FracturePoint(
        val position: Vector3,
        val severity: Float,           // 0.1 = hairline, 1.0 = complete break
        val age: Float = 0f,          // How long ago it healed
        val fractureType: FractureType = FractureType.SIMPLE
    )
    
    enum class FractureType {
        SIMPLE,         // Clean break
        COMPOUND,       // Bone through skin
        COMMINUTED,     // Shattered into pieces
        GREENSTICK,     // Partial break (children)
        SPIRAL,         // Twisted break
        STRESS          // Hairline from repetitive force
    }
    
    data class BoneLayer(
        val name: String,
        val thickness: Float,
        val density: Float,
        val color: Color,
        val breakThreshold: Float     // Force required to break this layer
    )
    
    // Create realistic bone structure with multiple layers
    fun createRealisticBone(segment: BoneSegment): Model {
        val modelBuilder = ModelBuilder()
        modelBuilder.begin()
        
        // Layer 1: Periosteum (outer membrane) - very thin
        val periosteumLayer = BoneLayer(
            "Periosteum", 
            0.002f, 
            0.3f, 
            Color(0.9f, 0.8f, 0.7f, 0.8f),
            0.1f
        )
        
        // Layer 2: Cortical bone (hard outer shell)
        val corticalThickness = when (segment.boneType) {
            BoneType.LONG_BONE -> 0.008f
            BoneType.FLAT_BONE -> 0.003f
            BoneType.SHORT_BONE -> 0.012f
            BoneType.IRREGULAR_BONE -> 0.006f
            BoneType.SESAMOID_BONE -> 0.004f
        }
        
        val corticalLayer = BoneLayer(
            "Cortical",
            corticalThickness * segment.density,
            segment.density,
            Color(0.95f, 0.93f, 0.85f, 1.0f), // Bone white/yellow
            1.0f * segment.density
        )
        
        // Layer 3: Cancellous bone (spongy interior) - only for long bones
        val cancellousLayer = if (segment.boneType == BoneType.LONG_BONE) {
            BoneLayer(
                "Cancellous",
                segment.startThickness * 0.3f,
                segment.density * 0.6f,
                Color(0.8f, 0.7f, 0.6f, 0.9f), // More porous looking
                0.4f * segment.density
            )
        } else null
        
        // Create bone geometry with proper layering
        createBoneGeometry(modelBuilder, segment, periosteumLayer, corticalLayer, cancellousLayer)
        
        // Note: Fracture lines are rendered separately to avoid primitive mixing
        
        // Add age-related changes
        if (segment.age > 50) {
            addAgeRelatedChanges(modelBuilder, segment)
        }
        
        return modelBuilder.end()
    }
    
    // Create separate model for fracture lines (GL_LINES primitive)
    fun createFractureLineModel(segment: BoneSegment): Model? {
        if (segment.previousInjuries.isEmpty()) return null
        
        val modelBuilder = ModelBuilder()
        modelBuilder.begin()
        
        addFractureScars(modelBuilder, segment)
        
        return modelBuilder.end()
    }
    
    private fun createBoneGeometry(
        modelBuilder: ModelBuilder,
        segment: BoneSegment,
        periosteum: BoneLayer,
        cortical: BoneLayer,
        cancellous: BoneLayer?
    ) {
        // Outer shell (cortical bone)
        val corticalMaterial = Material(
            ColorAttribute.createDiffuse(cortical.color),
            FloatAttribute.createShininess(16f)
        )
        
        val corticalPart = modelBuilder.part(
            "cortical_${segment.name}",
            GL20.GL_TRIANGLES,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
            corticalMaterial
        )
        
        createBoneShaft(corticalPart, segment, cortical.thickness)
        
        // Inner spongy bone (if long bone)
        if (cancellous != null && segment.boneType == BoneType.LONG_BONE) {
            val cancellouseMaterial = Material(
                ColorAttribute.createDiffuse(cancellous.color),
                FloatAttribute.createAlphaTest(0.8f)
            )
            
            val cancellousePart = modelBuilder.part(
                "cancellous_${segment.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                cancellouseMaterial
            )
            
            createSpongeBone(cancellousePart, segment, cancellous.thickness)
        }
        
        // Bone ends (epiphysis) - wider and more detailed
        createBoneEnds(modelBuilder, segment, cortical)
    }
    
    private fun createBoneShaft(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        segment: BoneSegment,
        thickness: Float
    ) {
        val direction = Vector3(segment.endPos).sub(segment.startPos)
        val length = direction.len()
        val segments = 16 // More detailed than simple cylinders
        
        // Create bone with proper curvature and thickness variation
        for (i in 0 until segments) {
            val t1 = i.toFloat() / segments
            val t2 = (i + 1).toFloat() / segments
            
            // Calculate position along bone
            val pos1 = Vector3(segment.startPos).lerp(segment.endPos, t1)
            val pos2 = Vector3(segment.startPos).lerp(segment.endPos, t2)
            
            // Thickness varies along bone length (thinner in middle for long bones)
            val radius1 = lerp(segment.startThickness, segment.endThickness, t1) + thickness
            val radius2 = lerp(segment.startThickness, segment.endThickness, t2) + thickness
            
            // Add natural bone curvature
            if (segment.boneType == BoneType.LONG_BONE) {
                val curve = sin(t1 * PI.toFloat()) * 0.05f
                pos1.add(curve, 0f, 0f)
                pos2.add(sin(t2 * PI.toFloat()) * 0.05f, 0f, 0f)
            }
            
            // Create ring segments
            for (j in 0 until 12) {
                val angle1 = j * 2f * PI.toFloat() / 12f
                val angle2 = (j + 1) * 2f * PI.toFloat() / 12f
                
                val x1_1 = pos1.x + cos(angle1) * radius1
                val z1_1 = pos1.z + sin(angle1) * radius1
                val x1_2 = pos1.x + cos(angle2) * radius1
                val z1_2 = pos1.z + sin(angle2) * radius1
                
                val x2_1 = pos2.x + cos(angle1) * radius2
                val z2_1 = pos2.z + sin(angle1) * radius2
                val x2_2 = pos2.x + cos(angle2) * radius2
                val z2_2 = pos2.z + sin(angle2) * radius2
                
                // Create quads as two triangles
                meshBuilder.triangle(
                    Vector3(x1_1, pos1.y, z1_1),
                    Vector3(x2_1, pos2.y, z2_1),
                    Vector3(x2_2, pos2.y, z2_2)
                )
                
                meshBuilder.triangle(
                    Vector3(x1_1, pos1.y, z1_1),
                    Vector3(x2_2, pos2.y, z2_2),
                    Vector3(x1_2, pos1.y, z1_2)
                )
            }
        }
    }
    
    private fun createSpongeBone(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        segment: BoneSegment,
        thickness: Float
    ) {
        // Create spongy interior with trabecular structure using tiny cylinders
        val trabeculae = 20 // Number of internal support struts
        
        for (i in 0 until trabeculae) {
            val t = kotlin.random.Random.nextFloat()
            val pos = Vector3(segment.startPos).lerp(segment.endPos, t)
            
            // Create tiny cylindrical trabeculae (bone struts) using triangles
            val angle = kotlin.random.Random.nextFloat() * 2f * PI.toFloat()
            val radius = thickness * 0.3f
            val strutThickness = thickness * 0.02f // Very thin struts
            
            val beam1 = Vector3(pos).add(cos(angle) * radius, 0f, sin(angle) * radius)
            val beam2 = Vector3(pos).add(-cos(angle) * radius, 0f, -sin(angle) * radius)
            
            // Create a tiny cylinder between beam1 and beam2
            createTinyBeam(meshBuilder, beam1, beam2, strutThickness)
        }
    }
    
    private fun createTinyBeam(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        start: Vector3,
        end: Vector3,
        thickness: Float
    ) {
        // Create a simple rectangular beam using triangles
        val direction = Vector3(end).sub(start).nor()
        val perpendicular = Vector3(direction).rotate(Vector3.Y, 90f).nor().scl(thickness)
        
        val v1 = Vector3(start).add(perpendicular)
        val v2 = Vector3(start).sub(perpendicular)
        val v3 = Vector3(end).add(perpendicular)
        val v4 = Vector3(end).sub(perpendicular)
        
        // Create rectangular beam with triangles
        val normal = Vector3(direction).crs(perpendicular).nor()
        
        // Top face
        meshBuilder.triangle(v1, v3, v2)
        meshBuilder.triangle(v2, v3, v4)
    }
    
    private fun createBoneEnds(
        modelBuilder: ModelBuilder,
        segment: BoneSegment,
        cortical: BoneLayer
    ) {
        // Create epiphysis (bone ends) - wider areas where muscles attach
        if (segment.boneType == BoneType.LONG_BONE) {
            val endMaterial = Material(
                ColorAttribute.createDiffuse(cortical.color),
                FloatAttribute.createShininess(8f)
            )
            
            // Start end (proximal)
            val startEndPart = modelBuilder.part(
                "start_end_${segment.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                endMaterial
            )
            
            createEpiphysis(startEndPart, segment.startPos, segment.startThickness * 1.3f)
            
            // End end (distal) 
            val endEndPart = modelBuilder.part(
                "end_end_${segment.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                endMaterial
            )
            
            createEpiphysis(endEndPart, segment.endPos, segment.endThickness * 1.3f)
        }
    }
    
    private fun createEpiphysis(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        center: Vector3,
        radius: Float
    ) {
        // Create bulbous bone end with attachment points
        val segments = 12
        for (i in 0 until segments) {
            for (j in 0 until segments) {
                val theta1 = i * PI.toFloat() / segments
                val theta2 = (i + 1) * PI.toFloat() / segments
                val phi1 = j * 2f * PI.toFloat() / segments
                val phi2 = (j + 1) * 2f * PI.toFloat() / segments
                
                val p1 = getSpherePoint(center, radius, theta1, phi1)
                val p2 = getSpherePoint(center, radius, theta1, phi2)
                val p3 = getSpherePoint(center, radius, theta2, phi1)
                
                meshBuilder.triangle(p1, p2, p3)
            }
        }
    }
    
    private fun addFractureScars(
        modelBuilder: ModelBuilder,
        segment: BoneSegment
    ) {
        // Add visible fracture scars as thin triangular geometry (not lines)
        val fractureMaterial = Material(
            ColorAttribute.createDiffuse(Color.DARK_GRAY),
            ColorAttribute.createEmissive(Color(0.3f, 0.1f, 0.1f, 1f))
        )
        
        segment.previousInjuries.forEach { fracture ->
            val fracturePart = modelBuilder.part(
                "fracture_scar_${segment.name}_${kotlin.random.Random.nextInt()}",
                GL20.GL_TRIANGLES,  // Use triangles, not lines!
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                fractureMaterial
            )
            
            // Create thin triangular scar tissue instead of lines
            createFractureScar(fracturePart, fracture, segment)
        }
    }
    
    private fun createFractureScar(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        fracture: FracturePoint,
        segment: BoneSegment
    ) {
        // Create thin triangular scar tissue using proper vertex API
        val direction = Vector3(segment.endPos).sub(segment.startPos).nor()
        val perpendicular = Vector3(direction).rotate(Vector3.Y, 90f).nor().scl(segment.startThickness)
        val up = Vector3(direction).crs(perpendicular).nor()
        
        val scarThickness = 0.001f * fracture.severity // Very thin scar
        val scarWidth = segment.startThickness * 0.8f
        
        // Create vertices for a thin triangular scar band
        val center = Vector3(fracture.position)
        val left = Vector3(center).add(Vector3(perpendicular).scl(-scarWidth))
        val right = Vector3(center).add(Vector3(perpendicular).scl(scarWidth))
        val top = Vector3(center).add(Vector3(up).scl(scarThickness))
        val bottom = Vector3(center).add(Vector3(up).scl(-scarThickness))
        
        // Calculate normal (pointing outward)
        val normal = Vector3(up).nor()
        
        // Create triangular scar using proper LibGDX API
        meshBuilder.setColor(Color.DARK_GRAY)
        
        // Create a thin rectangular scar using rect()
        val transform = Matrix4().setToTranslation(center)
        meshBuilder.rect(
            left, bottom, right, top, normal
        )
    }
    

    

    

    
    private fun addAgeRelatedChanges(
        modelBuilder: ModelBuilder,
        segment: BoneSegment
    ) {
        // Add osteoporosis effects, bone spurs, etc.
        if (segment.age > 60) {
            // Bone spurs (osteophytes)
            val spurMaterial = Material(ColorAttribute.createDiffuse(Color(0.9f, 0.85f, 0.7f, 1f)))
            val spurPart = modelBuilder.part(
                "bone_spurs_${segment.name}",
                GL20.GL_TRIANGLES,
                (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
                spurMaterial
            )
            
            // Add 2-4 random bone spurs
            val spurCount = 2 + kotlin.random.Random.nextInt(3)
            for (i in 0 until spurCount) {
                val spurPos = Vector3(segment.startPos).lerp(segment.endPos, kotlin.random.Random.nextFloat())
                createBoneSpur(spurPart, spurPos, segment.startThickness * 0.1f)
            }
        }
    }
    
    private fun createBoneSpur(
        meshBuilder: com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder,
        position: Vector3,
        size: Float
    ) {
        // Create small spiky protrusion
        val tipPos = Vector3(position).add(
            kotlin.random.Random.nextFloat() - 0.5f,
            size,
            kotlin.random.Random.nextFloat() - 0.5f
        )
        
        val baseRadius = size * 0.5f
        val segments = 6
        
        for (i in 0 until segments) {
            val angle1 = i * 2f * PI.toFloat() / segments
            val angle2 = (i + 1) * 2f * PI.toFloat() / segments
            
            val p1 = Vector3(position).add(cos(angle1) * baseRadius, 0f, sin(angle1) * baseRadius)
            val p2 = Vector3(position).add(cos(angle2) * baseRadius, 0f, sin(angle2) * baseRadius)
            
            meshBuilder.triangle(p1, p2, tipPos)
        }
    }
    
    private fun getSpherePoint(center: Vector3, radius: Float, theta: Float, phi: Float): Vector3 {
        val x = center.x + radius * sin(theta) * cos(phi)
        val y = center.y + radius * cos(theta)
        val z = center.z + radius * sin(theta) * sin(phi)
        return Vector3(x, y, z)
    }
    
    private fun lerp(start: Float, end: Float, t: Float): Float {
        return start + (end - start) * t
    }
}