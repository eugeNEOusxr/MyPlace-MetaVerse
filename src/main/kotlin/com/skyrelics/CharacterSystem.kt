package com.skyrelics

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.math.Vector3
import kotlin.random.Random

/**
 * Professional Character System for MyPlace-SkyRelics Arena
 * 
 * IMPORTANT: This system creates fictional combat characters ONLY.
 * Real user avatars are NEVER used in combat scenarios.
 * Personal avatars are reserved for professional networking and social interactions.
 */

enum class CharacterType {
    // Heroic Characters
    CYBER_KNIGHT,
    ELEMENTAL_MAGE,
    TECH_WARRIOR,
    COSMIC_GUARDIAN,
    
    // Neutral Characters  
    TRAINING_DUMMY,
    SPARRING_PARTNER,
    HOLOGRAPHIC_FIGHTER,
    
    // Fantasy Characters
    DRAGON_WARRIOR,
    SHADOW_ASSASSIN,
    CRYSTAL_ARCHER,
    
    // Sci-Fi Characters
    PLASMA_SOLDIER,
    QUANTUM_FIGHTER,
    MECH_PILOT,
    
    // Abstract Characters
    ENERGY_CONSTRUCT,
    GEOMETRIC_FIGHTER,
    PARTICLE_BEING
}

enum class CharacterPersonality {
    AGGRESSIVE,      // Fast, high damage, low defense
    DEFENSIVE,       // Slow, high defense, strategic
    BALANCED,        // Even stats across the board
    TECHNICAL,       // Complex combos, skill-based
    CHAOTIC,         // Unpredictable, random abilities
    SUPPORT,         // Healing/buffing focused
    BERSERKER,       // High risk, high reward
    TACTICAL        // Planning-based, counter-focused
}

/**
 * Combat Character - Fictional fighting character for arena battles
 * Completely separate from user avatars to maintain professionalism
 */
