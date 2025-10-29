package com.skyrelics

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.assets.loaders.ModelLoader
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.loader.G3dModelLoader
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader
import com.badlogic.gdx.utils.JsonReader
import java.io.File
import java.io.FileInputStream
import java.net.URL
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

/**
 * 3D Model Loader for MyPlace-SkyRelics Arena
 * Handles loading various 3D model formats including GLB, GLTF, OBJ
 */
class ModelLoader3D {
    
    private val assetManager = AssetManager()
    private val objLoader = ObjLoader()
    private val g3dLoader = G3dModelLoader(JsonReader())
    
    // Supported model formats
    enum class ModelFormat(val extension: String) {
        OBJ(".obj"),
        GLB(".glb"),
        GLTF(".gltf"),
        G3D(".g3d"),
        G3DB(".g3db")
    }
    
    /**
     * Load 3D model from local file
     */
    fun loadModel(filePath: String): Model? {
        return try {
            val file = File(filePath)
            if (!file.exists()) {
                println("Model file not found: $filePath")
                return null
            }
            
            val format = detectFormat(filePath)
            println("Loading 3D model: $filePath (Format: $format)")
            
            when (format) {
                ModelFormat.OBJ -> loadObjModel(filePath)
                ModelFormat.G3D -> loadG3dModel(filePath)
                ModelFormat.GLB, ModelFormat.GLTF -> {
                    println("GLB/GLTF support coming soon!")
                    createPlaceholderModel()
                }
                else -> {
                    println("Unsupported model format: $format")
                    createPlaceholderModel()
                }
            }
        } catch (e: Exception) {
            println("Failed to load model $filePath: ${e.message}")
            createPlaceholderModel()
        }
    }
    
    /**
     * Download and load 3D model from URL
     */
    fun loadModelFromUrl(url: String, cacheDir: String = "models"): Model? {
        return try {
            println("Downloading model from: $url")
            
            // Create cache directory
            val cachePath = Paths.get(cacheDir)
            if (!Files.exists(cachePath)) {
                Files.createDirectories(cachePath)
            }
            
            // Generate cache filename
            val filename = url.substringAfterLast("/")
            val cachedFile = Paths.get(cacheDir, filename)
            
            // Download if not cached
            if (!Files.exists(cachedFile)) {
                downloadFile(url, cachedFile.toString())
            }
            
            // Load from cached file
            loadModel(cachedFile.toString())
        } catch (e: Exception) {
            println("Failed to load model from URL $url: ${e.message}")
            createPlaceholderModel()
        }
    }
    
    /**
     * Load OBJ model format
     */
    private fun loadObjModel(filePath: String): Model {
        return objLoader.loadModel(Gdx.files.absolute(filePath))
    }
    
    /**
     * Load G3D model format (LibGDX native)
     */
    private fun loadG3dModel(filePath: String): Model {
        return g3dLoader.loadModel(Gdx.files.absolute(filePath))
    }
    
    /**
     * Create a placeholder model when loading fails
     */
    private fun createPlaceholderModel(): Model {
        println("Creating placeholder model")
        
        // Use the existing modelBuilder from Hub3D to create a simple capsule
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
    
    /**
     * Detect model format from file extension
     */
    private fun detectFormat(filePath: String): ModelFormat {
        val extension = "." + filePath.substringAfterLast(".")
        return ModelFormat.entries.find { it.extension == extension } ?: ModelFormat.OBJ
    }
    
    /**
     * Download file from URL
     */
    private fun downloadFile(url: String, destinationPath: String) {
        println("Downloading: $url -> $destinationPath")
        
        URL(url).openStream().use { input ->
            Files.copy(input, Paths.get(destinationPath), StandardCopyOption.REPLACE_EXISTING)
        }
        
        println("Download completed: $destinationPath")
    }
    
    /**
     * Get available models in directory
     */
    fun getAvailableModels(directory: String): List<String> {
        val dir = File(directory)
        if (!dir.exists() || !dir.isDirectory) {
            return emptyList()
        }
        
        return dir.listFiles()
            ?.filter { file ->
                ModelFormat.entries.any { format ->
                    file.name.endsWith(format.extension, ignoreCase = true)
                }
            }
            ?.map { it.absolutePath }
            ?: emptyList()
    }
    
    /**
     * Pre-load common avatar models
     */
    fun preloadAvatarModels() {
        println("Pre-loading avatar models...")
        
        val avatarModels = listOf(
            "models/avatars/male_base.obj",
            "models/avatars/female_base.obj",
            "models/avatars/robot_base.obj"
        )
        
        avatarModels.forEach { modelPath ->
            if (File(modelPath).exists()) {
                assetManager.load(modelPath, Model::class.java)
            }
        }
        
        // Finish loading
        assetManager.finishLoading()
        println("Avatar models pre-loaded")
    }
    
    /**
     * Get pre-loaded model from asset manager
     */
    fun getPreloadedModel(modelPath: String): Model? {
        return if (assetManager.isLoaded(modelPath)) {
            assetManager.get(modelPath, Model::class.java)
        } else {
            null
        }
    }
    
    /**
     * Dispose of resources
     */
    fun dispose() {
        assetManager.dispose()
    }
}

/**
 * Avatar Model Factory - creates avatar models with customization
 */
class AvatarModelFactory {
    
