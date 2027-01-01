package com.wingedsheep.sdk.core

import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class Subtype(val value: String) {
    override fun toString(): String = value

    companion object {
        // Common creature types
        val ANGEL = Subtype("Angel")
        val APE = Subtype("Ape")
        val ARCHER = Subtype("Archer")
        val ASSASSIN = Subtype("Assassin")
        val ASSEMBLY_WORKER = Subtype("Assembly-Worker")
        val CITIZEN = Subtype("Citizen")
        val BEAR = Subtype("Bear")
        val BEAST = Subtype("Beast")
        val BERSERKER = Subtype("Berserker")
        val BIRD = Subtype("Bird")
        val CAT = Subtype("Cat")
        val CLERIC = Subtype("Cleric")
        val DEMON = Subtype("Demon")
        val DRAGON = Subtype("Dragon")
        val DRYAD = Subtype("Dryad")
        val ELEMENTAL = Subtype("Elemental")
        val ELF = Subtype("Elf")
        val FAERIE = Subtype("Faerie")
        val FISH = Subtype("Fish")
        val FROG = Subtype("Frog")
        val GOBLIN = Subtype("Goblin")
        val HORROR = Subtype("Horror")
        val HUMAN = Subtype("Human")
        val ILLUSION = Subtype("Illusion")
        val IMP = Subtype("Imp")
        val KITHKIN = Subtype("Kithkin")
        val INSECT = Subtype("Insect")
        val JELLYFISH = Subtype("Jellyfish")
        val KNIGHT = Subtype("Knight")
        val MONK = Subtype("Monk")
        val PIRATE = Subtype("Pirate")
        val RANGER = Subtype("Ranger")
        val RHINO = Subtype("Rhino")
        val ROGUE = Subtype("Rogue")
        val SCOUT = Subtype("Scout")
        val SERPENT = Subtype("Serpent")
        val SHAPESHIFTER = Subtype("Shapeshifter")
        val SOLDIER = Subtype("Soldier")
        val SORCERER = Subtype("Sorcerer")
        val SPIDER = Subtype("Spider")
        val SPIRIT = Subtype("Spirit")
        val WALL = Subtype("Wall")
        val WARLOCK = Subtype("Warlock")
        val WARRIOR = Subtype("Warrior")
        val WIZARD = Subtype("Wizard")
        val WURM = Subtype("Wurm")
        val ZOMBIE = Subtype("Zombie")

        // Additional creature types (alphabetical)
        val ADVISOR = Subtype("Advisor")
        val ALIEN = Subtype("Alien")
        val ALLY = Subtype("Ally")
        val ARCHON = Subtype("Archon")
        val ARTIFICER = Subtype("Artificer")
        val ATOG = Subtype("Atog")
        val AVATAR = Subtype("Avatar")
        val BARBARIAN = Subtype("Barbarian")
        val BARD = Subtype("Bard")
        val BASILISK = Subtype("Basilisk")
        val BAT = Subtype("Bat")
        val BOAR = Subtype("Boar")
        val CENTAUR = Subtype("Centaur")
        val CEPHALID = Subtype("Cephalid")
        val CHIMERA = Subtype("Chimera")
        val CONSTRUCT = Subtype("Construct")
        val CRAB = Subtype("Crab")
        val CROCODILE = Subtype("Crocodile")
        val CYCLOPS = Subtype("Cyclops")
        val DEMIGOD = Subtype("Demigod")
        val DETECTIVE = Subtype("Detective")
        val DEVIL = Subtype("Devil")
        val DINOSAUR = Subtype("Dinosaur")
        val DJINN = Subtype("Djinn")
        val DOCTOR = Subtype("Doctor")
        val DOG = Subtype("Dog")
        val DRAKE = Subtype("Drake")
        val DRUID = Subtype("Druid")
        val DWARF = Subtype("Dwarf")
        val EEL = Subtype("Eel")
        val EFREET = Subtype("Efreet")
        val ELDRAZI = Subtype("Eldrazi")
        val ELEPHANT = Subtype("Elephant")
        val ELK = Subtype("Elk")
        val ETERNAL = Subtype("Eternal")
        val FOX = Subtype("Fox")
        val FRACTAL = Subtype("Fractal")
        val FUNGUS = Subtype("Fungus")
        val GAMMA = Subtype("Gamma")
        val GARGOYLE = Subtype("Gargoyle")
        val GIANT = Subtype("Giant")
        val GNOME = Subtype("Gnome")
        val GOAT = Subtype("Goat")
        val GOD = Subtype("God")
        val GOLEM = Subtype("Golem")
        val GORGON = Subtype("Gorgon")
        val GREMLIN = Subtype("Gremlin")
        val GRIFFIN = Subtype("Griffin")
        val HALFLING = Subtype("Halfling")
        val HARPY = Subtype("Harpy")
        val HELLION = Subtype("Hellion")
        val HERO = Subtype("Hero")
        val HIPPO = Subtype("Hippo")
        val HOMUNCULUS = Subtype("Homunculus")
        val HORSE = Subtype("Horse")
        val HYDRA = Subtype("Hydra")
        val HYENA = Subtype("Hyena")
        val INCARNATION = Subtype("Incarnation")
        val INHUMAN = Subtype("Inhuman")
        val KAVU = Subtype("Kavu")
        val KIRIN = Subtype("Kirin")
        val KOBOLD = Subtype("Kobold")
        val KOR = Subtype("Kor")
        val KRAKEN = Subtype("Kraken")
        val KREE = Subtype("Kree")
        val LEVIATHAN = Subtype("Leviathan")
        val LIZARD = Subtype("Lizard")
        val MANTICORE = Subtype("Manticore")
        val MERCENARY = Subtype("Mercenary")
        val MERFOLK = Subtype("Merfolk")
        val MINION = Subtype("Minion")
        val MINOTAUR = Subtype("Minotaur")
        val MOONFOLK = Subtype("Moonfolk")
        val MOUNT = Subtype("Mount")
        val MOUSE = Subtype("Mouse")
        val MUTANT = Subtype("Mutant")
        val MYR = Subtype("Myr")
        val NIGHTMARE = Subtype("Nightmare")
        val NIGHTSTALKER = Subtype("Nightstalker")
        val NINJA = Subtype("Ninja")
        val NOBLE = Subtype("Noble")
        val NOMAD = Subtype("Nomad")
        val OCTOPUS = Subtype("Octopus")
        val OGRE = Subtype("Ogre")
        val OOZE = Subtype("Ooze")
        val ORC = Subtype("Orc")
        val ORGG = Subtype("Orgg")
        val OTTER = Subtype("Otter")
        val PANGOLIN = Subtype("Pangolin")
        val PEGASUS = Subtype("Pegasus")
        val PERFORMER = Subtype("Performer")
        val PHOENIX = Subtype("Phoenix")
        val PHYREXIAN = Subtype("Phyrexian")
        val PLANT = Subtype("Plant")
        val PRAETOR = Subtype("Praetor")
        val RAT = Subtype("Rat")
        val REBEL = Subtype("Rebel")
        val ROBOT = Subtype("Robot")
        val SALAMANDER = Subtype("Salamander")
        val SAMURAI = Subtype("Samurai")
        val SAPROLING = Subtype("Saproling")
        val SATYR = Subtype("Satyr")
        val SCARECROW = Subtype("Scarecrow")
        val SCIENTIST = Subtype("Scientist")
        val SHADE = Subtype("Shade")
        val SHAMAN = Subtype("Shaman")
        val SHARK = Subtype("Shark")
        val SKELETON = Subtype("Skeleton")
        val SKRULL = Subtype("Skrull")
        val SLIVER = Subtype("Sliver")
        val SNAKE = Subtype("Snake")
        val SPECTER = Subtype("Specter")
        val SPHINX = Subtype("Sphinx")
        val SPY = Subtype("Spy")
        val SQUIRREL = Subtype("Squirrel")
        val THOPTER = Subtype("Thopter")
        val THRULL = Subtype("Thrull")
        val TREEFOLK = Subtype("Treefolk")
        val TROLL = Subtype("Troll")
        val TURTLE = Subtype("Turtle")
        val UNICORN = Subtype("Unicorn")
        val VAMPIRE = Subtype("Vampire")
        val VEDALKEN = Subtype("Vedalken")
        val VILLAIN = Subtype("Villain")
        val WEREWOLF = Subtype("Werewolf")
        val WHALE = Subtype("Whale")
        val WOLF = Subtype("Wolf")
        val WOLVERINE = Subtype("Wolverine")
        val WRAITH = Subtype("Wraith")
        val YETI = Subtype("Yeti")

        // Basic land types
        val PLAINS = Subtype("Plains")
        val ISLAND = Subtype("Island")
        val SWAMP = Subtype("Swamp")
        val MOUNTAIN = Subtype("Mountain")
        val FOREST = Subtype("Forest")

        // Nonbasic land types
        val DESERT = Subtype("Desert")
        val GATE = Subtype("Gate")
        val CAVE = Subtype("Cave")

        // Enchantment subtypes
        val AURA = Subtype("Aura")
        val BACKGROUND = Subtype("Background")
        val CASE = Subtype("Case")
        val CLASS = Subtype("Class")
        val CURSE = Subtype("Curse")
        val ROLE = Subtype("Role")
        val ROOM = Subtype("Room")
        val SAGA = Subtype("Saga")

        // Spell (instant/sorcery) subtypes
        val ARCANE = Subtype("Arcane")
        val LESSON = Subtype("Lesson")

        // Artifact subtypes
        val EQUIPMENT = Subtype("Equipment")
        val FOOD = Subtype("Food")
        val FORTIFICATION = Subtype("Fortification")
        val LANDER = Subtype("Lander")
        val SPACECRAFT = Subtype("Spacecraft")
        val TREASURE = Subtype("Treasure")
        val VEHICLE = Subtype("Vehicle")

        // Battle subtypes (CR 205.3q). Every printed battle is a Siege (CR 310.12).
        val SIEGE = Subtype("Siege")

        // Planeswalker subtypes
        val AJANI = Subtype("Ajani")
        val JACE = Subtype("Jace")
        val LILIANA = Subtype("Liliana")
        val CHANDRA = Subtype("Chandra")
        val GARRUK = Subtype("Garruk")
        val NISSA = Subtype("Nissa")

        fun of(value: String): Subtype = Subtype(value)

        /**
         * Lookup index: lowercase name -> canonical creature type name.
         * Supports normalized lookup for names not covered by constants.
         */
        private val CREATURE_TYPE_LOOKUP: Map<String, String> by lazy {
            ALL_CREATURE_TYPES.associateBy { it.lowercase() }
        }

        /**
         * Resolve a creature type from a normalized (case-insensitive) name.
         * Returns the canonical Subtype if found in ALL_CREATURE_TYPES,
         * or creates one with Title Case if not (for forward-compatibility).
         *
         * Examples: "ooze" -> Subtype("Ooze"), "time lord" -> Subtype("Time Lord")
         */
        fun fromName(name: String): Subtype {
            val canonical = CREATURE_TYPE_LOOKUP[name.lowercase().trim()]
            if (canonical != null) return Subtype(canonical)
            // Not in official list — title-case it for consistency
            return Subtype(
                name.trim().split(" ", "-").joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercaseChar() }
                }
            )
        }

        /**
         * All basic land types. Used for type-changing effects like "is an Island"
         * which replace all existing land subtypes (Rule 305.7).
         */
        val ALL_BASIC_LAND_TYPES: Set<String> = setOf(
            "Plains", "Island", "Swamp", "Mountain", "Forest"
        )

        /**
         * All land types per comprehensive rules 205.3i — the basic ones plus Cave, Desert, Gate,
         * Lair, Locus, Mine, Planet, Power-Plant, Sphere, Tower, Town and Urza's. A land whose
         * subtype an effect *sets* loses every one of these it had (Rule 305.7), and "loses all
         * land types" strips exactly these, leaving any non-land subtypes (e.g. Dryad Arbor's Dryad).
         */
        val ALL_LAND_TYPES: Set<String> = ALL_BASIC_LAND_TYPES + setOf(
            "Cave", "Desert", "Gate", "Lair", "Locus", "Mine", "Planet", "Power-Plant", "Sphere",
            "Tower", "Town", "Urza's"
        )

        /**
         * Creature types that make a card, spell, or permanent an *outlaw*
         * (Outlaws of Thunder Junction). A card is an outlaw if it has one or
         * more of these subtypes; "outlaw" itself is not a creature type.
         *
         * Used to compose "outlaw" / "non-outlaw" filters via
         * [com.wingedsheep.sdk.scripting.GameObjectFilter.withAnyOfSubtypes] and
         * `notAnyOfSubtypes`, so future outlaw-matters cards reuse the same group.
         */
        val OUTLAW_TYPES: List<Subtype> = listOf(ASSASSIN, MERCENARY, PIRATE, ROGUE, WARLOCK)

        /** The five creature types that qualify a card, spell or permanent as a sea monster. */
        val SEA_MONSTER_TYPES: List<Subtype> = listOf(KRAKEN, LEVIATHAN, OCTOPUS, SERPENT, WHALE)

        /**
         * All official planeswalker types per comprehensive rules 205.3j, alphabetical — the options
         * of a "choose a planeswalker type" decision.
         */
        val ALL_PLANESWALKER_TYPES: List<String> = listOf(
            "Ajani", "Aminatou", "Angrath", "Arlinn", "Ashiok", "Bahamut", "Basri", "Bolas", "Calix",
            "Chandra", "Comet", "Dack", "Dakkon", "Daretti", "Davriel", "Dellian", "Dihada", "Domri",
            "Dovin", "Ellywick", "Elminster", "Elspeth", "Estrid", "Freyalise", "Garruk", "Gideon",
            "Grist", "Guff", "Huatli", "Jace", "Jared", "Jaya", "Jeska", "Kaito", "Karn", "Kasmina",
            "Kaya", "Kiora", "Koth", "Liliana", "Lolth", "Lukka", "Minsc", "Mordenkainen", "Nahiri",
            "Narset", "Niko", "Nissa", "Nixilis", "Oko", "Quintorius", "Ral", "Rowan", "Saheeli",
            "Samut", "Sarkhan", "Serra", "Sivitri", "Sorin", "Szat", "Tamiyo", "Tasha", "Teferi",
            "Teyo", "Tezzeret", "Tibalt", "Tyvar", "Ugin", "Urza", "Venser", "Vivien", "Vraska",
            "Vronos", "Will", "Windgrace", "Wrenn", "Xenagos", "Yanggu", "Yanling", "Zariel"
        )

        /**
         * All official creature types per comprehensive rules 205.3m.
         * Sorted alphabetically for presentation in choose-option decisions.
         */
        val ALL_CREATURE_TYPES: List<String> = listOf(
            "Advisor", "Aetherborn", "Alien", "Ally", "Angel", "Antelope", "Ape",
            "Archer", "Archon", "Armadillo", "Army", "Artificer", "Assassin",
            "Assembly-Worker", "Astartes", "Atog", "Aurochs", "Avatar", "Azra",
            "Badger", "Balloon", "Barbarian", "Bard", "Basilisk", "Bat", "Bear",
            "Beast", "Beaver", "Beeble", "Beholder", "Berserker", "Bird", "Bison",
            "Blinkmoth", "Boar", "Bringer", "Brushwagg",
            "Camarid", "Camel", "Capybara", "Caribou", "Carrier", "Cat", "Centaur",
            "Cephalid", "Child", "Chimera", "Citizen", "Cleric", "Clown",
            "Cockatrice", "Construct", "Coward", "Coyote", "Crab", "Crocodile",
            "C'tan", "Custodes", "Cyberman", "Cyclops",
            "Dalek", "Dauthi", "Demigod", "Demon", "Deserter", "Detective",
            "Devil", "Dinosaur", "Djinn", "Doctor", "Dog", "Dragon", "Drake",
            "Dreadnought", "Drix", "Drone", "Druid", "Dryad", "Dwarf",
            "Echidna", "Eel", "Efreet", "Egg", "Elder", "Eldrazi", "Elemental",
            "Elephant", "Elf", "Elk", "Employee", "Eternal", "Eye",
            "Faerie", "Ferret", "Fish", "Flagbearer", "Fox", "Fractal", "Frog",
            "Fungus",
            "Gamer", "Gamma", "Gargoyle", "Germ", "Giant", "Giraffe", "Gith", "Glimmer",
            "Gnoll", "Gnome", "Goat", "Goblin", "God", "Golem", "Gorgon", "Gorn",
            "Graveborn", "Gremlin", "Griffin", "Guest",
            "Hag", "Halfling", "Hamster", "Harpy", "Hedgehog", "Hellion", "Hero",
            "Hippo", "Hippogriff", "Homarid", "Homunculus", "Horror", "Horse",
            "Human", "Hydra", "Hyena",
            "Illusion", "Imp", "Incarnation", "Inhuman", "Inkling", "Inquisitor", "Insect",
            "Jackal", "Jellyfish", "Juggernaut",
            "Kangaroo", "Kavu", "Kirin", "Kithkin", "Klingon", "Knight", "Kobold", "Kor",
            "Kraken", "Kree",
            "Lamia", "Lammasu", "Leech", "Lemur", "Leviathan", "Lhurgoyf", "Licid",
            "Lizard", "Llama", "Lobster",
            "Manticore", "Masticore", "Mercenary", "Merfolk", "Metathran", "Minion",
            "Minotaur", "Mite", "Mole", "Monger", "Mongoose", "Monk", "Monkey",
            "Moogle", "Moonfolk", "Mount", "Mouse", "Mutant", "Myr", "Mystic",
            "Nautilus", "Necron", "Nephilim", "Nightmare", "Nightstalker", "Ninja",
            "Noble", "Noggle", "Nomad", "Nymph",
            "Octopus", "Officer", "Ogre", "Ooze", "Orb", "Orc", "Orgg", "Otter", "Ouphe", "Ox",
            "Oyster",
            "Pangolin", "Peasant", "Pegasus", "Pentavite", "Performer", "Pest",
            "Phelddagrif", "Phoenix", "Phyrexian", "Pilot", "Pincher", "Pirate",
            "Plant", "Platypus", "Porcupine", "Possum", "Praetor", "Primarch",
            "Prism", "Processor",
            "Qu",
            "Rabbit", "Raccoon", "Ranger", "Rat", "Rebel", "Reflection", "Rhino",
            "Rigger", "Robot", "Rogue",
            "Sable", "Salamander", "Samurai", "Sand", "Saproling", "Satyr",
            "Scarecrow", "Scientist", "Scion", "Scorpion", "Scout", "Sculpture",
            "Seal", "Serf", "Serpent", "Servo", "Shade", "Shaman", "Shapeshifter",
            "Shark", "Sheep", "Shi'ar", "Siren", "Skeleton", "Skrull", "Skunk", "Slith",
            "Sliver", "Sloth", "Slug", "Snail", "Snake", "Soldier", "Soltari",
            "Sorcerer", "Spawn", "Specter", "Spellshaper", "Sphinx", "Spider",
            "Spike", "Spirit", "Splinter", "Sponge", "Spy", "Squid", "Squirrel",
            "Starfish", "Surrakar", "Survivor", "Symbiote", "Synth",
            "Tentacle", "Tetravite", "Thalakos", "Thopter", "Thrull", "Tiefling",
            "Time Lord", "Toy", "Treefolk", "Trilobite", "Triskelavite", "Troll",
            "Turtle", "Tyranid",
            "Unicorn", "Utrom",
            "Vampire", "Varmint", "Vedalken", "Villain", "Volver", "Vulcan",
            "Wall", "Walrus", "Warlock", "Warrior", "Weasel", "Weird", "Werewolf",
            "Whale", "Wizard", "Wolf", "Wolverine", "Wombat", "Worm", "Wraith",
            "Wurm",
            "Yeti",
            "Zombie", "Zubera",
            // Star Trek (TRK) species and creature types.
            "Aenar", "Andorian", "Android", "Bajoran", "Betazoid", "Bolian", "Borg", "Brikar",
            "Caitian", "Cardassian", "Denobulan", "Edosian", "El-Aurian", "Excalbian", "Ferengi", "Hirogen",
            "Illyrian", "Jem'Hadar", "Kelpien", "Kwejian", "Lanthanite", "Medusan", "Melkotian",
            "Na'kuhl", "Ocampa", "Orion", "Q", "Romulan", "Talaxian", "Talosian", "Tamarian",
            "Tellarite", "Tholian", "Tosk", "Tribble", "Trill", "Vau-N'Akat", "Vorta", "Xindi"
        ).sorted()

        /** All artifact types per comprehensive rules 205.3g. */
        val ALL_ARTIFACT_TYPES: Set<String> = setOf(
            "Attraction", "Blood", "Bobblehead", "Book", "Clue", "Communicator", "Contraption", "Equipment", "Food",
            "Fortification", "Gold", "Heartwood", "Incubator", "Infinity", "Junk", "Lander", "Map",
            "Mutagen", "Powerstone", "Spacecraft", "Stone", "Treasure", "Vehicle", "Vibranium"
        )

        /** All enchantment types per comprehensive rules 205.3h. */
        val ALL_ENCHANTMENT_TYPES: Set<String> = setOf(
            "Aura", "Background", "Cartouche", "Case", "Class", "Curse", "Plan", "Role", "Room",
            "Rune", "Saga", "Shard", "Shrine"
        )

        /** All spell types (shared by instants and sorceries) per comprehensive rules 205.3k. */
        val ALL_SPELL_TYPES: Set<String> = setOf("Adventure", "Arcane", "Lesson", "Omen", "Trap")

        /** All battle types per comprehensive rules 205.3q. */
        val ALL_BATTLE_TYPES: Set<String> = setOf("Siege")

        private val CREATURE_TYPE_SET: Set<String> by lazy { ALL_CREATURE_TYPES.toSet() }
        private val PLANESWALKER_TYPE_SET: Set<String> by lazy { ALL_PLANESWALKER_TYPES.toSet() }

        /**
         * The card types a subtype is correlated with (CR 205.3) — the types whose subtype list it
         * belongs to. Creature types are shared by creatures and kindreds (205.3m), spell types by
         * instants and sorceries (205.3k). Empty for a string that is no official subtype, so callers
         * that prune on it leave unknown subtypes alone.
         */
        fun correlatedCardTypes(subtype: String): Set<CardType> = when (subtype) {
            in CREATURE_TYPE_SET -> CREATURE_AND_KINDRED
            in ALL_LAND_TYPES -> LAND_ONLY
            in ALL_ARTIFACT_TYPES -> ARTIFACT_ONLY
            in ALL_ENCHANTMENT_TYPES -> ENCHANTMENT_ONLY
            in PLANESWALKER_TYPE_SET -> PLANESWALKER_ONLY
            in ALL_SPELL_TYPES -> INSTANT_AND_SORCERY
            in ALL_BATTLE_TYPES -> BATTLE_ONLY
            else -> emptySet()
        }

        /** Whether [subtype] is one of the creature types (CR 205.3m). */
        fun isCreatureType(subtype: String): Boolean = subtype in CREATURE_TYPE_SET

        private val CREATURE_AND_KINDRED = setOf(CardType.CREATURE, CardType.KINDRED)
        private val LAND_ONLY = setOf(CardType.LAND)
        private val ARTIFACT_ONLY = setOf(CardType.ARTIFACT)
        private val ENCHANTMENT_ONLY = setOf(CardType.ENCHANTMENT)
        private val PLANESWALKER_ONLY = setOf(CardType.PLANESWALKER)
        private val INSTANT_AND_SORCERY = setOf(CardType.INSTANT, CardType.SORCERY)
        private val BATTLE_ONLY = setOf(CardType.BATTLE)
    }
}
