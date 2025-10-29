package com.skyrelics

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Array
import kotlin.math.*

/**
 * Dynamic Fracture System
 * 
 * Real-time bone breaking simulation for avatars
 * - Impact force calculation
 * - Realistic fracture patterns
 * - Bone healing over time
 * - Pain/damage feedback
 * - Medical accuracy
 */
class DynamicFractureSystem {
    
    data class ImpactForce(
        val position: Vector3,
        val direction: Vector3,
        val magnitude: Float,           // Newtons of force
        val impactType: ImpactType,
        val impactObject: String = "unknown"
    )
    
    enum class ImpactType {
        BLUNT_TRAUMA,      // Hammer, baseball bat
        SHARP_IMPACT,      // Knife, blade
        CRUSH_FORCE,       // Hydraulic press, heavy object
        TORSION_FORCE,     // Twisting motion
        TENSION_FORCE,     // Pulling apart
        EXPLOSION,         // Blast wave
        PROJECTILE,        // Bullet, arrow
        FALL_IMPACT        // Landing from height
    }
    
    data class BoneState(
        val segment: RealisticBoneSystem.BoneSegment,
        var currentHealth: Float = 1.0f,    // 1.0 = perfect, 0.0 = completely shattered
        var stressLevel: Float = 0.0f,      // Accumulated stress
        var isCurrentlyBroken: Boolean = false,
        val activeFractures: MutableList<ActiveFracture> = mutableListOf(),
        var healingRate: Float = 0.01f      // How fast bone heals per second
    )
    
    data class ActiveFracture(
        val fracturePoint: RealisticBoneSystem.FracturePoint,
        val timeCreated: Float,
        var healingProgress: Float = 0.0f,   // 0.0 = fresh break, 1.0 = fully healed
        val causedByImpact: ImpactForce,
        var isPainful: Boolean = true,
        var requiresSurgery: Boolean = false
    )
    
    data class FractureResult(
        val didBreak: Boolean,
        val fractureType: RealisticBoneSystem.FractureType,
        val severity: Float,
        val painLevel: Float,              // 0-10 pain scale
        val requiresImmediateTreatment: Boolean,
        val estimatedHealingTime: Float,   // Days to heal
        val newFractures: List<ActiveFracture>
    )
    
    // Bone strength data based on medical research
    private val boneStrengthData = mapOf(
        RealisticBoneSystem.BoneType.LONG_BONE to BoneStrength(
            tensileStrength = 130_000_000f,    // 130 MPa - pulling force
            compressiveStrength = 170_000_000f, // 170 MPa - crushing force
            shearStrength = 68_000_000f,        // 68 MPa - sideways force
            torsionalStrength = 55_000_000f     // 55 MPa - twisting force
        ),
        RealisticBoneSystem.BoneType.FLAT_BONE to BoneStrength(
            tensileStrength = 90_000_000f,
            compressiveStrength = 120_000_000f,
            shearStrength = 45_000_000f,
            torsionalStrength = 30_000_000f
        ),
        RealisticBoneSystem.BoneType.SHORT_BONE to BoneStrength(
            tensileStrength = 110_000_000f,
            compressiveStrength = 150_000_000f,
            shearStrength = 55_000_000f,
            torsionalStrength = 40_000_000f
        ),
        RealisticBoneSystem.BoneType.IRREGULAR_BONE to BoneStrength(
            tensileStrength = 100_000_000f,
            compressiveStrength = 140_000_000f,
            shearStrength = 50_000_000f,
            torsionalStrength = 35_000_000f
        ),
        RealisticBoneSystem.BoneType.SESAMOID_BONE to BoneStrength(
            tensileStrength = 80_000_000f,
            compressiveStrength = 100_000_000f,
            shearStrength = 40_000_000f,
            torsionalStrength = 25_000_000f
        )
    )
    
    data class BoneStrength(
        val tensileStrength: Float,      // Force to pull bone apart
        val compressiveStrength: Float,  // Force to crush bone
        val shearStrength: Float,        // Force to break sideways
        val torsionalStrength: Float     // Force to twist until break
    )
    