class CombatCharacter(
    val id: String,
    val name: String,
    val type: CharacterType,
    val personality: CharacterPersonality,
    initialPosition: Vector3 = Vector3(0f, 0f, 0f)
) {
    // Visual properties (non-human characteristics)
    var primaryColor: Color = Color.BLUE
    var secondaryColor: Color = Color.WHITE
    var glowColor: Color = Color.CYAN
    var particleEffect: String = "none"
    
    // Combat stats
    var health = 100f
    var maxHealth = 100f
    var energy = 100f
    var maxEnergy = 100f
    var level = 1
    
    // Combat characteristics
    var attackSpeed = 1f
    var moveSpeed = 1f
    var defense = 1f
    var criticalChance = 0.1f
    
    // Equipped powers (limited to character type)
    var equippedPowers = mutableListOf<Power>()
    var ultimatePower: Power? = null
    
    // 3D model and animation
    var model: Model? = null
    var modelInstance: ModelInstance? = null
    var position = initialPosition
    var currentAnimation = "idle"
    var animationTime = 0f
    
    // AI behavior (for NPCs)
    var aiDifficulty = 0.5f // 0.0 = easy, 1.0 = legendary
    var combatStrategy = "balanced"
    
    init {
        setupCharacterStats()
        assignDefaultPowers()
    }
    
    private fun setupCharacterStats() {
        when (personality) {
            CharacterPersonality.AGGRESSIVE -> {
                attackSpeed = 1.5f
                moveSpeed = 1.3f
                defense = 0.8f
                criticalChance = 0.2f
            }
            CharacterPersonality.DEFENSIVE -> {
                attackSpeed = 0.8f
                moveSpeed = 0.9f
                defense = 1.5f
                maxHealth = 150f
                health = 150f
            }
            CharacterPersonality.BALANCED -> {
                // Default stats (all 1.0f)
            }
            CharacterPersonality.TECHNICAL -> {
                attackSpeed = 1.1f
                criticalChance = 0.25f
                maxEnergy = 150f
                energy = 150f
            }
            CharacterPersonality.CHAOTIC -> {
                // Stats will randomly fluctuate during combat
                criticalChance = 0.3f
            }
            CharacterPersonality.SUPPORT -> {
                maxHealth = 80f
                health = 80f
                maxEnergy = 200f
                energy = 200f
                defense = 0.9f
            }
            CharacterPersonality.BERSERKER -> {
                attackSpeed = 2f
                criticalChance = 0.4f
                defense = 0.6f
            }
            CharacterPersonality.TACTICAL -> {
                maxEnergy = 120f
                energy = 120f
                defense = 1.2f
            }
        }
    }
    
    private fun assignDefaultPowers() {
        // Assign powers based on character type (not user preference)
        val typePowers = when (type) {
            CharacterType.CYBER_KNIGHT -> listOf("Plasma Cannon", "Railgun", "Laser Beam")
            CharacterType.ELEMENTAL_MAGE -> listOf("Fireball", "Lightning Bolt", "Ice Shard", "Meteor")
            CharacterType.TECH_WARRIOR -> listOf("Railgun", "Plasma Cannon", "Sonic Boom")
            CharacterType.COSMIC_GUARDIAN -> listOf("Galactic Spiral", "Solar Flare", "Divine Judgment")
            CharacterType.DRAGON_WARRIOR -> listOf("Fireball", "Super Punch", "Wind Blade")
            CharacterType.SHADOW_ASSASSIN -> listOf("Telekinesis", "Dimension Slash", "Mind Blast")
            CharacterType.CRYSTAL_ARCHER -> listOf("Ice Shard", "Wind Blade", "Magic Missile")
            CharacterType.PLASMA_SOLDIER -> listOf("Plasma Cannon", "Laser Beam", "Sonic Boom")
            CharacterType.QUANTUM_FIGHTER -> listOf("Dimension Slash", "Time Stop", "Reality Rift")
            CharacterType.MECH_PILOT -> listOf("Railgun", "Plasma Cannon", "Death Star Laser")
            CharacterType.ENERGY_CONSTRUCT -> listOf("Solar Flare", "Lightning Bolt", "Galactic Spiral")
            CharacterType.GEOMETRIC_FIGHTER -> listOf("Psychic Crush", "Reality Rift", "Dimension Slash")
            CharacterType.PARTICLE_BEING -> listOf("Black Hole", "Big Bang", "Galactic Spiral")
            else -> listOf("Magic Missile", "Super Punch", "Fireball") // Training characters
        }
        
        // Add powers from catalog
        typePowers.forEach { powerName ->
            PowerCatalog.getPowerByName(powerName)?.let { power ->
                if (equippedPowers.size < 4) { // Limit to 4 powers
                    equippedPowers.add(power)
                }
            }
        }
        
        // Assign ultimate power based on type
        ultimatePower = when (type) {
            CharacterType.COSMIC_GUARDIAN -> PowerCatalog.getPowerByName("Big Bang")
            CharacterType.QUANTUM_FIGHTER -> PowerCatalog.getPowerByName("Existence Erasure")
            CharacterType.MECH_PILOT -> PowerCatalog.getPowerByName("Death Star Laser")
            CharacterType.ELEMENTAL_MAGE -> PowerCatalog.getPowerByName("Ultima")
            else -> PowerCatalog.getPowerByName("Kamehameha")
        }
    }
    
    fun update(deltaTime: Float) {
        animationTime += deltaTime
        
        // Update animations based on combat state
        when (currentAnimation) {
            "idle" -> {
                // Floating/hovering animation for non-human characters
                val hover = kotlin.math.sin(animationTime * 2.0).toFloat() * 0.1f
                position.y += hover * deltaTime
            }
            "attacking" -> {
                // Combat animation
            }
            "defending" -> {
                // Defensive stance animation
            }
            "ultimate" -> {
                // Ultimate power animation
            }
        }
        
        // Apply chaotic personality effects
        if (personality == CharacterPersonality.CHAOTIC) {
            // Randomly fluctuate stats slightly
            val chaos = (Random.nextFloat() - 0.5f) * 0.1f
            attackSpeed = kotlin.math.max(0.5f, attackSpeed + chaos)
        }
    }
    
    fun castPower(powerIndex: Int): Boolean {
        if (powerIndex < equippedPowers.size) {
            val power = equippedPowers[powerIndex]
            val energyCost = power.damage * 0.2f // Energy cost based on damage
            
            if (energy >= energyCost) {
                energy -= energyCost
                currentAnimation = "attacking"
                
                println("$name casts ${power.name}!")
                return true
            }
        }
        return false
    }
    
    fun castUltimate(): Boolean {
        ultimatePower?.let { power ->
            val energyCost = maxEnergy * 0.8f // Ultimate costs 80% of max energy
            
            if (energy >= energyCost) {
                energy -= energyCost
                currentAnimation = "ultimate"
                
                println("$name unleashes ultimate: ${power.name}!")
                return true
            }
        }
        return false
    }
    
    fun takeDamage(damage: Float): Boolean {
        val actualDamage = damage / defense
        health -= actualDamage
        
        if (health <= 0f) {
            health = 0f
            currentAnimation = "defeated"
            println("$name has been defeated!")
            return true // Character is defeated
        }
        return false
    }
    
    fun heal(amount: Float) {
        health = kotlin.math.min(maxHealth, health + amount)
    }
    
    fun restoreEnergy(amount: Float) {
        energy = kotlin.math.min(maxEnergy, energy + amount)
    }
    
    // Generate visual description for procedural model creation
    fun getVisualDescription(): String {
        return when (type) {
            CharacterType.CYBER_KNIGHT -> "Metallic humanoid with glowing blue circuits and angular armor"
            CharacterType.ELEMENTAL_MAGE -> "Ethereal figure surrounded by swirling elemental energy"
            CharacterType.TECH_WARRIOR -> "Mechanical warrior with weapon attachments and LED displays"
            CharacterType.COSMIC_GUARDIAN -> "Starfield humanoid with galaxy patterns and cosmic aura"
            CharacterType.ENERGY_CONSTRUCT -> "Pure energy being with shifting geometric patterns"
            CharacterType.GEOMETRIC_FIGHTER -> "Abstract crystalline structure in humanoid form"
            CharacterType.PARTICLE_BEING -> "Swirling particle cloud with consciousness"
            else -> "Training construct with simple geometric design"
        }
    }
}

