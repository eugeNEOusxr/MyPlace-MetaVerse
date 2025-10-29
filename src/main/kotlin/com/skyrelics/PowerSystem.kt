package com.skyrelics

import com.badlogic.gdx.graphics.Color

enum class PowerType {
    ELEMENTAL, PSYCHIC, PHYSICAL, MAGICAL, TECHNOLOGICAL, COSMIC, REALITY, DIVINE
}

enum class PowerRarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC, GODLIKE
}

data class Power(
    val name: String,
    val type: PowerType,
    val rarity: PowerRarity,
    val damage: Float,
    val range: Float,
    val cooldown: Float,
    val description: String,
    val color: Color,
    val knockbackForce: Float = 1f,
    val specialEffect: String = "",
    val moonKnockCapable: Boolean = false
) {
    fun getBalancedDamage(userLevel: Int): Float {
        val rarityMultiplier = when (rarity) {
            PowerRarity.COMMON -> 1f
            PowerRarity.UNCOMMON -> 1.2f
            PowerRarity.RARE -> 1.5f
            PowerRarity.EPIC -> 2f
            PowerRarity.LEGENDARY -> 3f
            PowerRarity.MYTHIC -> 5f
            PowerRarity.GODLIKE -> 10f
        }
        return damage * rarityMultiplier * (1f + userLevel * 0.1f)
    }
}

