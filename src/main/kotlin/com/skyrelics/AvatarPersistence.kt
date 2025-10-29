package com.skyrelics

import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.loader.G3dModelLoader
import com.badlogic.gdx.graphics.g3d.model.data.ModelData
import com.badlogic.gdx.utils.JsonWriter
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Avatar Persistence System - Save/Load avatars and track telemetry
 * Integrates with MMgene pipeline for avatar generation tracking
 */
class AvatarPersistenceSystem {
    
    private val gson = Gson()
    private val avatarDirectory = "avatars"
    private val telemetryDirectory = "telemetry"
    
    data class AvatarMetadata(
        val id: String,
        val name: String,
        val creationTime: String,
        val creationService: String,
        val sourcePhoto: String? = null,
        val modelFormat: String,
        val modelFilePath: String,
        val thumbnailPath: String? = null,
        val customization: AvatarInstance.Customization,
        val personalityType: String? = null,
        val aiDecisionPaths: List<String> = emptyList(),
        val telemetryData: Map<String, Any> = emptyMap()
    )
    
    data class TelemetryEvent(
        val timestamp: String,
        val eventType: String,
        val avatarId: String,
        val data: Map<String, Any>
    )
    
    init {
        // Create directories if they don't exist
        File(avatarDirectory).mkdirs()
        File(telemetryDirectory).mkdirs()
        File("$avatarDirectory/models").mkdirs()
        File("$avatarDirectory/thumbnails").mkdirs()
    }
    
    /**
     * Save avatar model and metadata
     */
    fun saveAvatar(avatar: AvatarInstance, model: Model): String {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val avatarId = avatar.id
        
        // Save 3D model in LibGDX G3D format (JSON-based)
        val modelPath = "$avatarDirectory/models/$avatarId.g3d"
        saveModelAsG3D(model, modelPath)
        
        // Create metadata
        val metadata = AvatarMetadata(
            id = avatarId,
            name = avatar.name,
            creationTime = timestamp,
            creationService = "MMgene", // Will be dynamic
            modelFormat = "g3d",
            modelFilePath = modelPath,
            customization = avatar.customization,
            personalityType = detectPersonalityType(avatar),
            telemetryData = collectCurrentTelemetry(avatar)
        )
        
        // Save metadata as JSON
        val metadataPath = "$avatarDirectory/$avatarId.json"
        File(metadataPath).writeText(gson.toJson(metadata))
        
        // Log creation event
        logTelemetryEvent("avatar_created", avatarId, mapOf(
            "creation_service" to "MMgene",
            "model_format" to "g3d",
            "personality_type" to (metadata.personalityType ?: "unknown")
        ))
        
        println("Avatar saved: $avatarId")
        println("Model: $modelPath")
        println("Metadata: $metadataPath")
        
        return avatarId
    }
    
    /**
     * Load avatar from disk
     */
    fun loadAvatar(avatarId: String): Pair<AvatarInstance, Model>? {
        return try {
            // Load metadata
            val metadataPath = "$avatarDirectory/$avatarId.json"
            val metadataJson = File(metadataPath).readText()
            val metadata = gson.fromJson(metadataJson, AvatarMetadata::class.java)
            
            // Load 3D model
            val model = loadModelFromG3D(metadata.modelFilePath)
            
            // Recreate avatar instance
            val avatar = AvatarInstance(
                model = model,
                id = metadata.id,
                name = metadata.name
            ).apply {
                customization = metadata.customization
            }
            
            // Log load event
            logTelemetryEvent("avatar_loaded", avatarId, mapOf(
                "load_time" to System.currentTimeMillis(),
                "personality_type" to (metadata.personalityType ?: "unknown")
            ))
            
            Pair(avatar, model)
        } catch (e: Exception) {
            println("Failed to load avatar $avatarId: ${e.message}")
            null
        }
    }
    
    /**
     * Save 3D model in LibGDX G3D format (JSON-based, human readable)
     */
    private fun saveModelAsG3D(model: Model, filePath: String) {
        try {
            // Get model data
            val modelData = model.meshes.firstOrNull()?.let { mesh ->
                // Convert LibGDX model to G3D format
                // This is a simplified version - real implementation would be more complex
                createModelDataFromMesh(mesh, model)
            }
            
            if (modelData != null) {
                // Save as G3D JSON format
                val jsonWriter = JsonWriter(File(filePath).writer())
                jsonWriter.setOutputType(JsonWriter.OutputType.json)
                
                // Write model data structure
                writeModelDataAsJson(jsonWriter, modelData)
                jsonWriter.close()
                
                println("Model saved as G3D: $filePath")
            } else {
                println("Failed to extract model data for saving")
            }
        } catch (e: Exception) {
            println("Failed to save model as G3D: ${e.message}")
        }
    }
    
    /**
     * Load model from G3D format
     */
    private fun loadModelFromG3D(filePath: String): Model {
        return try {
            val loader = G3dModelLoader(com.badlogic.gdx.utils.JsonReader())
            loader.loadModel(com.badlogic.gdx.Gdx.files.absolute(filePath))
        } catch (e: Exception) {
            println("Failed to load G3D model: ${e.message}")
            // Return placeholder model
            createPlaceholderModel()
        }
    }
    
