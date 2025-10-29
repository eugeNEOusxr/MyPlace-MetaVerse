package com.skyrelics

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.MathUtils
import kotlin.math.pow

/**
 * Advanced Bone Visualization Algorithm
 * 
 * Phase 2: GPT-5 - Novel Algorithm Design
 * 
 * Implements a novel algorithm for dynamic, medically-accurate bone coloring:
 * - Age-based density visualization
 * - Blood supply heat mapping
 * - Bone type differentiation
 * - Smooth interpolation between segments
 * - Real-time procedural coloring
 * 
 * Innovation: Multi-factor bone health visualization system
 * that combines clinical data into intuitive visual feedback.
 */
object BoneVisualizationAlgorithm {
    
    /**
     * NOVEL ALGORITHM: Multi-Factor Bone Health Visualization
     * 
     * Combines multiple clinical parameters into a single color representation:
     * 1. Bone Density (age-adjusted) → Color saturation
     * 2. Blood Supply → Color warmth (red-pink gradient)
     * 3. Bone Type → Base color family
     * 4. Cortical vs Trabecular → Color intensity
     * 
     * Formula: C(bone) = BaseColor(type) * DensityFactor(age) * BloodSupply(vascularity)
     */
    fun calculateBoneColor(
        bone: MedicalGradeBoneSystem.MedicalBone,
        age: Int,
        highlightMode: VisualizationMode = VisualizationMode.REALISTIC
    ): Color {
        return when (highlightMode) {
            VisualizationMode.REALISTIC -> calculateRealisticColor(bone, age)
            VisualizationMode.DENSITY_HEATMAP -> calculateDensityHeatmap(bone, age)
            VisualizationMode.BLOOD_SUPPLY -> calculateBloodSupplyColor(bone)
            VisualizationMode.BONE_TYPE -> calculateBoneTypeColor(bone)
            VisualizationMode.AGE_DEGRADATION -> calculateAgeDegradationColor(bone, age)
        }
    }
    
    /**
     * Realistic bone coloring with clinical accuracy
     * Simulates actual bone appearance in medical specimens
     */
    private fun calculateRealisticColor(bone: MedicalGradeBoneSystem.MedicalBone, age: Int): Color {
        // Base ivory color
        val baseColor = Color(0.92f, 0.88f, 0.82f, 1f)
        
        // Factor 1: Age-based yellowing (older bones are more yellow/brown)
        val ageFactor = MathUtils.clamp((age - 20f) / 60f, 0f, 1f)  // 0 at age 20, 1 at age 80+
        val yellowTint = ageFactor * 0.15f
        
        // Factor 2: Blood supply (more blood = pinker/redder)
        val bloodFactor = when (bone.bloodSupply) {
            MedicalGradeBoneSystem.BloodSupply.RICH -> 0.08f
            MedicalGradeBoneSystem.BloodSupply.NORMAL -> 0.04f
            MedicalGradeBoneSystem.BloodSupply.POOR -> 0.01f
            MedicalGradeBoneSystem.BloodSupply.AVASCULAR -> 0f
        }
        
        // Factor 3: Density-based brightness (denser = whiter)
        val densityBrightness = bone.density.cortical / 2.0f  // Normalized 0.7-1.0
        
        // Factor 4: Bone type texture variation
        val typeVariation = when (bone.boneType) {
            MedicalGradeBoneSystem.BoneType.FLAT_BONE -> 0.02f      // Slightly darker (more trabecular)
            MedicalGradeBoneSystem.BoneType.LONG_BONE -> 0.05f      // Brighter (more cortical)
            MedicalGradeBoneSystem.BoneType.SHORT_BONE -> 0.03f
            MedicalGradeBoneSystem.BoneType.IRREGULAR_BONE -> 0.01f
            MedicalGradeBoneSystem.BoneType.SESAMOID_BONE -> 0.04f
        }
        
        return Color(
            (baseColor.r + bloodFactor + typeVariation) * densityBrightness - yellowTint,
            (baseColor.g - yellowTint) * densityBrightness,
            (baseColor.b - yellowTint * 2f) * densityBrightness + bloodFactor * 0.5f,
            1f
        ).clamp()
    }
    