    // Avatar bone states
    private val avatarBones = mutableMapOf<String, BoneState>()
    private var globalTime = 0f
    
    fun initializeAvatar(skeleton: List<ProceduralAvatarGenerator.Bone>, avatarId: String) {
        avatarBones.clear()
        
        skeleton.forEach { bone ->
            val boneSegment = RealisticBoneSystem.BoneSegment(
                name = bone.name,
                startPos = bone.startPos,
                endPos = bone.endPos,
                startThickness = bone.thickness,
                endThickness = bone.thickness,
                boneType = getBoneTypeFromName(bone.name),
                density = 1.0f,
                age = 25
            )
            
            avatarBones["${avatarId}_${bone.name}"] = BoneState(boneSegment)
        }
        
        println("🦴 Fracture system initialized for avatar $avatarId")
        println("   - ${avatarBones.size} bones ready for realistic damage simulation")
    }
    
    fun processImpact(avatarId: String, impact: ImpactForce): List<FractureResult> {
        val results = mutableListOf<FractureResult>()
        
        // Find bones near impact point
        val affectedBones = findBonesNearImpact(avatarId, impact)
        
        affectedBones.forEach { (boneId, distanceFromImpact) ->
            val boneState = avatarBones[boneId] ?: return@forEach
            
            // Calculate force transferred to this bone
            val forceAtBone = calculateForceAtBone(impact, distanceFromImpact, boneState.segment)
            
            // Check if bone breaks
            val fractureResult = simulateFracture(boneState, forceAtBone, impact)
            
            if (fractureResult.didBreak) {
                // Apply damage to bone
                boneState.currentHealth -= fractureResult.severity
                boneState.isCurrentlyBroken = true
                boneState.activeFractures.addAll(fractureResult.newFractures)
                
                println("💥 BONE FRACTURE! ${boneState.segment.name}")
                println("   Type: ${fractureResult.fractureType}")
                println("   Severity: ${"%.1f".format(fractureResult.severity * 100)}%")
                println("   Pain Level: ${fractureResult.painLevel}/10")
                println("   Healing Time: ${"%.1f".format(fractureResult.estimatedHealingTime)} days")
                
                if (fractureResult.requiresImmediateTreatment) {
                    println("   ⚠️  REQUIRES IMMEDIATE MEDICAL ATTENTION!")
                }
            }
            
            results.add(fractureResult)
        }
        
        return results
    }
    
    private fun findBonesNearImpact(avatarId: String, impact: ImpactForce): List<Pair<String, Float>> {
        val nearbyBones = mutableListOf<Pair<String, Float>>()
        
        avatarBones.entries.filter { it.key.startsWith(avatarId) }.forEach { (boneId, boneState) ->
            // Calculate closest point on bone to impact
            val boneVector = Vector3(boneState.segment.endPos).sub(boneState.segment.startPos)
            val impactToBone = Vector3(impact.position).sub(boneState.segment.startPos)
            
            val projection = impactToBone.dot(boneVector) / boneVector.len2()
            val clampedProjection = projection.coerceIn(0f, 1f)
            
            val closestPoint = Vector3(boneState.segment.startPos).add(
                Vector3(boneVector).scl(clampedProjection)
            )
            
            val distance = closestPoint.dst(impact.position)
            
            // Include bone if within damage radius
            val damageRadius = when (impact.impactType) {
                ImpactType.EXPLOSION -> 2.0f        // Large radius for explosions
                ImpactType.BLUNT_TRAUMA -> 0.3f     // Medium radius for blunt impacts
                ImpactType.CRUSH_FORCE -> 0.5f      // Large area for crushing
                ImpactType.PROJECTILE -> 0.1f       // Small, precise damage
                else -> 0.2f
            }
            
            if (distance <= damageRadius) {
                nearbyBones.add(Pair(boneId, distance))
            }
        }
        
        return nearbyBones.sortedBy { it.second } // Sort by distance
    }
    
