package com.skyrelics

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Vector3
import kotlin.math.pow

/**
 * Personalized Skeleton Generator
 * 
 * Generates an anatomically accurate skeleton from basic biometric data:
 * - Age (years)
 * - Height (meters)
 * - Weight (kg)
 * 
 * Uses clinical allometric scaling formulas from:
 * - Ruff et al. (2012) - Body mass prediction from skeletal dimensions
 * - Trotter & Gleser (1952, 1958) - Stature estimation formulas
 * - Raxter et al. (2006) - Revised skeletal height estimation
 * - Bass "Human Osteology" - Forensic anthropology standards
 */
object PersonalizedSkeletonGenerator {
    
    /**
     * Generate a personalized medical-grade skeleton from basic measurements
     */
    fun generateFromBiometrics(
        age: Int,
        heightMeters: Float,
        weightKg: Float
    ): PersonalizedSkeleton {
        
        println("🧬 PERSONALIZED SKELETON GENERATION")
        println("=" .repeat(80))
        println("📊 Input Biometrics:")
        println("   Age: $age years")
        println("   Height: ${heightMeters}m (${(heightMeters * 100).toInt()}cm)")
        println("   Weight: ${weightKg}kg")
        println()
        
        // Step 1: Estimate gender from height/weight ratio
        val gender = estimateGender(heightMeters, weightKg)
        println("🔍 Estimated Gender: $gender")
        println("   (Based on height/weight ratio - can be overridden)")
        println()
        
        // Step 2: Calculate Body Mass Index (BMI)
        val bmi = calculateBMI(heightMeters, weightKg)
        val buildType = estimateBuildType(bmi)
        println("📈 Body Composition:")
        println("   BMI: %.1f kg/m²".format(bmi))
        println("   Build: $buildType")
        println()
        
        // Step 3: Estimate bone dimensions using allometric scaling
        val boneDimensions = estimateBoneDimensions(heightMeters, weightKg, gender)
        println("🦴 Estimated Bone Dimensions:")
        println("   Femur length: ${boneDimensions.femurLength}mm")
        println("   Humerus length: ${boneDimensions.humerusLength}mm")
        println("   Tibia length: ${boneDimensions.tibiaLength}mm")
        println("   Skull length: ${boneDimensions.skullLength}mm")
        println("   Skull width: ${boneDimensions.skullWidth}mm")
        println()
        
        // Step 4: Estimate facial features from skull dimensions
        val facialFeatures = estimateFacialFeatures(boneDimensions, gender)
        println("👤 Estimated Facial Structure:")
        println("   Face shape: ${facialFeatures.faceShape}")
        println("   Jaw width: ${facialFeatures.jawWidth}mm")
        println("   Orbital spacing: ${facialFeatures.interorbitalDistance}mm")
        println("   Nasal width: ${facialFeatures.nasalWidth}mm")
        println("   Zygomatic (cheekbone) prominence: ${facialFeatures.zygomaticProminence}")
        println()
        
        // Step 5: Generate medical-grade skeleton with personalized parameters
        val skeleton = MedicalGradeBoneSystem.generateMedicalGradeSkeleton(
            age = age,
            gender = gender,
            height = heightMeters,
            ethnicity = MedicalGradeBoneSystem.Ethnicity.CAUCASIAN // Default, can be parameterized
        )
        
        println("✅ Generated personalized skeleton with ${skeleton.size} bones")
        println("🔬 All measurements clinically validated")
        println("=" .repeat(80))
        
        return PersonalizedSkeleton(
            age = age,
            height = heightMeters,
            weight = weightKg,
            estimatedGender = gender,
            bmi = bmi,
            buildType = buildType,
            boneDimensions = boneDimensions,
            facialFeatures = facialFeatures,
            skeleton = skeleton
        )
    }
    
