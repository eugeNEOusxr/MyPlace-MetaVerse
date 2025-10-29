plugins {
    kotlin("jvm") version "1.9.23"
    kotlin("plugin.serialization") version "1.9.23"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.skyrelics"
version = "1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions.jvmTarget = "21"
}

repositories {
    mavenCentral()
    maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots/") }
    maven { url = uri("https://oss.sonatype.org/content/repositories/releases/") }
}

dependencies {
    implementation("com.badlogicgames.gdx:gdx:1.12.1")
    implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:1.12.1")
    implementation("com.badlogicgames.gdx:gdx-platform:1.12.1:natives-desktop")
    
    // 3D Graphics support
    implementation("com.badlogicgames.gdx:gdx-bullet:1.12.1")
    implementation("com.badlogicgames.gdx:gdx-bullet-platform:1.12.1:natives-desktop")
    
    // Model loading and 3D assets
    implementation("com.badlogicgames.gdx:gdx-tools:1.12.1")
    
    // HTTP client for AI avatar services
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Ktor server for REST API
    implementation("io.ktor:ktor-server-core:2.3.6")
    implementation("io.ktor:ktor-server-netty:2.3.6")
    implementation("io.ktor:ktor-server-content-negotiation:2.3.6")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.6")
    implementation("io.ktor:ktor-server-auth:2.3.6")
    implementation("io.ktor:ktor-server-rate-limit:2.3.6")
    implementation("io.ktor:ktor-server-status-pages:2.3.6")
    implementation("io.ktor:ktor-server-cors:2.3.6")
    
    // Kotlinx serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
    
    // PostgreSQL driver
    implementation("org.postgresql:postgresql:42.7.0")
    implementation("com.zaxxer:HikariCP:5.1.0")
    
    // Exposed ORM
    implementation("org.jetbrains.exposed:exposed-core:0.44.1")
    implementation("org.jetbrains.exposed:exposed-dao:0.44.1")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.44.1")
    implementation("org.jetbrains.exposed:exposed-java-time:0.44.1")
    
    // Redis client
    implementation("io.lettuce:lettuce-core:6.3.0.RELEASE")
    
    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.11")
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")
}

application {
    mainClass.set("com.skyrelics.SimpleHubKt")
}

tasks.register<JavaExec>("runShootingRange") {
    mainClass.set("com.skyrelics.ShootingRangeKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runAnatomicalDemo") {
    mainClass.set("com.skyrelics.AnatomicalAvatarDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runBoneTest") {
    mainClass.set("com.skyrelics.BoneSystemTestKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runCompleteSkeleton") {
    mainClass.set("com.skyrelics.CompleteSkeletonTestKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runBotConfiguration") {
    mainClass.set("com.skyrelics.BotConfigurationDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runMedicalGrade") {
    mainClass.set("com.skyrelics.MedicalGradeDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runAIOrchestration") {
    mainClass.set("com.skyrelics.AIOrchestrationDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runAutomatedWorkflow") {
    mainClass.set("com.skyrelics.AutomatedWorkflowDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runPersonalizedSkeleton") {
    mainClass.set("com.skyrelics.PersonalizedSkeletonDemoKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runPersonalizedVisualizer") {
    group = "application"
    description = "Run PersonalizedSkeletonVisualizer demo"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.PersonalizedSkeletonVisualizerKt")
}

tasks.register<JavaExec>("runRapidTests") {
    group = "application"
    description = "Run Phase 4: Claude Haiku Rapid Testing Suite"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.RapidTestSuiteKt")
}

tasks.register<JavaExec>("runProduction") {
    group = "application"
    description = "Run Phase 5: GPT-4.1 Production Readiness System"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.ProductionSkeletonSystemKt")
}

tasks.register<JavaExec>("runAPIServer") {
    group = "application"
    description = "Run DQ Dating Skeleton API Server"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.api.SkeletonAPIServerKt")
}

tasks.register<JavaExec>("fetch3DModels") {
    group = "application"
    description = "Download high-resolution 3D anatomical models from medical databases"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.anatomy.AnatomicalAssetLoaderKt")
}

tasks.register<JavaExec>("generateProcedural3DBones") {
    group = "medical"
    description = "Generate medical-grade procedural 3D bone meshes"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.skyrelics.anatomy.Procedural3DBoneGeneratorKt")
}

tasks.register<JavaExec>("generateHeadlessBones") {
    group = "medical"
    description = "Generate 3D bone meshes without GPU (headless mode for API/batch)"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.myplace.core.anatomy.HeadlessProceduralBoneGeneratorKt")
}

// Shadow JAR configuration for Docker
tasks.shadowJar {
    archiveBaseName.set("dq-dating-api")
    archiveClassifier.set("all")
    archiveVersion.set("1.0.0")
    manifest {
        attributes["Main-Class"] = "com.skyrelics.api.SkeletonAPIServerKt"
    }
    mergeServiceFiles()
}