    private fun calculateForceAtBone(
        impact: ImpactForce, 
        distance: Float, 
        boneSegment: RealisticBoneSystem.BoneSegment
    ): Float {
        // Force decreases with distance (inverse square law for explosions, linear for others)
        val distanceAttenuation = when (impact.impactType) {
            ImpactType.EXPLOSION -> 1f / (distance * distance + 0.1f)
            else -> 1f / (distance + 0.1f)
        }
        
        // Bone density affects force transfer
        val densityFactor = boneSegment.density
        
        // Age affects bone strength (peak at 30, declines after)
        val ageFactor = when {
            boneSegment.age < 18 -> 0.7f  // Young bones more flexible
            boneSegment.age < 30 -> 1.0f  // Peak strength
            boneSegment.age < 50 -> 0.9f  // Slight decline
            boneSegment.age < 70 -> 0.7f  // Notable decline
            else -> 0.5f                  // Elderly bones very fragile
        }
        
        return impact.magnitude * distanceAttenuation * densityFactor * ageFactor
    }
    
    private fun simulateFracture(
        boneState: BoneState, 
        force: Float, 
        impact: ImpactForce
    ): FractureResult {
        val boneStrength = boneStrengthData[boneState.segment.boneType]!!
        
        // Determine which type of stress is applied
        val effectiveStrength = when (impact.impactType) {
            ImpactType.BLUNT_TRAUMA -> boneStrength.compressiveStrength
            ImpactType.SHARP_IMPACT -> boneStrength.shearStrength
            ImpactType.CRUSH_FORCE -> boneStrength.compressiveStrength
            ImpactType.TORSION_FORCE -> boneStrength.torsionalStrength
            ImpactType.TENSION_FORCE -> boneStrength.tensileStrength
            ImpactType.EXPLOSION -> boneStrength.shearStrength // Blast waves cause shear
            ImpactType.PROJECTILE -> boneStrength.tensileStrength
            ImpactType.FALL_IMPACT -> boneStrength.compressiveStrength
        }
        
        // Apply existing damage
        val adjustedStrength = effectiveStrength * boneState.currentHealth
        
        // Check if force exceeds bone strength
        if (force < adjustedStrength * 0.3f) {
            // No damage - bone is strong enough
            return FractureResult(
                didBreak = false,
                fractureType = RealisticBoneSystem.FractureType.SIMPLE,
                severity = 0f,
                painLevel = 0f,
                requiresImmediateTreatment = false,
                estimatedHealingTime = 0f,
                newFractures = emptyList()
            )
        }
        
        // Calculate fracture severity (0.0 = hairline, 1.0 = complete break)
        val forceRatio = force / adjustedStrength
        val severity = (forceRatio - 0.3f) / 0.7f // Scale from threshold to max
        val clampedSeverity = severity.coerceIn(0f, 1f)
        
        // Determine fracture type based on force ratio and impact type
        val fractureType = when {
            forceRatio < 0.5f -> RealisticBoneSystem.FractureType.STRESS
            forceRatio < 0.8f -> RealisticBoneSystem.FractureType.SIMPLE
            forceRatio < 1.2f -> when (impact.impactType) {
                ImpactType.TORSION_FORCE -> RealisticBoneSystem.FractureType.SPIRAL
                ImpactType.EXPLOSION -> RealisticBoneSystem.FractureType.COMMINUTED
                else -> RealisticBoneSystem.FractureType.SIMPLE
            }
            else -> RealisticBoneSystem.FractureType.COMMINUTED // Severe shattering
        }
        
        // Calculate pain level (medical 0-10 scale)
        val painLevel = when (fractureType) {
            RealisticBoneSystem.FractureType.STRESS -> 2f + clampedSeverity * 2f
            RealisticBoneSystem.FractureType.SIMPLE -> 4f + clampedSeverity * 3f
            RealisticBoneSystem.FractureType.SPIRAL -> 6f + clampedSeverity * 3f
            RealisticBoneSystem.FractureType.COMMINUTED -> 8f + clampedSeverity * 2f
            else -> 5f + clampedSeverity * 2f
        }.coerceIn(0f, 10f)
        
        // Estimate healing time (in days)
        val baseHealingTime = when (fractureType) {
            RealisticBoneSystem.FractureType.STRESS -> 14f      // 2 weeks
            RealisticBoneSystem.FractureType.SIMPLE -> 42f      // 6 weeks
            RealisticBoneSystem.FractureType.SPIRAL -> 63f      // 9 weeks
            RealisticBoneSystem.FractureType.COMMINUTED -> 84f  // 12 weeks
            else -> 28f
        }
        
        val healingTime = baseHealingTime * (1f + clampedSeverity) * 
            (if (boneState.segment.age > 50) 1.5f else 1f) // Older people heal slower
        
        // Create new fracture
        val newFracture = ActiveFracture(
            fracturePoint = RealisticBoneSystem.FracturePoint(
                position = impact.position,
                severity = clampedSeverity,
                age = 0f,
                fractureType = fractureType
            ),
            timeCreated = globalTime,
            causedByImpact = impact,
            requiresSurgery = clampedSeverity > 0.7f || fractureType == RealisticBoneSystem.FractureType.COMMINUTED
        )
        
        return FractureResult(
            didBreak = true,
            fractureType = fractureType,
            severity = clampedSeverity,
            painLevel = painLevel,
            requiresImmediateTreatment = clampedSeverity > 0.6f,
            estimatedHealingTime = healingTime,
            newFractures = listOf(newFracture)
        )
    }
    