    /**
     * NOVEL: Density Heatmap Visualization
     * Maps bone density to a thermal gradient for clinical analysis
     * 
     * High density (1.85+) = Blue-White (cold, healthy, strong)
     * Medium density (1.5-1.8) = Green-Yellow (normal)
     * Low density (<1.5) = Orange-Red (warm, osteoporotic, at-risk)
     */
    private fun calculateDensityHeatmap(bone: MedicalGradeBoneSystem.MedicalBone, age: Int): Color {
        // Get age-adjusted density
        val adjustedDensity = if (age > 30) {
            val yearsPastPeak = age - 30
            val lossRate = if (bone.density.gender == MedicalGradeBoneSystem.Gender.FEMALE && age >= 50) 
                0.025f else 0.01f
            (bone.density.cortical - (bone.density.cortical * lossRate * yearsPastPeak))
                .coerceAtLeast(1.4f)
        } else {
            bone.density.cortical
        }
        
        // Normalize density to 0-1 range (1.4 to 2.0 g/cm³)
        val normalizedDensity = ((adjustedDensity - 1.4f) / 0.6f).coerceIn(0f, 1f)
        
        return when {
            normalizedDensity > 0.75f -> {  // High density: Blue-White
                Color(
                    0.8f + normalizedDensity * 0.2f,
                    0.9f + normalizedDensity * 0.1f,
                    1f,
                    1f
                )
            }
            normalizedDensity > 0.5f -> {   // Normal density: Green-Cyan
                val t = (normalizedDensity - 0.5f) / 0.25f
                Color(
                    0.3f * (1f - t) + 0.8f * t,
                    0.9f,
                    0.4f * (1f - t) + 1f * t,
                    1f
                )
            }
            normalizedDensity > 0.25f -> {  // Low-normal: Yellow-Green
                val t = (normalizedDensity - 0.25f) / 0.25f
                Color(
                    0.9f * (1f - t) + 0.3f * t,
                    0.9f,
                    0.1f * (1f - t) + 0.4f * t,
                    1f
                )
            }
            else -> {                        // Low density: Red-Orange (DANGER)
                val t = normalizedDensity / 0.25f
                Color(
                    1f,
                    0.2f * (1f - t) + 0.9f * t,
                    0f,
                    1f
                )
            }
        }
    }
    
    /**
     * Blood supply visualization
     * Shows vascularization levels
     */
    private fun calculateBloodSupplyColor(bone: MedicalGradeBoneSystem.MedicalBone): Color {
        return when (bone.bloodSupply) {
            MedicalGradeBoneSystem.BloodSupply.RICH -> Color(0.95f, 0.3f, 0.3f, 1f)     // Bright red
            MedicalGradeBoneSystem.BloodSupply.NORMAL -> Color(0.85f, 0.5f, 0.5f, 1f)   // Pink
            MedicalGradeBoneSystem.BloodSupply.POOR -> Color(0.7f, 0.65f, 0.6f, 1f)     // Pale
            MedicalGradeBoneSystem.BloodSupply.AVASCULAR -> Color(0.6f, 0.6f, 0.7f, 1f) // Blue-gray
        }
    }
    
    /**
     * Bone type color coding for anatomical study
     */
    private fun calculateBoneTypeColor(bone: MedicalGradeBoneSystem.MedicalBone): Color {
        return when (bone.boneType) {
            MedicalGradeBoneSystem.BoneType.LONG_BONE -> Color(0.3f, 0.7f, 0.9f, 1f)      // Blue
            MedicalGradeBoneSystem.BoneType.SHORT_BONE -> Color(0.9f, 0.7f, 0.3f, 1f)     // Orange
            MedicalGradeBoneSystem.BoneType.FLAT_BONE -> Color(0.7f, 0.3f, 0.9f, 1f)      // Purple
            MedicalGradeBoneSystem.BoneType.IRREGULAR_BONE -> Color(0.3f, 0.9f, 0.7f, 1f) // Cyan
            MedicalGradeBoneSystem.BoneType.SESAMOID_BONE -> Color(0.9f, 0.3f, 0.7f, 1f)  // Magenta
        }
    }
    