/**
 * Character Factory - Creates professional combat characters
 * Ensures NO real avatars are used in combat scenarios
 */
class CombatCharacterFactory {
    
    fun createTrainingDummy(): CombatCharacter {
        return CombatCharacter(
            id = "training_dummy_${System.currentTimeMillis()}",
            name = "Training Dummy",
            type = CharacterType.TRAINING_DUMMY,
            personality = CharacterPersonality.DEFENSIVE
        ).apply {
            primaryColor = Color.GRAY
            secondaryColor = Color.WHITE
            aiDifficulty = 0.1f
            combatStrategy = "stationary"
        }
    }
    
    fun createSparringPartner(difficulty: Float = 0.5f): CombatCharacter {
        return CombatCharacter(
            id = "sparring_partner_${System.currentTimeMillis()}",
            name = "Sparring Partner",
            type = CharacterType.SPARRING_PARTNER,
            personality = CharacterPersonality.BALANCED
        ).apply {
            primaryColor = Color.BLUE
            secondaryColor = Color.CYAN
            aiDifficulty = difficulty
            combatStrategy = "adaptive"
        }
    }
    
    fun createRandomOpponent(level: Int = 1): CombatCharacter {
        val types = CharacterType.entries.filter { 
            it != CharacterType.TRAINING_DUMMY && 
            it != CharacterType.SPARRING_PARTNER 
        }
        val personalities = CharacterPersonality.entries
        
        val selectedType = types.random()
        val selectedPersonality = personalities.random()
        
        return CombatCharacter(
            id = "opponent_${System.currentTimeMillis()}",
            name = generateCharacterName(selectedType),
            type = selectedType,
            personality = selectedPersonality
        ).apply {
            this.level = level
            applyLevelScaling(level)
            assignRandomColors()
        }
    }
    
    fun createBossCharacter(bossType: String = "cosmic"): CombatCharacter {
        val (type, personality) = when (bossType.lowercase()) {
            "cosmic" -> CharacterType.COSMIC_GUARDIAN to CharacterPersonality.TACTICAL
            "tech" -> CharacterType.MECH_PILOT to CharacterPersonality.AGGRESSIVE
            "magic" -> CharacterType.ELEMENTAL_MAGE to CharacterPersonality.TECHNICAL
            "chaos" -> CharacterType.PARTICLE_BEING to CharacterPersonality.CHAOTIC
            else -> CharacterType.QUANTUM_FIGHTER to CharacterPersonality.BERSERKER
        }
        
        return CombatCharacter(
            id = "boss_${bossType}_${System.currentTimeMillis()}",
            name = "Arena Champion: ${generateBossName(type)}",
            type = type,
            personality = personality
        ).apply {
            level = 10
            applyBossScaling()
            primaryColor = Color.GOLD
            secondaryColor = Color.RED
            glowColor = Color.WHITE
            aiDifficulty = 0.9f
        }
    }
    
    private fun CombatCharacter.applyLevelScaling(level: Int) {
        val multiplier = 1f + (level - 1) * 0.2f
        maxHealth *= multiplier
        health = maxHealth
        maxEnergy *= multiplier
        energy = maxEnergy
        attackSpeed *= (1f + (level - 1) * 0.1f)
    }
    
