package com.skyrelics

/**
 * Phase 4: Claude Haiku - Rapid Testing
 * 
 * Fast validation suite for PersonalizedSkeletonGenerator
 * Tests multiple edge cases and Jeremy's actual measurements
 */
fun main() {
    println("⚡ RAPID TEST SUITE - PERSONALIZED SKELETON SYSTEM")
    println("=" .repeat(80))
    println("Phase 4: Claude Haiku - Fast iteration testing")
    println()
    
    var passedTests = 0
    var totalTests = 0
    
    // Test 1: Jeremy's Actual Measurements (Age 38, 1.75m, 80kg)
    println("🧪 TEST 1: Jeremy's Actual Biometrics")
    println("-" .repeat(80))
    totalTests++
    val jeremy = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 38,
        heightMeters = 1.75f,
        weightKg = 80f
    )
    
    // Validate bone dimensions are within expected ranges
    val jeremyFemurExpected = 726f  // ~41.5% of height
    val jeremyFemurActual = jeremy.boneDimensions.femurLength
    val jeremyFemurError = kotlin.math.abs(jeremyFemurActual - jeremyFemurExpected) / jeremyFemurExpected
    
    if (jeremyFemurError < 0.02f) {  // Within 2% tolerance
        println("✅ Femur length: ${jeremyFemurActual.toInt()}mm (expected ~${jeremyFemurExpected.toInt()}mm)")
        passedTests++
    } else {
        println("❌ Femur length: ${jeremyFemurActual.toInt()}mm (expected ~${jeremyFemurExpected.toInt()}mm) - ERROR: ${(jeremyFemurError * 100).toInt()}%")
    }
    
    println("   BMI: %.1f kg/m² - ${jeremy.buildType}".format(jeremy.bmi))
    println("   Skull: ${jeremy.boneDimensions.skullLength.toInt()}x${jeremy.boneDimensions.skullWidth.toInt()}mm")
    println("   Face Shape: ${jeremy.facialFeatures.faceShape}")
    println()
    
    // Test 2: Young Adult (Peak Bone Mass)
    println("🧪 TEST 2: Young Adult - Peak Bone Mass (Age 25)")
    println("-" .repeat(80))
    totalTests++
    val youngAdult = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 25,
        heightMeters = 1.80f,
        weightKg = 75f
    )
    
    // At age 25, should have maximum bone density
    val youngBone = youngAdult.skeleton.firstOrNull()
    if (youngBone != null) {
        val densityScore = BoneVisualizationAlgorithm.calculateBoneHealthScore(youngBone, 25)
        if (densityScore >= 85f) {
            println("✅ Bone health: ${densityScore.toInt()}/100 - Excellent for age 25")
            passedTests++
        } else {
            println("❌ Bone health: ${densityScore.toInt()}/100 - Expected >85 for peak age")
        }
    }
    println("   Build: ${youngAdult.buildType}")
    println("   Expected: Peak bone mass, no age-related degradation")
    println()
    
    // Test 3: Elderly Male (Osteoporotic Risk)
    println("🧪 TEST 3: Elderly Male - Osteoporotic Risk (Age 75)")
    println("-" .repeat(80))
    totalTests++
    val elderly = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 75,
        heightMeters = 1.70f,
        weightKg = 70f
    )
    
    val elderlyBone = elderly.skeleton.firstOrNull()
    if (elderlyBone != null) {
        val densityScore = BoneVisualizationAlgorithm.calculateBoneHealthScore(elderlyBone, 75)
        // At age 75, expect significant bone loss
        if (densityScore < 70f) {
            println("✅ Bone health: ${densityScore.toInt()}/100 - Age-appropriate degradation detected")
            passedTests++
        } else {
            println("⚠️  Bone health: ${densityScore.toInt()}/100 - Unexpectedly high for age 75")
        }
        
        // Test color visualization for osteoporosis detection
        val densityColor = BoneVisualizationAlgorithm.calculateBoneColor(
            elderlyBone,
            75,
            BoneVisualizationAlgorithm.VisualizationMode.DENSITY_HEATMAP
        )
        println("   Density Heatmap: R=${(densityColor.r * 100).toInt()}% (Red indicates low density)")
    }
    println()
    
    // Test 4: Female Post-Menopause (Accelerated Loss)
    println("🧪 TEST 4: Post-Menopausal Female (Age 55)")
    println("-" .repeat(80))
    totalTests++
    val postMenopause = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 55,
        heightMeters = 1.62f,
        weightKg = 65f
    )
    
    // Should estimate female gender from height/weight
    if (postMenopause.estimatedGender == MedicalGradeBoneSystem.Gender.FEMALE) {
        println("✅ Gender estimation: FEMALE (correct)")
        passedTests++
    } else {
        println("❌ Gender estimation: ${postMenopause.estimatedGender} (expected FEMALE)")
    }
    
    println("   Height: 1.62m, Weight: 65kg → Typical female proportions")
    println("   Expected: Accelerated bone loss (2.5%/year post-menopause)")
    println()
    
    // Test 5: Extreme Height (Very Tall)
    println("🧪 TEST 5: Extreme Height (2.0m - Basketball Player)")
    println("-" .repeat(80))
    totalTests++
    val tallPerson = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 28,
        heightMeters = 2.0f,
        weightKg = 95f
    )
    
    // Femur should scale proportionally
    val tallFemurExpected = 2000f * 0.415f  // 830mm
    val tallFemurActual = tallPerson.boneDimensions.femurLength
    if (kotlin.math.abs(tallFemurActual - tallFemurExpected) < 20f) {
        println("✅ Femur scales correctly: ${tallFemurActual.toInt()}mm (expected ~${tallFemurExpected.toInt()}mm)")
        passedTests++
    } else {
        println("❌ Femur scaling error: ${tallFemurActual.toInt()}mm vs ${tallFemurExpected.toInt()}mm")
    }
    println()
    
    // Test 6: Extreme Age (Centenarian)
    println("🧪 TEST 6: Centenarian (Age 100)")
    println("-" .repeat(80))
    totalTests++
    val centenarian = PersonalizedSkeletonGenerator.generateFromBiometrics(
        age = 100,
        heightMeters = 1.65f,
        weightKg = 60f
    )
    
    val oldestBone = centenarian.skeleton.firstOrNull()
    if (oldestBone != null) {
        val healthScore = BoneVisualizationAlgorithm.calculateBoneHealthScore(oldestBone, 100)
        // Should show severe osteoporosis
        if (healthScore < 50f) {
            println("✅ Bone health: ${healthScore.toInt()}/100 - Severe age-related loss (expected)")
            passedTests++
        } else {
            println("⚠️  Bone health: ${healthScore.toInt()}/100 - Higher than expected for age 100")
        }
    }
    println()
    
    // Test 7: Visualization Modes (All 5 Modes)
    println("🧪 TEST 7: Visualization Mode Testing")
    println("-" .repeat(80))
    totalTests++
    val testBone = jeremy.skeleton.first()
    var modesWorking = 0
    
    for (mode in BoneVisualizationAlgorithm.VisualizationMode.values()) {
        try {
            val color = BoneVisualizationAlgorithm.calculateBoneColor(testBone, jeremy.age, mode)
            println("   ✓ $mode: R=${(color.r * 100).toInt()}% G=${(color.g * 100).toInt()}% B=${(color.b * 100).toInt()}%")
            modesWorking++
        } catch (e: Exception) {
            println("   ✗ $mode: FAILED - ${e.message}")
        }
    }
    
    if (modesWorking == BoneVisualizationAlgorithm.VisualizationMode.values().size) {
        println("✅ All $modesWorking visualization modes working")
        passedTests++
    } else {
        println("❌ Only $modesWorking/${BoneVisualizationAlgorithm.VisualizationMode.values().size} modes working")
    }
    println()
    
    // Test 8: Performance Test (100 Skeleton Generations)
    println("🧪 TEST 8: Performance Benchmark")
    println("-" .repeat(80))
    totalTests++
    val startTime = System.currentTimeMillis()
    
    repeat(100) { i ->
        PersonalizedSkeletonGenerator.generateFromBiometrics(
            age = 20 + (i % 60),
            heightMeters = 1.5f + (i % 50) / 100f,
            weightKg = 50f + (i % 50)
        )
    }
    
    val elapsedTime = System.currentTimeMillis() - startTime
    val averageTime = elapsedTime / 100f
    
    if (averageTime < 50f) {  // Should be <50ms per skeleton
        println("✅ Performance: ${averageTime.toInt()}ms average (100 skeletons in ${elapsedTime}ms)")
        passedTests++
    } else {
        println("⚠️  Performance: ${averageTime.toInt()}ms average - Slower than target (<50ms)")
    }
    println()
    
    // Final Results
    println("=" .repeat(80))
    println("📊 RAPID TEST RESULTS")
    println("=" .repeat(80))
    println("   Tests Passed: $passedTests/$totalTests")
    println("   Success Rate: ${(passedTests * 100 / totalTests)}%")
    println()
    
    when {
        passedTests == totalTests -> {
            println("   ✅ ALL TESTS PASSED - System ready for production!")
            println("   🚀 Phase 4 Complete: Claude Haiku validated the system")
        }
        passedTests >= totalTests * 0.8 -> {
            println("   ✔️  MOSTLY PASSING - Minor issues detected")
            println("   ⏭️  Proceed to Phase 5 for production hardening")
        }
        else -> {
            println("   ❌ MULTIPLE FAILURES - Requires debugging")
            println("   🔧 Review failed tests before proceeding")
        }
    }
    
    println()
    println("=" .repeat(80))
    println("⚡ Phase 4 Testing Complete!")
    println("   Next: Phase 5 (GPT-4.1) - Production Readiness")
    println("=" .repeat(80))
}