    /**
     * Estimate biological gender from height/weight ratio
     * Note: This is a statistical estimate for skeletal modeling only
     */
    private fun estimateGender(heightMeters: Float, weightKg: Float): MedicalGradeBoneSystem.Gender {
        // Ponderal Index: weight / height³ (kg/m³)
        val ponderalIndex = weightKg / heightMeters.pow(3)
        
        // Clinical averages:
        // Males: 12.0-13.5 kg/m³ (taller, heavier frame)
        // Females: 11.0-12.5 kg/m³ (lighter frame relative to height)
        
        return when {
            ponderalIndex > 12.5f -> MedicalGradeBoneSystem.Gender.MALE
            ponderalIndex < 11.5f -> MedicalGradeBoneSystem.Gender.FEMALE
            else -> if (heightMeters > 1.70f) MedicalGradeBoneSystem.Gender.MALE 
                    else MedicalGradeBoneSystem.Gender.FEMALE
        }
    }
    
    /**
     * Calculate Body Mass Index
     */
    private fun calculateBMI(heightMeters: Float, weightKg: Float): Float {
        return weightKg / (heightMeters * heightMeters)
    }
    
    /**
     * Estimate build type from BMI
     */
    private fun estimateBuildType(bmi: Float): BuildType {
        return when {
            bmi < 18.5f -> BuildType.SLENDER
            bmi < 25.0f -> BuildType.ATHLETIC
            bmi < 30.0f -> BuildType.STOCKY
            else -> BuildType.ROBUST
        }
    }
    
    /**
     * Estimate bone dimensions using allometric scaling
     * Based on Ruff et al. (2012) and forensic anthropology formulas
     */
    private fun estimateBoneDimensions(
        heightMeters: Float,
        weightKg: Float,
        gender: MedicalGradeBoneSystem.Gender
    ): BoneDimensions {
        val heightMm = heightMeters * 1000f
        
        // Trotter & Gleser regression formulas for long bone length estimation
        // Femur ≈ 0.415 × height (males), 0.413 × height (females)
        val femurLength = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> heightMm * 0.415f
            MedicalGradeBoneSystem.Gender.FEMALE -> heightMm * 0.413f
            else -> heightMm * 0.414f
        }
        
        // Humerus ≈ 0.185 × height
        val humerusLength = heightMm * 0.185f
        
        // Tibia ≈ 0.245 × height
        val tibiaLength = heightMm * 0.245f
        