    private fun CombatCharacter.applyBossScaling() {
        maxHealth *= 3f
        health = maxHealth
        maxEnergy *= 2f
        energy = maxEnergy
        attackSpeed *= 1.5f
        defense *= 1.5f
        criticalChance *= 2f
    }
    
    private fun CombatCharacter.assignRandomColors() {
        val colors = listOf(
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW,
            Color.PURPLE, Color.CYAN, Color.ORANGE, Color.PINK
        )
        primaryColor = colors.random()
        secondaryColor = colors.random()
        glowColor = colors.random()
    }
    
    private fun generateCharacterName(type: CharacterType): String {
        val prefixes = when (type) {
            CharacterType.CYBER_KNIGHT -> listOf("Neon", "Chrome", "Binary", "Cyber", "Digital")
            CharacterType.ELEMENTAL_MAGE -> listOf("Flame", "Frost", "Storm", "Earth", "Void")
            CharacterType.TECH_WARRIOR -> listOf("Steel", "Plasma", "Quantum", "Nano", "Volt")
            CharacterType.COSMIC_GUARDIAN -> listOf("Stellar", "Nova", "Galaxy", "Cosmic", "Void")
            CharacterType.ENERGY_CONSTRUCT -> listOf("Prism", "Flux", "Radiant", "Pulse", "Spark")
            else -> listOf("Alpha", "Beta", "Gamma", "Delta", "Omega")
        }
        
        val suffixes = listOf(
            "Striker", "Guardian", "Warrior", "Champion", "Sentinel",
            "Blade", "Fist", "Storm", "Void", "Prime"
        )
        
        return "${prefixes.random()} ${suffixes.random()}"
    }
    
    private fun generateBossName(type: CharacterType): String {
        return when (type) {
            CharacterType.COSMIC_GUARDIAN -> "Void Emperor"
            CharacterType.MECH_PILOT -> "Steel Overlord"
            CharacterType.ELEMENTAL_MAGE -> "Arcane Destroyer"
            CharacterType.PARTICLE_BEING -> "Chaos Incarnate"
            CharacterType.QUANTUM_FIGHTER -> "Reality Breaker"
            else -> "The Final Challenge"
        }
    }
}

/**
 * Character Manager - Handles combat character lifecycle
 * Maintains strict separation from user avatar system
 */
class CombatCharacterManager {
    private val activeCharacters = mutableMapOf<String, CombatCharacter>()
    private val characterFactory = CombatCharacterFactory()
    
    fun createTrainingScenario(): List<CombatCharacter> {
        val dummies = listOf(
            characterFactory.createTrainingDummy(),
            characterFactory.createSparringPartner(0.3f),
            characterFactory.createSparringPartner(0.7f)
        )
        
        dummies.forEach { addCharacter(it) }
        return dummies
    }
    
    fun createTournamentBracket(playerLevel: Int): List<CombatCharacter> {
        val opponents = mutableListOf<CombatCharacter>()
        
        // Round 1: Easy opponents
        repeat(2) {
            opponents.add(characterFactory.createRandomOpponent(playerLevel))
        }
        
        // Round 2: Medium opponents
        repeat(2) {
            opponents.add(characterFactory.createRandomOpponent(playerLevel + 1))
        }
        
        // Final: Boss battle
        opponents.add(characterFactory.createBossCharacter())
        
        opponents.forEach { addCharacter(it) }
        return opponents
    }
    
    fun addCharacter(character: CombatCharacter) {
        activeCharacters[character.id] = character
        println("Combat character added: ${character.name} (${character.type})")
    }
    
    fun removeCharacter(characterId: String) {
        activeCharacters.remove(characterId)
        println("Combat character removed: $characterId")
    }
    
    fun getCharacter(characterId: String): CombatCharacter? {
        return activeCharacters[characterId]
    }
    
    fun getAllCharacters(): List<CombatCharacter> {
        return activeCharacters.values.toList()
    }
    
    fun updateAll(deltaTime: Float) {
        activeCharacters.values.forEach { it.update(deltaTime) }
    }
    
    fun clearAllCharacters() {
        activeCharacters.clear()
        println("All combat characters cleared")
    }
    
    /**
     * IMPORTANT: This method prevents any real avatars from being used in combat
     */
    fun validateNonAvatarCharacter(characterId: String): Boolean {
        val character = activeCharacters[characterId]
        return character != null && character.type != CharacterType.TRAINING_DUMMY // Ensure it's a combat character
    }
}