object PowerCatalog {
    val allPowers = listOf(
        // ELEMENTAL POWERS
        Power("Fireball", PowerType.ELEMENTAL, PowerRarity.COMMON, 25f, 50f, 1f, "Classic fire projectile", Color.RED),
        Power("Lightning Bolt", PowerType.ELEMENTAL, PowerRarity.UNCOMMON, 35f, 100f, 1.5f, "Electric chain attack", Color.YELLOW),
        Power("Ice Shard", PowerType.ELEMENTAL, PowerRarity.COMMON, 20f, 40f, 0.8f, "Freezing projectile", Color.CYAN),
        Power("Earth Spike", PowerType.ELEMENTAL, PowerRarity.UNCOMMON, 30f, 30f, 1.2f, "Ground eruption", Color.BROWN),
        Power("Wind Blade", PowerType.ELEMENTAL, PowerRarity.RARE, 40f, 80f, 1f, "Slicing air current", Color.WHITE),
        Power("Meteor", PowerType.ELEMENTAL, PowerRarity.EPIC, 100f, 200f, 5f, "Falling space rock", Color.ORANGE, 3f, "Crater", true),
        Power("Solar Flare", PowerType.ELEMENTAL, PowerRarity.LEGENDARY, 150f, 300f, 8f, "Concentrated sun energy", Color.GOLD, 5f, "Burn", true),
        
        // PSYCHIC POWERS
        Power("Telekinesis", PowerType.PSYCHIC, PowerRarity.UNCOMMON, 15f, 60f, 0.5f, "Move objects with mind", Color.PURPLE),
        Power("Mind Blast", PowerType.PSYCHIC, PowerRarity.RARE, 45f, 80f, 2f, "Mental shockwave", Color.MAGENTA),
        Power("Psychic Crush", PowerType.PSYCHIC, PowerRarity.EPIC, 80f, 120f, 3f, "Compress with thought", Color.VIOLET, 2f),
        Power("Telepathic Overload", PowerType.PSYCHIC, PowerRarity.LEGENDARY, 120f, 150f, 6f, "Fry opponent's brain", Color.PINK, 4f, "Stun", true),
        
        // PHYSICAL POWERS
        Power("Super Punch", PowerType.PHYSICAL, PowerRarity.COMMON, 30f, 10f, 0.8f, "Enhanced strength strike", Color.RED, 2f),
        Power("Sonic Boom", PowerType.PHYSICAL, PowerRarity.RARE, 60f, 100f, 2.5f, "Sound barrier break", Color.WHITE, 3f, "Shockwave"),
        Power("One Punch", PowerType.PHYSICAL, PowerRarity.MYTHIC, 999f, 15f, 10f, "Saitama's ultimate move", Color.YELLOW, 50f, "Instant KO", true),
        Power("Ultra Instinct", PowerType.PHYSICAL, PowerRarity.GODLIKE, 200f, 50f, 15f, "Perfect dodge & counter", Color.LIGHT_GRAY, 10f, "Auto-Counter", true),
        
        // MAGICAL POWERS
        Power("Magic Missile", PowerType.MAGICAL, PowerRarity.COMMON, 22f, 45f, 1f, "Arcane projectile", Color.BLUE),
        Power("Firaga", PowerType.MAGICAL, PowerRarity.RARE, 75f, 90f, 3f, "Explosive fire magic", Color.ORANGE, 2f, "Burn"),
        Power("Ultima", PowerType.MAGICAL, PowerRarity.LEGENDARY, 180f, 200f, 10f, "Ultimate spell", Color.WHITE, 6f, "Magic Explosion", true),
        Power("Reality Rift", PowerType.MAGICAL, PowerRarity.MYTHIC, 300f, 150f, 12f, "Tear in space-time", Color.BLACK, 15f, "Void", true),
        
        // TECHNOLOGICAL POWERS
        Power("Laser Beam", PowerType.TECHNOLOGICAL, PowerRarity.COMMON, 28f, 70f, 1.2f, "Focused light beam", Color.RED),
        Power("Plasma Cannon", PowerType.TECHNOLOGICAL, PowerRarity.RARE, 65f, 120f, 2.8f, "Superheated matter", Color.CYAN, 2f),
        Power("Railgun", PowerType.TECHNOLOGICAL, PowerRarity.EPIC, 95f, 250f, 4f, "Electromagnetic projectile", Color.BLUE, 4f, "Pierce"),
        Power("Death Star Laser", PowerType.TECHNOLOGICAL, PowerRarity.GODLIKE, 500f, 500f, 20f, "Planet destroyer", Color.GREEN, 100f, "Annihilation", true),
        
        // COSMIC POWERS
        Power("Galactic Spiral", PowerType.COSMIC, PowerRarity.EPIC, 110f, 180f, 5f, "Galaxy-shaped attack", Color.PURPLE, 3f, "Gravity Well"),
        Power("Black Hole", PowerType.COSMIC, PowerRarity.MYTHIC, 250f, 200f, 15f, "Gravitational singularity", Color.BLACK, 20f, "Suck In", true),
        Power("Big Bang", PowerType.COSMIC, PowerRarity.GODLIKE, 777f, 400f, 30f, "Universe creation energy", Color.WHITE, 999f, "Reality Reset", true),
        
        // REALITY POWERS
        Power("Time Stop", PowerType.REALITY, PowerRarity.LEGENDARY, 0f, 0f, 8f, "Freeze time briefly", Color.GOLD, 0f, "Time Freeze"),
        Power("Dimension Slash", PowerType.REALITY, PowerRarity.MYTHIC, 200f, 100f, 10f, "Cut through dimensions", Color.PURPLE, 8f, "Dimension Rift", true),
        Power("Existence Erasure", PowerType.REALITY, PowerRarity.GODLIKE, Float.MAX_VALUE, 50f, 60f, "Remove from reality", Color.WHITE, Float.MAX_VALUE, "Erase", true),
        
        // DIVINE POWERS
        Power("Divine Judgment", PowerType.DIVINE, PowerRarity.LEGENDARY, 140f, 150f, 7f, "Heaven's wrath", Color.GOLD, 5f, "Holy Light"),
        Power("God's Hand", PowerType.DIVINE, PowerRarity.MYTHIC, 333f, 100f, 18f, "Divine intervention", Color.WHITE, 25f, "Blessing/Curse", true),
        Power("Omnipotence", PowerType.DIVINE, PowerRarity.GODLIKE, Float.MAX_VALUE, Float.MAX_VALUE, 100f, "All-powerful", Color.WHITE, Float.MAX_VALUE, "Everything", true),
        
        // ANIME SPECIFIC POWERS
        Power("Kamehameha", PowerType.MAGICAL, PowerRarity.EPIC, 85f, 200f, 4f, "Turtle school technique", Color.BLUE, 4f, "Energy Wave", true),
        Power("Rasengan", PowerType.PHYSICAL, PowerRarity.RARE, 55f, 20f, 2f, "Spinning chakra sphere", Color.BLUE, 3f, "Spiral"),
        Power("Bankai", PowerType.MAGICAL, PowerRarity.LEGENDARY, 160f, 100f, 12f, "Soul reaper final form", Color.WHITE, 6f, "Power Surge"),
        Power("Gear Fifth", PowerType.PHYSICAL, PowerRarity.MYTHIC, 220f, 80f, 15f, "Rubber god awakening", Color.WHITE, 12f, "Cartoon Physics", true),
        Power("Domain Expansion", PowerType.MAGICAL, PowerRarity.LEGENDARY, 130f, 150f, 8f, "Cursed technique field", Color.BLACK, 5f, "Sure Hit"),
        
        // MEME/JOKE POWERS
        Power("Bonk", PowerType.PHYSICAL, PowerRarity.COMMON, 1f, 5f, 0.1f, "Dogecoin energy", Color.YELLOW, 0.1f, "Meme"),
        Power("Shaggy's Power", PowerType.REALITY, PowerRarity.GODLIKE, 420f, 69f, 1f, "Ultra Instinct Shaggy", Color.GREEN, 100f, "Scooby Snack", true),
    )
    
    fun getPowersByType(type: PowerType): List<Power> = allPowers.filter { it.type == type }
    fun getPowersByRarity(rarity: PowerRarity): List<Power> = allPowers.filter { it.rarity == rarity }
    fun getMoonKnockCapablePowers(): List<Power> = allPowers.filter { it.moonKnockCapable }
    fun getRandomPower(): Power = allPowers.random()
    fun getPowerByName(name: String): Power? = allPowers.find { it.name == name }
}