    private val modelLoader = ModelLoader3D()
    
    data class AvatarSpec(
        val gender: String = "male",
        val bodyType: String = "athletic",
        val height: Float = 1.8f,
        val customization: AvatarInstance.Customization = AvatarInstance.Customization()
    )
    
    /**
     * Create avatar model from specification
     */
    fun createAvatarModel(spec: AvatarSpec): Model {
        println("Creating avatar model: $spec")
        
        // Try to load gender-specific base model
        val baseModelPath = "models/avatars/${spec.gender}_${spec.bodyType}.obj"
        var model = modelLoader.loadModel(baseModelPath)
        
        if (model == null) {
            // Fallback to generic base model
            model = modelLoader.loadModel("models/avatars/generic_base.obj")
        }
        
        if (model == null) {
            // Create procedural avatar
            model = createProceduralAvatar(spec)
        }
        
        // Apply customizations
        return applyCustomization(model, spec.customization)
    }
    
    /**
     * Create procedural avatar when no base model is available
     */
    private fun createProceduralAvatar(spec: AvatarSpec): Model {
        println("Creating procedural avatar")
        
        val modelBuilder = com.badlogic.gdx.graphics.g3d.utils.ModelBuilder()
        val material = com.badlogic.gdx.graphics.g3d.Material(
            com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute.createDiffuse(
                getSkinColor(spec.customization.skinTone)
            )
        )
        
        // Create basic humanoid shape
        return modelBuilder.createCapsule(
            0.8f, spec.height, 16,
            material,
            (com.badlogic.gdx.graphics.VertexAttributes.Usage.Position or 
            com.badlogic.gdx.graphics.VertexAttributes.Usage.Normal).toLong()
        )
    }
    
    /**
     * Apply customization to avatar model
     */
    private fun applyCustomization(model: Model, customization: AvatarInstance.Customization): Model {
        // TODO: Apply material changes for customization
        // This would involve:
        // - Changing materials for hair color
        // - Applying skin tone textures
        // - Adding accessories as separate model nodes
        
        println("Applying customization: $customization")
        return model
    }
    
    /**
     * Get skin color from tone name
     */
    private fun getSkinColor(skinTone: String): com.badlogic.gdx.graphics.Color {
        return when (skinTone.lowercase()) {
            "light" -> com.badlogic.gdx.graphics.Color(1f, 0.9f, 0.8f, 1f)
            "medium" -> com.badlogic.gdx.graphics.Color(0.8f, 0.7f, 0.6f, 1f)
            "dark" -> com.badlogic.gdx.graphics.Color(0.6f, 0.5f, 0.4f, 1f)
            "tan" -> com.badlogic.gdx.graphics.Color(0.9f, 0.8f, 0.7f, 1f)
            else -> com.badlogic.gdx.graphics.Color(0.8f, 0.7f, 0.6f, 1f)
        }
    }
    
    /**
     * Create avatar from AI service result
     */
    fun createAvatarFromAI(result: AvatarCreationResult.Success): Model? {
        return when {
            result.modelUrl.isNotEmpty() -> {
                modelLoader.loadModelFromUrl(result.modelUrl)
            }
            else -> {
                // Create based on metadata
                val spec = AvatarSpec(
                    gender = result.metadata["gender"] ?: "male",
                    bodyType = result.metadata["bodyType"] ?: "athletic"
                )
                createAvatarModel(spec)
            }
        }
    }
    
    fun dispose() {
        modelLoader.dispose()
    }
}