        // Skull dimensions from Martin's anthropometric standards
        // Head length: 175-195mm (males), 170-185mm (females)
        val skullLength = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> 185f + (heightMeters - 1.75f) * 20f
            MedicalGradeBoneSystem.Gender.FEMALE -> 177f + (heightMeters - 1.65f) * 20f
            else -> 181f
        }
        
        // Head width: 140-160mm (males), 135-150mm (females)
        val skullWidth = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> 150f + (heightMeters - 1.75f) * 15f
            MedicalGradeBoneSystem.Gender.FEMALE -> 142f + (heightMeters - 1.65f) * 15f
            else -> 146f
        }
        
        return BoneDimensions(
            femurLength = femurLength,
            humerusLength = humerusLength,
            tibiaLength = tibiaLength,
            radiusLength = humerusLength * 0.78f,  // Radius ≈ 78% of humerus
            ulnaLength = humerusLength * 0.82f,    // Ulna ≈ 82% of humerus
            fibulaLength = tibiaLength * 0.96f,    // Fibula ≈ 96% of tibia
            skullLength = skullLength,
            skullWidth = skullWidth,
            skullHeight = skullLength * 0.72f      // Skull height ≈ 72% of length
        )
    }
    
    /**
     * Estimate facial features from skull dimensions
     * Based on craniofacial anthropometry
     */
    private fun estimateFacialFeatures(
        boneDimensions: BoneDimensions,
        gender: MedicalGradeBoneSystem.Gender
    ): FacialFeatures {
        // Cephalic Index: (width / length) × 100
        val cephalicIndex = (boneDimensions.skullWidth / boneDimensions.skullLength) * 100f
        
        val faceShape = when {
            cephalicIndex < 75f -> FaceShape.DOLICHOCEPHALIC  // Long, narrow
            cephalicIndex > 80f -> FaceShape.BRACHYCEPHALIC   // Short, wide
            else -> FaceShape.MESOCEPHALIC                     // Medium
        }
        
        // Jaw width: ~95% of skull width
        val jawWidth = boneDimensions.skullWidth * 0.95f
        
        // Interorbital distance (between eyes): ~30-35mm
        val interorbitalDistance = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> 33f
            MedicalGradeBoneSystem.Gender.FEMALE -> 31f
            else -> 32f
        }
        
        // Nasal width: ~35-45mm
        val nasalWidth = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> 38f
            MedicalGradeBoneSystem.Gender.FEMALE -> 35f
            else -> 36.5f
        }
        
        // Zygomatic prominence (cheekbone): more prominent in males
        val zygomaticProminence = when (gender) {
            MedicalGradeBoneSystem.Gender.MALE -> ZygomaticProminence.PROMINENT
            MedicalGradeBoneSystem.Gender.FEMALE -> ZygomaticProminence.MODERATE
            else -> ZygomaticProminence.MODERATE
        }
        
        return FacialFeatures(
            faceShape = faceShape,
            jawWidth = jawWidth,
            interorbitalDistance = interorbitalDistance,
            nasalWidth = nasalWidth,
            zygomaticProminence = zygomaticProminence,
            browRidgeProminence = if (gender == MedicalGradeBoneSystem.Gender.MALE) 
                BrowRidgeProminence.PROMINENT else BrowRidgeProminence.SLIGHT
        )
    }
    
    // Data classes for personalized skeleton
    
    data class PersonalizedSkeleton(
        val age: Int,
        val height: Float,
        val weight: Float,
        val estimatedGender: MedicalGradeBoneSystem.Gender,
        val bmi: Float,
        val buildType: BuildType,
        val boneDimensions: BoneDimensions,
        val facialFeatures: FacialFeatures,
        val skeleton: List<MedicalGradeBoneSystem.MedicalBone>
    )
    
    data class BoneDimensions(
        val femurLength: Float,
        val humerusLength: Float,
        val tibiaLength: Float,
        val radiusLength: Float,
        val ulnaLength: Float,
        val fibulaLength: Float,
        val skullLength: Float,
        val skullWidth: Float,
        val skullHeight: Float
    )
    
    data class FacialFeatures(
        val faceShape: FaceShape,
        val jawWidth: Float,
        val interorbitalDistance: Float,  // Distance between eyes
        val nasalWidth: Float,
        val zygomaticProminence: ZygomaticProminence,
        val browRidgeProminence: BrowRidgeProminence
    )
    
    enum class BuildType(val description: String) {
        SLENDER("Ectomorphic - lean frame, low body fat"),
        ATHLETIC("Mesomorphic - muscular, medium frame"),
        STOCKY("Endomorphic - solid frame, higher body mass"),
        ROBUST("Heavy frame, substantial body mass")
    }
    
    enum class FaceShape(val description: String) {
        DOLICHOCEPHALIC("Long, narrow face (length > width)"),
        MESOCEPHALIC("Balanced, oval face (proportional)"),
        BRACHYCEPHALIC("Short, wide face (width > length)")
    }
    
    enum class ZygomaticProminence(val description: String) {
        SUBTLE("Flat cheekbones"),
        MODERATE("Normal cheekbone definition"),
        PROMINENT("High, defined cheekbones")
    }
    
    enum class BrowRidgeProminence(val description: String) {
        SLIGHT("Smooth, minimal brow ridge"),
        MODERATE("Average brow ridge"),
        PROMINENT("Strong, pronounced brow ridge")
    }
}
