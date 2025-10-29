package com.skyrelics

import com.google.gson.JsonObject
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardWatchEventKinds
import java.nio.file.WatchService

/**
 * MMgene Pipeline Interface
 * File-based communication system for MMgene integration
 * No API required - uses file watching and JSON exchange
 */
class MMgenePipelineInterface {
    
    private val mmgeneDirectory = "mmgene_interface"
    private val inputDirectory = "$mmgeneDirectory/input"
    private val outputDirectory = "$mmgeneDirectory/output"
    private val statusDirectory = "$mmgeneDirectory/status"
    
    // File-based job queue
    data class MMgeneJob(
        val jobId: String,
        val jobType: String, // "photo_to_avatar", "document_to_digital", "ai_personality"
        val inputPath: String,
        val parameters: Map<String, Any> = emptyMap(),
        val timestamp: Long = System.currentTimeMillis()
    )
    
    data class MMgeneResult(
        val jobId: String,
        val status: String, // "completed", "failed", "processing"
        val outputPath: String? = null,
        val avatarData: JsonObject? = null,
        val personalityType: String? = null,
        val decisionPaths: List<String> = emptyList(),
        val errorMessage: String? = null
    )
    
    init {
        // Create interface directories
        File(inputDirectory).mkdirs()
        File(outputDirectory).mkdirs()
        File(statusDirectory).mkdirs()
        
        println("MMgene Pipeline Interface initialized")
        println("Input directory: $inputDirectory")
        println("Output directory: $outputDirectory")
        println("Status directory: $statusDirectory")
    }
    
    /**
     * Submit photo for 3D avatar generation
     */
    fun submitPhotoToAvatar(photoPath: String, avatarName: String): String {
        val jobId = "avatar_${System.currentTimeMillis()}"
        
        // Copy photo to input directory
        val inputPhotoPath = "$inputDirectory/$jobId.jpg"
        Files.copy(Paths.get(photoPath), Paths.get(inputPhotoPath))
        
        // Create job specification
        val job = MMgeneJob(
            jobId = jobId,
            jobType = "photo_to_avatar",
            inputPath = inputPhotoPath,
            parameters = mapOf(
                "avatar_name" to avatarName,
                "output_format" to "glb",
                "rigging" to true,
                "personality_analysis" to true,
                "decision_tree_generation" to true
            )
        )
        
        // Write job file for MMgene to pick up
        val jobFile = File("$inputDirectory/$jobId.json")
        jobFile.writeText(com.google.gson.Gson().toJson(job))
        
        println("MMgene job submitted: $jobId")
        println("Photo: $inputPhotoPath")
        println("Job file: ${jobFile.absolutePath}")
        
        return jobId
    }
    
    /**
     * Submit document for digitization
     */
    fun submitDocumentDigitization(documentPath: String): String {
        val jobId = "doc_${System.currentTimeMillis()}"
        
        val job = MMgeneJob(
            jobId = jobId,
            jobType = "document_to_digital",
            inputPath = documentPath,
            parameters = mapOf(
                "output_format" to "digital_paper",
                "ocr_enabled" to true,
                "ai_enhancement" to true
            )
        )
        
        val jobFile = File("$inputDirectory/$jobId.json")
        jobFile.writeText(com.google.gson.Gson().toJson(job))
        
        println("Document digitization job submitted: $jobId")
        return jobId
    }
    
    /**
     * Check job status
     */
    fun checkJobStatus(jobId: String): MMgeneResult? {
        val statusFile = File("$statusDirectory/$jobId.json")
        
        return if (statusFile.exists()) {
            try {
                val json = statusFile.readText()
                com.google.gson.Gson().fromJson(json, MMgeneResult::class.java)
            } catch (e: Exception) {
                println("Failed to parse status for job $jobId: ${e.message}")
                null
            }
        } else {
            // Job might still be processing
            MMgeneResult(
                jobId = jobId,
                status = "processing"
            )
        }
    }
    
    /**
     * Get completed avatar from MMgene
     */
    fun getCompletedAvatar(jobId: String): Pair<String, JsonObject>? {
        val result = checkJobStatus(jobId)
        
        return if (result?.status == "completed" && result.outputPath != null) {
            val avatarData = result.avatarData ?: JsonObject()
            
            // Add MMgene-specific data
            avatarData.addProperty("job_id", jobId)
            avatarData.addProperty("personality_type", result.personalityType)
            avatarData.add("decision_paths", com.google.gson.Gson().toJsonTree(result.decisionPaths))
            avatarData.addProperty("model_path", result.outputPath)
            
            Pair(result.outputPath, avatarData)
        } else null
    }
    
    /**
     * Start file watcher for real-time processing
     */
    fun startFileWatcher(onJobCompleted: (String, MMgeneResult) -> Unit) {
        Thread {
            try {
                val watchService = Paths.get(statusDirectory).fileSystem.newWatchService()
                Paths.get(statusDirectory).register(
                    watchService,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY
                )
                
                println("MMgene file watcher started - monitoring: $statusDirectory")
                
                while (true) {
                    val watchKey = watchService.take()
                    
                    for (event in watchKey.pollEvents()) {
                        val fileName = event.context().toString()
                        if (fileName.endsWith(".json")) {
                            val jobId = fileName.removeSuffix(".json")
                            val result = checkJobStatus(jobId)
                            
                            if (result != null) {
                                println("MMgene job update: $jobId -> ${result.status}")
                                onJobCompleted(jobId, result)
                            }
                        }
                    }
                    
                    watchKey.reset()
                }
            } catch (e: Exception) {
                println("File watcher error: ${e.message}")
            }
        }.start()
    }
    
    /**
     * Create example files for MMgene development
     */
    fun createExampleFiles() {
        // Example job file
        val exampleJob = MMgeneJob(
            jobId = "example_job_123",
            jobType = "photo_to_avatar",
            inputPath = "$inputDirectory/example_photo.jpg",
            parameters = mapOf(
                "avatar_name" to "Test Avatar",
                "output_format" to "glb",
                "personality_analysis" to true
            )
        )
        
        File("$inputDirectory/EXAMPLE_job.json").writeText(
            com.google.gson.Gson().toJson(exampleJob)
        )
        
        // Example result file
        val exampleResult = MMgeneResult(
            jobId = "example_job_123",
            status = "completed",
            outputPath = "$outputDirectory/example_avatar.glb",
            personalityType = "Creative",
            decisionPaths = listOf("artistic_path", "innovative_approach", "collaborative_style")
        )
        
        File("$statusDirectory/EXAMPLE_result.json").writeText(
            com.google.gson.Gson().toJson(exampleResult)
        )
        
        println("Example files created for MMgene development")
    }
    
    /**
     * Get interface statistics
     */
    fun getInterfaceStats(): Map<String, Any> {
        val inputJobs = File(inputDirectory).listFiles { file -> file.extension == "json" }?.size ?: 0
        val completedJobs = File(outputDirectory).listFiles()?.size ?: 0
        val statusUpdates = File(statusDirectory).listFiles { file -> file.extension == "json" }?.size ?: 0
        
        return mapOf(
            "input_jobs" to inputJobs,
            "completed_jobs" to completedJobs,
            "status_updates" to statusUpdates,
            "interface_directory" to mmgeneDirectory
        )
    }
}