    fun update(deltaTime: Float) {
        globalTime += deltaTime
        
        // Update bone healing
        avatarBones.values.forEach { boneState ->
            boneState.activeFractures.removeAll { fracture ->
                fracture.healingProgress += boneState.healingRate * deltaTime
                
                if (fracture.healingProgress >= 1.0f) {
                    // Bone has healed
                    boneState.segment.previousInjuries.add(fracture.fracturePoint.copy(age = globalTime - fracture.timeCreated))
                    println("✅ Bone ${boneState.segment.name} has healed completely")
                    true
                } else {
                    false
                }
            }
            
            // Update bone health
            if (boneState.activeFractures.isEmpty() && boneState.currentHealth < 1.0f) {
                boneState.currentHealth += boneState.healingRate * deltaTime * 0.1f
                boneState.currentHealth = boneState.currentHealth.coerceAtMost(1.0f)
                
                if (boneState.currentHealth == 1.0f) {
                    boneState.isCurrentlyBroken = false
                }
            }
        }
    }
    
    fun getBoneHealth(avatarId: String, boneName: String): Float {
        return avatarBones["${avatarId}_${boneName}"]?.currentHealth ?: 1.0f
    }
    
    fun getTotalPainLevel(avatarId: String): Float {
        return avatarBones.entries
            .filter { it.key.startsWith(avatarId) }
            .map { (_, boneState) ->
                boneState.activeFractures.map { fracture ->
                    if (fracture.isPainful) {
                        (1f - fracture.healingProgress) * fracture.fracturePoint.severity * 3f
                    } else 0f
                }.sum()
            }.sum()
            .coerceAtMost(10f)
    }
    
    private fun getBoneTypeFromName(boneName: String): RealisticBoneSystem.BoneType {
        return when (boneName.lowercase()) {
            "skull" -> RealisticBoneSystem.BoneType.FLAT_BONE
            "left thigh", "right thigh", "left upper arm", "right upper arm",
            "left forearm", "right forearm", "left shin", "right shin" -> RealisticBoneSystem.BoneType.LONG_BONE
            "pelvis", "lumbar", "thoracic", "cervical" -> RealisticBoneSystem.BoneType.IRREGULAR_BONE
            "left hand", "right hand", "left foot", "right foot" -> RealisticBoneSystem.BoneType.SHORT_BONE
            else -> RealisticBoneSystem.BoneType.LONG_BONE
        }
    }
}