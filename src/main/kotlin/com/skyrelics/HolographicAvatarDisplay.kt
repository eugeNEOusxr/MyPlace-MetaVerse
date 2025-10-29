package com.skyrelics

import com.badlogic.gdx.graphics.*
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.graphics.g3d.model.Node
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.utils.Array
import kotlin.math.*

/**
 * Holographic Avatar Display System
 * 
 * Creates golden hexagonal platforms with holographic avatar previews
 * Features Dragon Ball inspired characters with customizable faces
 */
class HolographicAvatarDisplay {
    
    // Platform and hologram models
    private lateinit var hexagonPlatform: Model
    private lateinit var hologramEffect: Model
    
    // Avatar templates inspired by iconic characters
    data class AvatarTemplate(
        val name: String,
        val baseType: String, // "saiyan_warrior", "saiyan_prince", "young_saiyan"
        val hairStyle: String,
        val faceVariant: Int,
        val primaryColor: Color,
        val secondaryColor: Color,
        val aura: Color
    )
    
    // Predefined avatar templates
    private val avatarTemplates = listOf(
        // Goku-inspired variants
        AvatarTemplate("Warrior Spirit", "saiyan_warrior", "spiky_base", 1, Color.ORANGE, Color.BLUE, Color.CYAN),
        AvatarTemplate("Earth Guardian", "saiyan_warrior", "spiky_base", 2, Color.ORANGE, Color.BLUE, Color.YELLOW),
        AvatarTemplate("Pure Heart", "saiyan_warrior", "spiky_base", 3, Color.ORANGE, Color.BLUE, Color.WHITE),
        AvatarTemplate("Ultra Warrior", "saiyan_warrior", "spiky_ultra", 1, Color.LIGHT_GRAY, Color.WHITE, Color.CYAN),
        
        // Vegeta-inspired variants  
        AvatarTemplate("Royal Pride", "saiyan_prince", "flame_upward", 1, Color.NAVY, Color.WHITE, Color.YELLOW),
        AvatarTemplate("Prince Elite", "saiyan_prince", "flame_upward", 2, Color.NAVY, Color.WHITE, Color.PURPLE),
        AvatarTemplate("Majin Force", "saiyan_prince", "flame_upward", 3, Color.BLACK, Color.YELLOW, Color.RED),
        AvatarTemplate("Blue Evolution", "saiyan_prince", "flame_blue", 1, Color.BLUE, Color.WHITE, Color.CYAN),
        
        // Gohan-inspired variants
        AvatarTemplate("Scholar Fighter", "young_saiyan", "neat_spiky", 1, Color.BLACK, Color.PURPLE, Color.WHITE),
        AvatarTemplate("Hidden Power", "young_saiyan", "neat_spiky", 2, Color.BLACK, Color.PURPLE, Color.YELLOW),
        AvatarTemplate("Ultimate Form", "young_saiyan", "mystic_calm", 1, Color.BLACK, Color.WHITE, Color.LIGHT_GRAY),
        AvatarTemplate("Beast Mode", "young_saiyan", "wild_silver", 1, Color.LIGHT_GRAY, Color.BLACK, Color.RED),
        
        // Custom face variants
        AvatarTemplate("Determined Hero", "saiyan_warrior", "spiky_base", 4, Color.BROWN, Color.ORANGE, Color.GOLD),
        AvatarTemplate("Calm Strategist", "young_saiyan", "neat_spiky", 3, Color.GREEN, Color.WHITE, Color.GREEN),
        AvatarTemplate("Fierce Protector", "saiyan_prince", "flame_upward", 4, Color.RED, Color.BLACK, Color.ORANGE),
    )
    
    // Display instances
    data class HologramDisplay(
        val platform: ModelInstance,
        val hologram: ModelInstance,
        val template: AvatarTemplate,
        val position: Vector3,
        var isSelected: Boolean = false,
        var animationTime: Float = 0f
    )
    
    private val displays = Array<HologramDisplay>()
    private var selectedIndex = 0
    
    fun initialize() {
        createPlatformModels()
        createHologramDisplays()
    }
    