    /**
     * NOVEL: Age Degradation Visualization
     * Shows how bone health changes with age using temporal color mapping
     * 
     * Young (< 30): Bright white-blue (peak bone mass)
     * Middle (30-60): Gradual yellowing and darkening
     * Elderly (60+): Brown-gray (osteoporotic changes)
     */
    private fun calculateAgeDegradationColor(bone: MedicalGradeBoneSystem.MedicalBone, age: Int): Color {
        val ageFactor = when {
            age < 30 -> {
                // Young: Peak bone mass - bright and strong
                val youth = (30f - age) / 10f
                Color(
                    0.95f + youth * 0.05f,
                    0.92f + youth * 0.05f,
                    0.88f + youth * 0.08f,
                    1f
                )
            }
            age < 60 -> {
                // Middle age: Gradual degradation
                val middleAge = (age - 30f) / 30f  // 0 to 1
                Color(
                    0.92f - middleAge * 0.12f,
                    0.88f - middleAge * 0.15f,
                    0.82f - middleAge * 0.18f,
                    1f
                )
            }
            else -> {
                // Elderly: Significant osteoporotic changes
                val elderly = ((age - 60f) / 20f).coerceAtMost(1f)
                Color(
                    0.80f - elderly * 0.15f,
                    0.73f - elderly * 0.15f,
                    0.64f - elderly * 0.15f,
                    1f
                )
            }
        }
        
        // Apply gender-specific modifications (females lose density faster post-menopause)
        return if (bone.density.gender == MedicalGradeBoneSystem.Gender.FEMALE && age >= 50) {
            val menopauseEffect = ((age - 50f) / 30f).coerceIn(0f, 1f) * 0.15f
            Color(
                (ageFactor.r - menopauseEffect).coerceAtLeast(0.5f),
                (ageFactor.g - menopauseEffect).coerceAtLeast(0.45f),
                (ageFactor.b - menopauseEffect * 0.5f).coerceAtLeast(0.4f),
                1f
            )
        } else {
            ageFactor
        }
    }
    
    /**
     * NOVEL: Smooth interpolation between bone segments
     * Creates natural transitions at joints using cubic Hermite spline
     */
    fun interpolateBoneColor(
        bone1Color: Color,
        bone2Color: Color,
        jointPosition: Float  // 0.0 to 1.0
    ): Color {
        // Cubic Hermite interpolation for smooth, natural transitions
        val t = jointPosition
        val t2 = t * t
        val t3 = t2 * t
        
        // Hermite basis functions
        val h00 = 2 * t3 - 3 * t2 + 1
        val h10 = t3 - 2 * t2 + t
        val h01 = -2 * t3 + 3 * t2
        val h11 = t3 - t2
        
        return Color(
            bone1Color.r * h00 + bone2Color.r * h01,
            bone1Color.g * h00 + bone2Color.g * h01,
            bone1Color.b * h00 + bone2Color.b * h01,
            1f
        )
    }
    
    /**
     * Calculate bone health score (0-100)
     * Novel metric combining multiple clinical factors
     */
    fun calculateBoneHealthScore(bone: MedicalGradeBoneSystem.MedicalBone, age: Int): Float {
        // Factor 1: Density score (40 points)
        val expectedDensity = if (age <= 30) 1.85f else {
            1.85f * (1f - (age - 30f) * 0.005f)
        }.coerceAtLeast(1.4f)
        val densityScore = (bone.density.cortical / expectedDensity).coerceIn(0f, 1f) * 40f
        
        // Factor 2: Blood supply score (20 points)
        val bloodScore = when (bone.bloodSupply) {
            MedicalGradeBoneSystem.BloodSupply.RICH -> 20f
            MedicalGradeBoneSystem.BloodSupply.NORMAL -> 15f
            MedicalGradeBoneSystem.BloodSupply.POOR -> 8f
            MedicalGradeBoneSystem.BloodSupply.AVASCULAR -> 0f
        }
        
        // Factor 3: Age appropriateness (20 points)
        val ageScore = when {
            age < 30 -> 20f
            age < 50 -> 15f
            age < 70 -> 10f
            else -> 5f
        }
        
        // Factor 4: Structural integrity (20 points)
        val thicknessScore = (bone.clinicalMeasurements.corticalThickness / 8f)
            .coerceIn(0f, 1f) * 20f
        
        return (densityScore + bloodScore + ageScore + thicknessScore).coerceIn(0f, 100f)
    }
    
    enum class VisualizationMode {
        REALISTIC,           // Natural bone appearance
        DENSITY_HEATMAP,     // Thermal gradient showing bone density
        BLOOD_SUPPLY,        // Vascularization levels
        BONE_TYPE,           // Color-coded by bone classification
        AGE_DEGRADATION      // Age-related changes
    }
}

// Extension function for color clamping
private fun Color.clamp(): Color {
    return Color(
        r.coerceIn(0f, 1f),
        g.coerceIn(0f, 1f),
        b.coerceIn(0f, 1f),
        a.coerceIn(0f, 1f)
    )
}