    /**
     * Export avatar for MMgene pipeline integration
     */
    fun exportForMMgene(avatarId: String): JsonObject {
        val metadataPath = "$avatarDirectory/$avatarId.json"
        val metadata = gson.fromJson(File(metadataPath).readText(), AvatarMetadata::class.java)
        
        return JsonObject().apply {
            addProperty("avatar_id", metadata.id)
            addProperty("name", metadata.name)
            addProperty("creation_time", metadata.creationTime)
            addProperty("model_path", metadata.modelFilePath)
            addProperty("personality_type", metadata.personalityType)
            add("customization", gson.toJsonTree(metadata.customization))
            add("telemetry", gson.toJsonTree(metadata.telemetryData))
            add("decision_paths", gson.toJsonTree(metadata.aiDecisionPaths))
        }
    }
    
    /**
     * Import avatar from MMgene pipeline
     */
    fun importFromMMgene(mmgeneData: JsonObject): String? {
        return try {
            val avatarId = mmgeneData.get("avatar_id")?.asString ?: "mmgene_${System.currentTimeMillis()}"
            val name = mmgeneData.get("name")?.asString ?: "MMgene Avatar"
            val personalityType = mmgeneData.get("personality_type")?.asString
            val modelPath = mmgeneData.get("model_path")?.asString
            
            // Create metadata for imported avatar
            val metadata = AvatarMetadata(
                id = avatarId,
                name = name,
                creationTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                creationService = "MMgene_Pipeline",
                modelFormat = "mmgene_format",
                modelFilePath = modelPath ?: "",
                customization = AvatarInstance.Customization(),
                personalityType = personalityType,
                aiDecisionPaths = mmgeneData.get("decision_paths")?.asJsonArray?.map { it.asString } ?: emptyList()
            )
            
            // Save metadata
            val metadataPath = "$avatarDirectory/$avatarId.json"
            File(metadataPath).writeText(gson.toJson(metadata))
            
            // Log import event
            logTelemetryEvent("avatar_imported_from_mmgene", avatarId, mapOf(
                "personality_type" to (personalityType ?: "unknown"),
                "model_format" to "mmgene_format"
            ))
            
            avatarId
        } catch (e: Exception) {
            println("Failed to import from MMgene: ${e.message}")
            null
        }
    }
    
    /**
     * Log telemetry events for analytics
     */
    fun logTelemetryEvent(eventType: String, avatarId: String, data: Map<String, Any>) {
        val event = TelemetryEvent(
            timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
            eventType = eventType,
            avatarId = avatarId,
            data = data
        )
        
        // Save to daily telemetry file
        val date = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val telemetryFile = File("$telemetryDirectory/telemetry_$date.jsonl")
        
        // Append as JSON Lines format (one JSON object per line)
        telemetryFile.appendText(gson.toJson(event) + "\n")
        
        println("Telemetry logged: $eventType for $avatarId")
    }
    
    /**
     * Get all saved avatars
     */
    fun getAllAvatars(): List<AvatarMetadata> {
        return File(avatarDirectory).listFiles { file ->
            file.extension == "json" && !file.name.startsWith(".")
        }?.mapNotNull { file ->
            try {
                gson.fromJson(file.readText(), AvatarMetadata::class.java)
            } catch (e: Exception) {
                println("Failed to parse avatar metadata: ${file.name}")
                null
            }
        } ?: emptyList()
    }
    
    /**
     * Get telemetry data for analysis
     */
    fun getTelemetryData(fromDate: String? = null): List<TelemetryEvent> {
        val telemetryFiles = File(telemetryDirectory).listFiles { file ->
            file.extension == "jsonl" && (fromDate == null || file.name >= "telemetry_$fromDate.jsonl")
        } ?: return emptyList()
        
        return telemetryFiles.flatMap { file ->
            file.readLines().mapNotNull { line ->
                try {
                    gson.fromJson(line, TelemetryEvent::class.java)
                } catch (e: Exception) {
                    null
                }
            }
        }
    }
    
    // Helper methods
    private fun detectPersonalityType(avatar: AvatarInstance): String {
        // Analyze avatar's power selection and behavior to determine personality
        return when {
            avatar.showcasePowers.any { it.contains("Fire") } -> "Aggressive"
            avatar.showcasePowers.any { it.contains("Heal") } -> "Supportive"
            avatar.showcasePowers.any { it.contains("Shield") } -> "Defensive"
            avatar.showcasePowers.any { it.contains("Teleport") } -> "Strategic"
            else -> "Balanced"
        }
    }
    
    private fun collectCurrentTelemetry(avatar: AvatarInstance): Map<String, Any> {
        return mapOf(
            "social_level" to avatar.socialLevel,
            "experience" to avatar.experience,
            "powers_count" to avatar.showcasePowers.size,
            "animation_state" to avatar.currentAnimation
        )
    }
    
    private fun createModelDataFromMesh(mesh: com.badlogic.gdx.graphics.Mesh, model: Model): ModelData {
        // Simplified model data creation - would need full implementation
        return ModelData()
    }
    
    private fun writeModelDataAsJson(jsonWriter: JsonWriter, modelData: ModelData) {
        // Write G3D JSON format - would need full implementation
        jsonWriter.`object`()
        jsonWriter.name("version").value(arrayOf(0, 1))
        jsonWriter.name("id").value("model")
        // ... more G3D format fields
        jsonWriter.pop()
    }
    
    private fun createPlaceholderModel(): Model {
        val modelBuilder = com.badlogic.gdx.graphics.g3d.utils.ModelBuilder()
        val material = com.badlogic.gdx.graphics.g3d.Material(
            com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute.createDiffuse(
                com.badlogic.gdx.graphics.Color.GRAY
            )
        )
        
        return modelBuilder.createCapsule(
            1f, 3f, 16,
            material,
            (com.badlogic.gdx.graphics.VertexAttributes.Usage.Position or 
            com.badlogic.gdx.graphics.VertexAttributes.Usage.Normal).toLong()
        )
    }
}