    private fun createPlatformModels() {
        val modelBuilder = ModelBuilder()
        
        // Create golden hexagonal platform
        modelBuilder.begin()
        
        // Hexagon base (6 triangular faces)
        val hexRadius = 2.0f
        val hexHeight = 0.3f
        
        val meshPartBuilder = modelBuilder.part(
            "hexagon_platform", 
            GL20.GL_TRIANGLES,
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong(),
            Material(ColorAttribute.createDiffuse(Color.GOLD))
        )
        
        // Create hexagon vertices
        val vertices = Array<Vector3>()
        val center = Vector3(0f, 0f, 0f)
        vertices.add(center)
        
        for (i in 0..6) {
            val angle = i * PI.toFloat() / 3f
            val x = cos(angle) * hexRadius
            val z = sin(angle) * hexRadius
            vertices.add(Vector3(x, 0f, z))
            vertices.add(Vector3(x, hexHeight, z))
        }
        
        // Create hexagon faces with golden material
        for (i in 1 until 7) {
            val next = if (i == 6) 1 else i + 1
            
            // Top face triangles
            meshPartBuilder.triangle(
                Vector3(0f, hexHeight, 0f),
                Vector3(vertices[next * 2 - 1].x, hexHeight, vertices[next * 2 - 1].z),
                Vector3(vertices[i * 2 - 1].x, hexHeight, vertices[i * 2 - 1].z)
            )
            
            // Side faces (quads as 2 triangles)
            val v1 = Vector3(vertices[i * 2 - 1].x, 0f, vertices[i * 2 - 1].z)
            val v2 = Vector3(vertices[i * 2 - 1].x, hexHeight, vertices[i * 2 - 1].z)
            val v3 = Vector3(vertices[next * 2 - 1].x, hexHeight, vertices[next * 2 - 1].z)
            val v4 = Vector3(vertices[next * 2 - 1].x, 0f, vertices[next * 2 - 1].z)
            
            // First triangle
            meshPartBuilder.triangle(v1, v2, v3)
            // Second triangle  
            meshPartBuilder.triangle(v1, v3, v4)
        }
        
        hexagonPlatform = modelBuilder.end()
        
        // Create hologram effect using procedural avatar generator
        val avatarGenerator = ProceduralAvatarGenerator()
        
        // Create a sample blueprint for hologram preview
        val hologramBlueprint = ProceduralAvatarGenerator.AvatarBlueprint(
            height = 1.8f,
            build = ProceduralAvatarGenerator.BodyBuild.MESOMORPH,
            muscleDefinition = 0.7f,
            adiposeTissue = ProceduralAvatarGenerator.AdiposeTissue(bodyFatPercentage = 12f),
            skinLayer = ProceduralAvatarGenerator.SkinLayer(ProceduralAvatarGenerator.SkinTone.MEDIUM),
            hairStyle = ProceduralAvatarGenerator.HairStyle.SHORT_SPIKY,
            faceStructure = ProceduralAvatarGenerator.FaceStructure.ANGULAR
        )
        
        hologramEffect = avatarGenerator.generateAvatarModel(hologramBlueprint)
    }
    

    
    private fun createHologramDisplays() {
        displays.clear()
        
        // Arrange platforms in a circular pattern
        val radius = 8f
        val count = avatarTemplates.size
        val avatarGenerator = ProceduralAvatarGenerator()
        
        for (i in avatarTemplates.indices) {
            val angle = i * 2f * PI.toFloat() / count
            val x = cos(angle) * radius
            val z = sin(angle) * radius
            val position = Vector3(x, 0f, z)
            
            // Create platform instance
            val platformInstance = ModelInstance(hexagonPlatform)
            platformInstance.transform.setToTranslation(position)
            
            // Generate unique procedural avatar for each template
            val template = avatarTemplates[i]
            val avatarBlueprint = createBlueprintFromTemplate(template)
            val avatarModel = avatarGenerator.generateAvatarModel(avatarBlueprint)
            
            // Create hologram instance with generated avatar
            val hologramInstance = ModelInstance(avatarModel)
            val hologramPos = Vector3(position)
            hologramPos.y += 0.5f
            hologramInstance.transform.setToTranslation(hologramPos)
            
            // Make it semi-transparent and glowing for holographic effect
            hologramInstance.materials.forEach { material ->
                material.set(FloatAttribute.createAlphaTest(0.7f))
                material.set(ColorAttribute.createEmissive(template.aura))
            }
            
            val display = HologramDisplay(
                platform = platformInstance,
                hologram = hologramInstance,
                template = template,
                position = position,
                isSelected = i == selectedIndex
            )
            
            displays.add(display)
        }
    }
    
    private fun createBlueprintFromTemplate(template: AvatarTemplate): ProceduralAvatarGenerator.AvatarBlueprint {
        // Convert avatar template to procedural blueprint
        val build = when (template.baseType) {
            "saiyan_warrior" -> ProceduralAvatarGenerator.BodyBuild.MESOMORPH
            "saiyan_prince" -> ProceduralAvatarGenerator.BodyBuild.ECTOMORPH  
            "young_saiyan" -> ProceduralAvatarGenerator.BodyBuild.AVERAGE
            else -> ProceduralAvatarGenerator.BodyBuild.AVERAGE
        }
        
        val hairStyle = when (template.hairStyle) {
            "spiky_base" -> ProceduralAvatarGenerator.HairStyle.SHORT_SPIKY
            "spiky_ultra" -> ProceduralAvatarGenerator.HairStyle.WILD_SPIKY
            "flame_upward" -> ProceduralAvatarGenerator.HairStyle.FLAME_UPWARD
            "flame_blue" -> ProceduralAvatarGenerator.HairStyle.WILD_SPIKY
            "neat_spiky" -> ProceduralAvatarGenerator.HairStyle.SHORT_NEAT
            "mystic_calm" -> ProceduralAvatarGenerator.HairStyle.MEDIUM_WAVY
            "wild_silver" -> ProceduralAvatarGenerator.HairStyle.WILD_SPIKY
            else -> ProceduralAvatarGenerator.HairStyle.SHORT_SPIKY
        }
        
        val skinTone = when (template.faceVariant) {
            1 -> ProceduralAvatarGenerator.SkinTone.LIGHT
            2 -> ProceduralAvatarGenerator.SkinTone.MEDIUM
            3 -> ProceduralAvatarGenerator.SkinTone.MEDIUM_DARK
            4 -> ProceduralAvatarGenerator.SkinTone.DARK
            else -> ProceduralAvatarGenerator.SkinTone.MEDIUM
        }
        
        val muscleDefinition = when (template.baseType) {
            "saiyan_warrior" -> 0.8f  // Very muscular
            "saiyan_prince" -> 0.7f   // Athletic
            "young_saiyan" -> 0.6f    // Lean but strong
            else -> 0.5f
        }
        
        return ProceduralAvatarGenerator.AvatarBlueprint(
            height = 1.75f + (kotlin.random.Random.nextFloat() - 0.5f) * 0.2f, // Slight height variation
            build = build,
            muscleDefinition = muscleDefinition,
            adiposeTissue = ProceduralAvatarGenerator.AdiposeTissue(
                bodyFatPercentage = 8f + kotlin.random.Random.nextFloat() * 4f // 8-12% for athletic builds
            ),
            skinLayer = ProceduralAvatarGenerator.SkinLayer(skinTone),
            hairStyle = hairStyle,
            faceStructure = ProceduralAvatarGenerator.FaceStructure.ANGULAR,
            personality = ProceduralAvatarGenerator.AvatarPersonality.CONFIDENT
        )
    }
    
    fun update(deltaTime: Float) {
        // Animate holograms
        for (display in displays) {
            display.animationTime += deltaTime
            
            // Rotating hologram effect
            val rotationY = display.animationTime * 30f // Slow rotation
            display.hologram.transform.setToTranslation(
                display.position.x, 
                display.position.y + 0.5f + sin(display.animationTime * 2f) * 0.2f, // Floating effect
                display.position.z
            )
            display.hologram.transform.rotate(Vector3.Y, rotationY)
            
            // Pulsing glow effect for selected avatar
            if (display.isSelected) {
                val glowIntensity = 0.8f + sin(display.animationTime * 4f) * 0.2f
                val material = display.hologram.materials.first()
                val baseColor = display.template.aura
                material.set(ColorAttribute.createEmissive(
                    Color(baseColor.r * glowIntensity, baseColor.g * glowIntensity, 
                          baseColor.b * glowIntensity, baseColor.a)
                ))
                
                // Platform glow
                val platformMaterial = display.platform.materials.first()
                platformMaterial.set(ColorAttribute.createEmissive(
                    Color(1f, 0.8f, 0f, glowIntensity * 0.3f) // Golden glow
                ))
            }
        }
    }
    
    fun render(modelBatch: ModelBatch) {
        for (display in displays) {
            modelBatch.render(display.platform)
            modelBatch.render(display.hologram)
        }
    }
    
    fun selectNext(): AvatarTemplate? {
        if (displays.size == 0) return null
        
        displays[selectedIndex].isSelected = false
        selectedIndex = (selectedIndex + 1) % displays.size
        displays[selectedIndex].isSelected = true
        
        return displays[selectedIndex].template
    }
    
    fun selectPrevious(): AvatarTemplate? {
        if (displays.size == 0) return null
        
        displays[selectedIndex].isSelected = false
        selectedIndex = if (selectedIndex == 0) displays.size - 1 else selectedIndex - 1
        displays[selectedIndex].isSelected = true
        
        return displays[selectedIndex].template
    }
    
    fun getSelectedTemplate(): AvatarTemplate? {
        return if (displays.size > selectedIndex) displays[selectedIndex].template else null
    }
    
    fun dispose() {
        hexagonPlatform.dispose()
        hologramEffect.dispose()
    }
}