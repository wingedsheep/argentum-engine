package com.wingedsheep.ai.engine.deck

import com.wingedsheep.sdk.core.Color
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class SetArchetypesTest : StringSpec({

    "Apocalypse pairs five enemy colour decks with the five three-colour Sanctuaries" {
        val synergies = requireNotNull(SetArchetypes.getForSet("apc"))
        synergies.setName shouldBe "Apocalypse"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Life and Discard" to setOf(Color.WHITE, Color.BLACK),
            "Dagger and Fire" to setOf(Color.BLUE, Color.RED),
            "Mana and Muscle" to setOf(Color.BLACK, Color.GREEN),
            "Charging In" to setOf(Color.RED, Color.WHITE),
            "Fliers and Saprolings" to setOf(Color.GREEN, Color.BLUE),
            "Dega Lifegain" to setOf(Color.WHITE, Color.BLACK, Color.RED),
            "Ceta Card Draw" to setOf(Color.BLUE, Color.RED, Color.GREEN),
            "Necra Attrition" to setOf(Color.BLACK, Color.GREEN, Color.WHITE),
            "Raka Air Force" to setOf(Color.RED, Color.WHITE, Color.BLUE),
            "Ana Assault" to setOf(Color.GREEN, Color.BLUE, Color.BLACK),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Planeshift pairs five allied gating creatures with the five three-color Charms" {
        val synergies = requireNotNull(SetArchetypes.getForSet("pls"))

        synergies.setName shouldBe "Planeshift"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Returning Fliers",
            "Empty Hands",
            "Land Pressure",
            "Kavu Assault",
            "Ambush and Rescue",
            "Protected Fliers",
            "Bounce and Discard",
            "Battlemage Recovery",
            "Saproling Reinforcements",
            "Domain and Draw",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLUE, Color.BLACK),
            setOf(Color.BLUE, Color.BLACK, Color.RED),
            setOf(Color.BLACK, Color.RED, Color.GREEN),
            setOf(Color.RED, Color.GREEN, Color.WHITE),
            setOf(Color.GREEN, Color.WHITE, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Conspiracy maps each colour pair to its gold uncommon" {
        val synergies = requireNotNull(SetArchetypes.getForSet("CNS"))
        synergies.setName shouldBe "Conspiracy"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Reanimation" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice" to setOf(Color.BLACK, Color.RED),
            "Hasty finishers" to setOf(Color.RED, Color.GREEN),
            "Parley tokens" to setOf(Color.GREEN, Color.WHITE),
            "Council votes" to setOf(Color.WHITE, Color.BLACK),
            "Dethrone" to setOf(Color.BLUE, Color.RED),
            "Morbid" to setOf(Color.BLACK, Color.GREEN),
            "Defenders" to setOf(Color.RED, Color.WHITE),
            "Matching names" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Conspiracy: Take the Crown maps each colour pair to its gold uncommon" {
        val synergies = requireNotNull(SetArchetypes.getForSet("CN2"))
        synergies.setName shouldBe "Conspiracy: Take the Crown"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Evasive monarch" to setOf(Color.WHITE, Color.BLUE),
            "Forced attacks" to setOf(Color.BLUE, Color.BLACK),
            "Punishing blocks" to setOf(Color.BLACK, Color.RED),
            "Melee" to setOf(Color.RED, Color.GREEN),
            "Token counters" to setOf(Color.GREEN, Color.WHITE),
            "Defend the throne" to setOf(Color.WHITE, Color.BLACK),
            "Spells and scry" to setOf(Color.BLUE, Color.RED),
            "Creature recursion" to setOf(Color.BLACK, Color.GREEN),
            "Wide attacks" to setOf(Color.RED, Color.WHITE),
            "Monstrosity" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Battlebond maps allied gold uncommons and enemy partner pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("BBD"))
        synergies.setName shouldBe "Battlebond"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Winged reinforcements" to setOf(Color.WHITE, Color.BLUE),
            "Bounce and discard" to setOf(Color.BLUE, Color.BLACK),
            "Warriors with haste" to setOf(Color.BLACK, Color.RED),
            "Dragon mana" to setOf(Color.RED, Color.GREEN),
            "Support and flight" to setOf(Color.GREEN, Color.WHITE),
            "Warrior tokens" to setOf(Color.WHITE, Color.BLACK),
            "Chakram volleys" to setOf(Color.BLUE, Color.RED),
            "Deathtouch counters" to setOf(Color.BLACK, Color.GREEN),
            "Tapping blockers" to setOf(Color.RED, Color.WHITE),
            "Weaver ramp" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Jumpstart maps its themes to ten colour pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("JMP"))
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Flying patrol" to setOf(Color.WHITE, Color.BLUE),
            "Milling" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice and drain" to setOf(Color.BLACK, Color.RED),
            "Fight for cards" to setOf(Color.RED, Color.GREEN),
            "Growing army" to setOf(Color.GREEN, Color.WHITE),
            "Life and counters" to setOf(Color.WHITE, Color.BLACK),
            "Spells and tempo" to setOf(Color.BLUE, Color.RED),
            "Graveyard value" to setOf(Color.BLACK, Color.GREEN),
            "Wide attacks" to setOf(Color.RED, Color.WHITE),
            "Big creatures and draw" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Modern Horizons maps each colour pair to its gold uncommon" {
        val synergies = requireNotNull(SetArchetypes.getForSet("MH1"))
        synergies.setName shouldBe "Modern Horizons"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Flicker" to setOf(Color.WHITE, Color.BLUE),
            "Ninjas" to setOf(Color.BLUE, Color.BLACK),
            "Goblins" to setOf(Color.BLACK, Color.RED),
            "Lands in the graveyard" to setOf(Color.RED, Color.GREEN),
            "Creature tokens" to setOf(Color.GREEN, Color.WHITE),
            "Changelings" to setOf(Color.WHITE, Color.BLACK),
            "Extra draws" to setOf(Color.BLUE, Color.RED),
            "Graveyard creatures" to setOf(Color.BLACK, Color.GREEN),
            "Slivers" to setOf(Color.RED, Color.WHITE),
            "Snow" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Modern Horizons 2 maps each colour pair to its gold uncommon" {
        val synergies = requireNotNull(SetArchetypes.getForSet("MH2"))
        synergies.setName shouldBe "Modern Horizons 2"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Affinity" to setOf(Color.WHITE, Color.BLUE),
            "Discard" to setOf(Color.BLUE, Color.BLACK),
            "Madness" to setOf(Color.BLACK, Color.RED),
            "Domain ramp" to setOf(Color.RED, Color.GREEN),
            "Outlast and proliferate" to setOf(Color.GREEN, Color.WHITE),
            "Reanimation" to setOf(Color.WHITE, Color.BLACK),
            "Delirium" to setOf(Color.BLUE, Color.RED),
            "Token sacrifice" to setOf(Color.BLACK, Color.GREEN),
            "Modular" to setOf(Color.RED, Color.WHITE),
            "Token conversion" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Darksteel has ten colour pairs built around artifacts and their answers" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dst"))
        synergies.setName shouldBe "Darksteel"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Equipment in the air" to setOf(Color.WHITE, Color.BLUE),
            "Evasive pressure" to setOf(Color.BLUE, Color.BLACK),
            "Modular sacrifice" to setOf(Color.BLACK, Color.RED),
            "Break through artifacts" to setOf(Color.RED, Color.GREEN),
            "Protected attackers" to setOf(Color.GREEN, Color.WHITE),
            "Steal their gear" to setOf(Color.WHITE, Color.BLACK),
            "Power out artifacts" to setOf(Color.BLUE, Color.RED),
            "Hold the ground" to setOf(Color.BLACK, Color.GREEN),
            "Equipment rush" to setOf(Color.RED, Color.WHITE),
            "Build a trampler" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Odyssey covers each colour pair with a graveyard or combat plan" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ody"))
        synergies.setName shouldBe "Odyssey"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Birds and tempo" to setOf(Color.WHITE, Color.BLUE),
            "Psychatog control" to setOf(Color.BLUE, Color.BLACK),
            "Removal and reach" to setOf(Color.BLACK, Color.RED),
            "Big attacks" to setOf(Color.RED, Color.GREEN),
            "Squirrel swarm" to setOf(Color.GREEN, Color.WHITE),
            "Sacrifice and recovery" to setOf(Color.WHITE, Color.BLACK),
            "Spells twice" to setOf(Color.BLUE, Color.RED),
            "Graveyard value" to setOf(Color.BLACK, Color.GREEN),
            "First strike and burn" to setOf(Color.RED, Color.WHITE),
            "Threshold and flashback" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Fifth Dawn has ten colour pairs built around artifacts and their answers" {
        val synergies = requireNotNull(SetArchetypes.getForSet("5dn"))
        synergies.setName shouldBe "Fifth Dawn"
        synergies.archetypes.map { it.name to it.colors.toSet() } shouldContainExactly listOf(
            "Double strike" to setOf(Color.WHITE, Color.BLUE),
            "Cheap artifacts" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice for damage" to setOf(Color.BLACK, Color.RED),
            "Clear the blockers" to setOf(Color.RED, Color.GREEN),
            "Sunburst attack" to setOf(Color.GREEN, Color.WHITE),
            "Fight in the air" to setOf(Color.WHITE, Color.BLACK),
            "Scry and burn" to setOf(Color.BLUE, Color.RED),
            "Count the artifacts" to setOf(Color.BLACK, Color.GREEN),
            "Move the gear" to setOf(Color.RED, Color.WHITE),
            "Five colours" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Visions follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("vis"))

        synergies.setName shouldBe "Visions"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Vigilant Fliers",
            "Spell Tax",
            "Land Denial",
            "Stampede",
            "Creature Combat",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Homelands pairs threats with support from each allied color" {
        val synergies = requireNotNull(SetArchetypes.getForSet("hml"))

        synergies.setName shouldBe "Homelands"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Serra’s Skies",
            "Sengir Control",
            "Ping and Punish",
            "Minotaur Assault",
            "Forest Patrol",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Alliances follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("all"))

        synergies.setName shouldBe "Alliances"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Air and Ambush",
            "Library Control",
            "Discard and Return",
            "Trample Rush",
            "Build a Band",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Mirage follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("mir"))

        synergies.setName shouldBe "Mirage"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Air Patrol",
            "Vanishing Fliers",
            "Burn and Flanking",
            "Survive the Twister",
            "Life Races",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Weatherlight follows five allied draft strategies" {
        val synergies = requireNotNull(SetArchetypes.getForSet("wth"))

        synergies.setName shouldBe "Weatherlight"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Air and Ground",
            "Graveyard Fuel",
            "Death Triggers",
            "Land Trades",
            "Combat Tricks",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Ice Age follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ice"))

        synergies.setName shouldBe "Ice Age"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Kjeldoran Skies",
            "Removal and Evasion",
            "Direct Damage",
            "Big Creatures",
            "Bands and Reinforcements",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Tempest follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("tmp"))

        synergies.setName shouldBe "Tempest"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Sky Patrol",
            "Shadow and Discard",
            "Sacrifice and Burn",
            "Wurms and Burn",
            "First Strike",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Exodus models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("exo"))

        synergies.setName shouldBe "Exodus"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Flying Patrol",
            "Shadow and Cards",
            "Discard for Damage",
            "Big Attackers",
            "Counters and Fliers",
            "Shadow Race",
            "Spell Recursion",
            "Graveyard Value",
            "Fast Reinforcements",
            "Creatures on Demand",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Stronghold follows the five allied gold uncommons" {
        val synergies = requireNotNull(SetArchetypes.getForSet("sth"))

        synergies.setName shouldBe "Stronghold"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Protected Flyers",
            "Evasion and Escape",
            "Sacrifice and Burn",
            "Pressure and Pump",
            "Damage Control",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Torment models all ten color pairs plus mono-black without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("tor"))

        synergies.setName shouldBe "Torment"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Swamps",
            "Guarded Fliers",
            "Early Threshold",
            "Nightmares",
            "Threshold Charge",
            "Protection from Black",
            "Flashback Removal",
            "Madness Burn",
            "Graveyard Returns",
            "Fliers and Fire",
            "Madness Creatures",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.BLACK),
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe
            mapOf("Nightmares" to listOf("Nightmare"))
    }

    "Judgment builds around green and white with a Bird deck in white and blue" {
        val synergies = requireNotNull(SetArchetypes.getForSet("jud"))

        synergies.setName shouldBe "Judgment"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Phantom Counters",
            "Birds",
            "Flying Bears",
            "Tokens and Burn",
            "Trample and First Strike",
            "Threshold Fliers",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.GREEN, Color.BLUE),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.BLUE, Color.BLACK),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe
            mapOf("Birds" to listOf("Bird"))
    }

    "Coldsnap pairs its allied gold uncommons with five enemy-color plans" {
        val synergies = requireNotNull(SetArchetypes.getForSet("csp"))

        synergies.setName shouldBe "Coldsnap"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Frozen Skies",
            "Snow Control",
            "Sacrifice and Recover",
            "Aurochs Stampede",
            "Growing Ranks",
            "Returning Martyrs",
            "Skred Tempo",
            "Snow Mana",
            "Surging Assault",
            "Deep Winter",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name } shouldContainExactly listOf("Aurochs Stampede")
    }

    "Urza's Legacy models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ulg"))

        synergies.setName shouldBe "Urza's Legacy"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Wings and Wards",
            "Echo Value",
            "Last Shots",
            "Trampling Rush",
            "Land Ambush",
            "Recurring Sacrifices",
            "Tap and Untap",
            "Squirrel Supply",
            "First Strike",
            "Open Mana",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Urza's Saga models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("usg"))

        synergies.setName shouldBe "Urza's Saga"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Air Patrol",
            "Cycling and Revival",
            "Goblins for the Ghoul",
            "Echo Attack",
            "Returning Auras",
            "Pestilence Control",
            "Crab and Study",
            "Graveyard Harvest",
            "First Strike",
            "Untapped Mana",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Prophecy models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("pcy"))

        synergies.setName shouldBe "Prophecy"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Flying Patrol",
            "Hand Pressure",
            "Finishing Blows",
            "Tapped Out",
            "Protected Growth",
            "Combat Taxes",
            "Clear the Way",
            "Graveyard Resources",
            "Last Land",
            "Rhystic Pressure",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Nemesis models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("nem"))

        synergies.setName shouldBe "Nemesis"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Flying Rebels",
            "Fading Fliers",
            "Repeatable Damage",
            "Laccolith Attacks",
            "Rebel Stampede",
            "Recruiting Rivals",
            "Open Skies",
            "Fading Sacrifices",
            "First Strike",
            "Second Wind",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Mercadian Masques models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("mmq"))

        synergies.setName shouldBe "Mercadian Masques"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Flying Rebels",
            "Mercenary Disruption",
            "Repeatable Removal",
            "Fast Giants",
            "Rebel Reinforcements",
            "Rival Recruiters",
            "Spellshaper Tempo",
            "Graveyard Recycling",
            "Wide Attacks",
            "Spare Lands",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Urza's Destiny models all ten color pairs without gold signposts" {
        val synergies = requireNotNull(SetArchetypes.getForSet("uds"))

        synergies.setName shouldBe "Urza's Destiny"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Enchanted Fliers",
            "Evasive Saboteurs",
            "Sacrifice Outlets",
            "Trample and Burn",
            "Growing Auras",
            "Death Triggers",
            "Tap and Attack",
            "Graveyard Value",
            "Goblin Assault",
            "Card Advantage",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Rise of the Eldrazi models seven colour-pair plans from its mechanics, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("roe"))

        synergies.setName shouldBe "Rise of the Eldrazi"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Level Up Fliers",
            "Rebound Control",
            "Spawn Sacrifice",
            "Eldrazi Ramp",
            "Totem Armor Auras",
            "Spells Tempo",
            "Spawn Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Magic 2011 models seven colour-pair plans, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m11"))

        synergies.setName shouldBe "Magic 2011"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Mill Control",
            "Aggro",
            "Big Creatures",
            "Auras Midrange",
            "Burn Tempo",
            "Graveyard Value",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Magic 2012 models seven colour-pair plans, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m12"))

        synergies.setName shouldBe "Magic 2012"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Control",
            "Bloodthirst Aggro",
            "Big Creatures",
            "Hexproof Auras",
            "Illusion Tempo",
            "Graveyard Value",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Jumpstart 2022 exposes ten supported color-pair plans" {
        val synergies = requireNotNull(SetArchetypes.getForSet("j22"))

        synergies.setName shouldBe "Jumpstart 2022"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Blink Value",
            "Draw and Attrition",
            "Sacrifice and Raid",
            "Ferocious Ramp",
            "Counters and Tokens",
            "Life Gain and Drain",
            "Spells and Cycling",
            "Morbid Recursion",
            "Equipment Aggro",
            "Ramp and Big Spells",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
    }

    "Conflux exposes its five shard archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("con"))

        synergies.setName shouldBe "Conflux"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Bant Exalted",
            "Esper Artifacts",
            "Grixis Control",
            "Jund Sacrifice",
            "Naya Domain",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.GREEN, Color.WHITE, Color.BLUE),
            setOf(Color.WHITE, Color.BLUE, Color.BLACK),
            setOf(Color.BLUE, Color.BLACK, Color.RED),
            setOf(Color.BLACK, Color.RED, Color.GREEN),
            setOf(Color.RED, Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Alara Reborn exposes its five shard archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("arb"))

        synergies.setName shouldBe "Alara Reborn"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Bant Exalted",
            "Esper Artifacts",
            "Grixis Control",
            "Jund Cascade",
            "Naya Giants",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.GREEN, Color.WHITE, Color.BLUE),
            setOf(Color.WHITE, Color.BLUE, Color.BLACK),
            setOf(Color.BLUE, Color.BLACK, Color.RED),
            setOf(Color.BLACK, Color.RED, Color.GREEN),
            setOf(Color.RED, Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Fate Reforged exposes its five clan wedge archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("frf"))

        synergies.setName shouldBe "Fate Reforged"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Abzan Bolster",
            "Jeskai Prowess",
            "Sultai Delve",
            "Mardu Dash",
            "Temur Ferocious",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLACK, Color.GREEN),
            setOf(Color.BLUE, Color.RED, Color.WHITE),
            setOf(Color.BLACK, Color.GREEN, Color.BLUE),
            setOf(Color.RED, Color.WHITE, Color.BLACK),
            setOf(Color.GREEN, Color.BLUE, Color.RED),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Dragons of Tarkir exposes its five dragonlord-clan signpost archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dtk"))

        synergies.setName shouldBe "Dragons of Tarkir"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Dromoka Counters",
            "Ojutai Spells",
            "Silumgar Exploit",
            "Kolaghan Dash",
            "Atarka Formidable",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Magic 2013 exposes seven colour-pair plans built on its mechanics, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m13"))

        synergies.setName shouldBe "Magic 2013"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Exalted Knights",
            "Control",
            "Aggro",
            "Big Creatures",
            "Exalted Auras",
            "Spells",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.BLUE, Color.RED),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Theros exposes its ten gold-uncommon signposts, only the Minotaurs tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ths"))

        synergies.setName shouldBe "Theros"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Heroic Fliers",
            "Control",
            "Minotaur Aggro",
            "Monstrous Beats",
            "Heroic Counters",
            "Devotion Drain",
            "Spells",
            "Graveyard Value",
            "Heroic Aggro",
            "Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly
            listOf("Minotaur Aggro" to listOf("Minotaur"))
    }

    "Born of the Gods exposes its five allied gold-uncommon signposts, only the Minotaurs tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("bng"))

        synergies.setName shouldBe "Born of the Gods"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Heroic Fliers",
            "Inspired Attrition",
            "Minotaur Aggro",
            "Tribute Monsters",
            "Heroic Counters",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly
            listOf("Minotaur Aggro" to listOf("Minotaur"))
    }

    "Magic 2015 models ten colour-pair archetypes from its mechanics, none of them tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m15"))

        synergies.setName shouldBe "Magic 2015"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Control",
            "Intimidate Aggro",
            "Big Creatures",
            "Convoke Tokens",
            "Lifegain",
            "Artifacts",
            "Graveyard Value",
            "Auras",
            "Enters Value",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Magic Origins exposes its ten signpost colour-pair archetypes, one of them Elf tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ori"))

        synergies.setName shouldBe "Magic Origins"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Spell Mastery Control",
            "Sacrifice",
            "Lands Ramp",
            "Renown",
            "Enchantments",
            "Artifacts",
            "Elves",
            "Aggro",
            "Flash Tempo",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly listOf(
            "Elves" to listOf("Elf"),
        )
    }

    "Battle for Zendikar exposes its ten signpost colour-pair archetypes, three of them Ally tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("bfz"))

        synergies.setName shouldBe "Battle for Zendikar"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Awaken Control",
            "Ingest Processors",
            "Colorless Aggro",
            "Landfall",
            "Allies Go-Wide",
            "Allies Drain",
            "Devoid Spells",
            "Eldrazi Scion Ramp",
            "Allies Aggro",
            "Converge Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly listOf(
            "Allies Go-Wide" to listOf("Ally"),
            "Allies Drain" to listOf("Ally"),
            "Allies Aggro" to listOf("Ally"),
        )
    }

    "Amonkhet exposes its ten signpost colour-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("akh"))

        synergies.setName shouldBe "Amonkhet"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Embalm Fliers",
            "Cycling Control",
            "-1/-1 Aggro",
            "Exert Beatdown",
            "Exert Go-Wide",
            "Zombies",
            "Spells",
            "-1/-1 Counters",
            "Attack Aggro",
            "Cycling Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly listOf(
            "Zombies" to listOf("Zombie"),
        )
    }

    "Kaladesh exposes its ten signpost colour-pair archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("kld"))

        synergies.setName shouldBe "Kaladesh"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Artifact Control",
            "Artifact Aggro",
            "Energy Aggro",
            "Go Wide",
            "Artifact Recursion",
            "Thopter Energy",
            "+1/+1 Counters",
            "Vehicles",
            "Energy Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() } shouldBe emptyList()
    }

    "Aether Revolt exposes its ten signpost colour-pair archetypes, none tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("aer"))

        synergies.setName shouldBe "Aether Revolt"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers Tempo",
            "Artifact Control",
            "Artifact Aggro",
            "Big Stompy",
            "Revolt Value",
            "Revolt Sacrifice",
            "Improvise Thopters",
            "+1/+1 Counters",
            "Vehicles",
            "Energy Value",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() } shouldBe emptyList()
    }

    "Ixalan exposes its ten colour-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("xln"))

        synergies.setName shouldBe "Ixalan"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers Tempo",
            "Pirate Treasure",
            "Pirate Raiders",
            "Dinosaur Stompy",
            "Dinosaur Toughness",
            "Vampire Lifegain",
            "Pirate Spells",
            "Explore Value",
            "Sky Aggro",
            "Merfolk Explore",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.creatureTypes.single() } shouldContainExactly listOf(
            "Pirate", "Pirate", "Dinosaur", "Dinosaur", "Vampire", "Pirate", "Merfolk",
        )
    }

    "Rivals of Ixalan exposes its ten signpost colour pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("rix"))

        synergies.setName shouldBe "Rivals of Ixalan"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Ascend Flyers",
            "Pirate Ascend",
            "Pirate Raiders",
            "Dinosaur Stompy",
            "Dinosaur Ramp",
            "Vampire Lifegain",
            "Pirate Tempo",
            "Graveyard Value",
            "Dinosaur Aggro",
            "Merfolk Counters",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.creatureTypes.single() } shouldContainExactly listOf(
            "Pirate", "Pirate", "Dinosaur", "Dinosaur", "Vampire", "Pirate", "Dinosaur", "Merfolk",
        )
    }

    "Hour of Devastation exposes its ten signpost colour pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("hou"))

        synergies.setName shouldBe "Hour of Devastation"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Aftermath Fliers",
            "Discard Control",
            "Graveyard Aggro",
            "Desert Ramp",
            "Go-Wide Aggro",
            "Zombie Attackers",
            "Spells Prowess",
            "-1/-1 Counters",
            "Exert Aggro",
            "Card Draw Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.creatureTypes.single() } shouldContainExactly listOf("Zombie")
    }

    "War of the Spark exposes its ten signpost colour pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("war"))

        synergies.setName shouldBe "War of the Spark"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Amass Control",
            "Amass Sacrifice",
            "Big Power Aggro",
            "Proliferate Counters",
            "Drain Midrange",
            "Spells Amass",
            "Deathtouch Value",
            "Heroic Aggro",
            "Proliferate Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.RED, Color.WHITE),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Legends exposes its five allied gold-legend pairs" {
        val synergies = requireNotNull(SetArchetypes.getForSet("leg"))

        synergies.setName shouldBe "Legends"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Banding Skies",
            "Legendary Control",
            "Landwalk Aggro",
            "Rampage Stompy",
            "Legendary Midrange",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
    }

    "Dominaria United exposes all ten limited color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dmu"))

        synergies.setName shouldBe "Dominaria United"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spells Tempo",
            "Spells Recursion",
            "Sacrifice Aggro",
            "Domain Stompy",
            "Tokens",
            "Sacrifice Drain",
            "Spells Aggro",
            "Lands Graveyard",
            "Power Aggro",
            "Domain Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
    }

    "The Brothers' War exposes all ten limited color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("bro"))

        synergies.setName shouldBe "The Brothers' War"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Soldiers",
            "Card Draw",
            "Artifact Sacrifice",
            "Powerstone Ramp",
            "Artifact Counters",
            "Small Recursion",
            "Noncreature Spells",
            "Creatures Die",
            "Go-Wide Aggro",
            "Big Artifacts",
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
        synergies.archetypes.single { it.name == "Soldiers" }.creatureTypes shouldContainExactly listOf("Soldier")
    }

    "Wilds of Eldraine exposes all ten limited color-pair archetypes" {
        val woe = SetArchetypes.getForSet("woe")

        woe?.setName shouldBe "Wilds of Eldraine"
        woe?.archetypes?.map { it.name } shouldContainExactly listOf(
            "Tap Tempo",
            "Faeries",
            "Rats",
            "Ferocious Stompy",
            "Enchanted Creatures",
            "Bargain",
            "Spells",
            "Food",
            "Celebration Aggro",
            "Big Spells",
        )
        woe?.archetypes?.map { it.colors.toSet() }?.toSet() shouldBe ALL_COLOR_PAIRS
    }

    "The Lost Caverns of Ixalan exposes all ten limited color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("lci"))

        synergies.setName shouldBe "The Lost Caverns of Ixalan"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Crafted Artifacts",
            "Descend Control",
            "Descend Aggro",
            "Dinosaurs",
            "Modified Go-Wide",
            "Vampire Sacrifice",
            "Pirate Artifacts",
            "Deep Descend",
            "Tap Midrange",
            "Merfolk Explore",
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
    }

    "The Lost Caverns of Ixalan typal archetypes carry creature type hints" {
        val archetypes = SetArchetypes.getForSet("LCI")!!.archetypes.associateBy { it.name }

        archetypes.getValue("Dinosaurs").creatureTypes shouldContainExactly listOf("Dinosaur")
        archetypes.getValue("Vampire Sacrifice").creatureTypes shouldContainExactly listOf("Vampire")
        archetypes.getValue("Pirate Artifacts").creatureTypes shouldContainExactly listOf("Pirate")
        archetypes.getValue("Merfolk Explore").creatureTypes shouldContainExactly listOf("Merfolk")
    }

    "Aetherdrift exposes all ten two-color limited archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dft"))

        synergies.setName shouldBe "Aetherdrift"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Artifact Value",
            "Artifact Bleeder",
            "Max Speed Aggro",
            "Exhaust Midrange",
            "Vehicles and Mounts Midrange",
            "Max Speed Attrition",
            "Discard Aggro",
            "Graveyard",
            "Vehicles and Mounts Aggro",
            "Exhaust Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
    }

    "Scars of Mirrodin models all ten colour pairs from its mechanics (no gold signposts)" {
        val synergies = requireNotNull(SetArchetypes.getForSet("SOM"))

        synergies.setName shouldBe "Scars of Mirrodin"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Metalcraft Flyers",
            "Infect Control",
            "Artifact Sacrifice",
            "Artifact Smash",
            "Mirran Beatdown",
            "Equipment Aggro",
            "Metalcraft Tempo",
            "Infect Aggro",
            "Artifact Aggro",
            "Proliferate",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Mirrodin Besieged models all ten colour pairs from its mechanics (no gold signposts)" {
        val synergies = requireNotNull(SetArchetypes.getForSet("MBS"))

        synergies.setName shouldBe "Mirrodin Besieged"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Metalcraft Flyers",
            "Infect Control",
            "Artifact Sacrifice",
            "Ramp Beatdown",
            "Mirran Midrange",
            "Living Weapon",
            "Metalcraft Tempo",
            "Infect Midrange",
            "Battle Cry Aggro",
            "Proliferate",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "New Phyrexia models all ten colour pairs from its mechanics (no gold signposts)" {
        val synergies = requireNotNull(SetArchetypes.getForSet("NPH"))

        synergies.setName shouldBe "New Phyrexia"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Splicer Flyers",
            "Infect Flyers",
            "Sacrifice",
            "Ramp Beatdown",
            "Splicer Golems",
            "Life Drain",
            "Proliferate Spells",
            "Infect Midrange",
            "Phyrexian Aggro",
            "Evasive Infect",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Innistrad Remastered exposes all ten two-color draft archetypes" {
        val synergies = SetArchetypes.getForSet("inr")

        synergies?.setName shouldBe "Innistrad Remastered"
        synergies?.archetypes?.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
    }

    "Innistrad Remastered tribal archetypes carry creature type hints" {
        val archetypes = SetArchetypes.getForSet("INR")!!.archetypes.associateBy { it.name }

        archetypes.getValue("Spirits Tempo").creatureTypes shouldContainExactly listOf("Spirit")
        archetypes.getValue("Zombies").creatureTypes shouldContainExactly listOf("Zombie")
        archetypes.getValue("Vampires / Madness").creatureTypes shouldContainExactly listOf("Vampire")
        archetypes.getValue("Werewolves").creatureTypes shouldContainExactly listOf("Werewolf", "Wolf")
        archetypes.getValue("Humans / Tokens").creatureTypes shouldContainExactly listOf("Human")
    }

    "Innistrad Remastered archetypes can be matched by deck colors" {
        SetArchetypes.getMatchingArchetypes("INR", setOf(Color.WHITE, Color.BLUE))
            .map { it.name } shouldContainExactly listOf("Spirits Tempo")
    }
    "Streets of New Capenna exposes its five families and five allied-pair archetypes" {
        val synergies = SetArchetypes.getForSet("SNC")!!

        synergies.setName shouldBe "Streets of New Capenna"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Brokers" to setOf(Color.WHITE, Color.BLUE, Color.GREEN),
            "Obscura" to setOf(Color.WHITE, Color.BLUE, Color.BLACK),
            "Maestros" to setOf(Color.BLUE, Color.BLACK, Color.RED),
            "Riveteers" to setOf(Color.BLACK, Color.RED, Color.GREEN),
            "Cabaretti" to setOf(Color.RED, Color.GREEN, Color.WHITE),
            "Counters Flyers" to setOf(Color.WHITE, Color.BLUE),
            "Graveyard Value" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice" to setOf(Color.BLACK, Color.RED),
            "Treasure Ramp" to setOf(Color.RED, Color.GREEN),
            "Citizens" to setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.single { it.name == "Citizens" }.creatureTypes shouldContainExactly listOf("Citizen")
    }

    "Throne of Eldraine exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("ELD")!!

        synergies.setName shouldBe "Throne of Eldraine"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Artifacts & Enchantments" to setOf(Color.WHITE, Color.BLUE),
            "Mill Control" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice Knights" to setOf(Color.BLACK, Color.RED),
            "Non-Humans" to setOf(Color.RED, Color.GREEN),
            "Adventures" to setOf(Color.GREEN, Color.WHITE),
            "Knights" to setOf(Color.WHITE, Color.BLACK),
            "Draw Two" to setOf(Color.BLUE, Color.RED),
            "Food" to setOf(Color.BLACK, Color.GREEN),
            "Knights Aggro" to setOf(Color.RED, Color.WHITE),
            "Ramp" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name } shouldContainExactly
            listOf("Sacrifice Knights", "Knights", "Knights Aggro")
    }

    "Guilds of Ravnica exposes one archetype per guild" {
        val synergies = SetArchetypes.getForSet("GRN")!!

        synergies.setName shouldBe "Guilds of Ravnica"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Boros Mentor" to setOf(Color.WHITE, Color.RED),
            "Dimir Surveil" to setOf(Color.BLUE, Color.BLACK),
            "Golgari Undergrowth" to setOf(Color.BLACK, Color.GREEN),
            "Izzet Spells" to setOf(Color.BLUE, Color.RED),
            "Selesnya Convoke" to setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Ravnica Allegiance exposes one archetype per guild" {
        val synergies = SetArchetypes.getForSet("RNA")!!

        synergies.setName shouldBe "Ravnica Allegiance"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Azorius Addendum" to setOf(Color.WHITE, Color.BLUE),
            "Orzhov Afterlife" to setOf(Color.WHITE, Color.BLACK),
            "Rakdos Spectacle" to setOf(Color.BLACK, Color.RED),
            "Gruul Riot" to setOf(Color.RED, Color.GREEN),
            "Simic Adapt" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Shards of Alara exposes one archetype per shard" {
        val synergies = SetArchetypes.getForSet("ALA")!!

        synergies.setName shouldBe "Shards of Alara"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Bant Exalted" to setOf(Color.GREEN, Color.WHITE, Color.BLUE),
            "Esper Artifacts" to setOf(Color.WHITE, Color.BLUE, Color.BLACK),
            "Grixis Unearth" to setOf(Color.BLUE, Color.BLACK, Color.RED),
            "Jund Devour" to setOf(Color.BLACK, Color.RED, Color.GREEN),
            "Naya Big Creatures" to setOf(Color.RED, Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Time Spiral's only gold uncommons are Slivers, so it models seven colour pairs from its mechanics" {
        val synergies = SetArchetypes.getForSet("TSP")!!

        synergies.setName shouldBe "Time Spiral"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Blink Skies" to setOf(Color.WHITE, Color.BLUE),
            "Flash Control" to setOf(Color.BLUE, Color.BLACK),
            "Madness" to setOf(Color.BLACK, Color.RED),
            "Sliver Rush" to setOf(Color.RED, Color.GREEN),
            "Thallids" to setOf(Color.BLACK, Color.GREEN),
            "Flanking Knights" to setOf(Color.RED, Color.WHITE),
            "Storm" to setOf(Color.BLUE, Color.RED),
        )
    }

    "Guildpact pairs its three guilds with their mechanics" {
        val synergies = requireNotNull(SetArchetypes.getForSet("GPT"))

        synergies.setName shouldBe "Guildpact"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Orzhov Haunt" to setOf(Color.WHITE, Color.BLACK),
            "Izzet Replicate" to setOf(Color.BLUE, Color.RED),
            "Gruul Bloodthirst" to setOf(Color.RED, Color.GREEN),
        )
    }

    "Dissension's archetypes are its three guilds, matching its gold signpost uncommons" {
        val synergies = SetArchetypes.getForSet("DIS")!!

        synergies.setName shouldBe "Dissension"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Azorius Forecast" to setOf(Color.WHITE, Color.BLUE),
            "Rakdos Hellbent" to setOf(Color.BLACK, Color.RED),
            "Simic Graft" to setOf(Color.GREEN, Color.BLUE),
        )
    }

    "Future Sight has no gold signposts, so it models six colour pairs from its mechanics" {
        val synergies = SetArchetypes.getForSet("FUT")!!

        synergies.setName shouldBe "Future Sight"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Shadow" to setOf(Color.WHITE, Color.BLACK),
            "Hellbent" to setOf(Color.BLACK, Color.RED),
            "Skies" to setOf(Color.WHITE, Color.BLUE),
            "Saproling Swarm" to setOf(Color.GREEN, Color.WHITE),
            "Storm and Suspend" to setOf(Color.BLUE, Color.RED),
            "Sliver Hive" to setOf(Color.RED, Color.GREEN),
        )
    }

    "Planar Chaos exposes its five enemy-pair Sliver signpost archetypes" {
        val synergies = SetArchetypes.getForSet("PLC")!!

        synergies.setName shouldBe "Planar Chaos"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Sliver Beatdown" to setOf(Color.RED, Color.WHITE),
            "Rebels" to setOf(Color.WHITE, Color.BLACK),
            "Saproling Attrition" to setOf(Color.BLACK, Color.GREEN),
            "Suspend Value" to setOf(Color.GREEN, Color.BLUE),
            "Time Counters" to setOf(Color.BLUE, Color.RED),
        )
    }

    "Morningtide exposes its seven class-tribal archetypes" {
        val synergies = SetArchetypes.getForSet("MOR")!!

        synergies.setName shouldBe "Morningtide"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Kithkin Soldiers" to setOf(Color.WHITE, Color.GREEN),
            "Merfolk Wizards" to setOf(Color.WHITE, Color.BLUE),
            "Faerie Rogues" to setOf(Color.BLUE, Color.BLACK),
            "Goblin Rogues" to setOf(Color.BLACK, Color.RED),
            "Treefolk Shamans" to setOf(Color.BLACK, Color.GREEN),
            "Warriors" to setOf(Color.RED, Color.GREEN),
            "Elemental Shamans" to setOf(Color.BLUE, Color.RED),
        )
        synergies.archetypes.all { it.creatureTypes.isNotEmpty() } shouldBe true
    }

    "Shadowmoor exposes one archetype per allied colour pair" {
        val synergies = SetArchetypes.getForSet("SHM")!!

        synergies.setName shouldBe "Shadowmoor"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "White-Blue Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Blue-Black Evasion" to setOf(Color.BLUE, Color.BLACK),
            "Black-Red Wither" to setOf(Color.BLACK, Color.RED),
            "Red-Green Aggro" to setOf(Color.RED, Color.GREEN),
            "Green-White Persist" to setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Eventide exposes one archetype per enemy colour pair" {
        val synergies = SetArchetypes.getForSet("EVE")!!

        synergies.setName shouldBe "Eventide"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "White-Black Persist" to setOf(Color.WHITE, Color.BLACK),
            "Blue-Red Spells" to setOf(Color.BLUE, Color.RED),
            "Black-Green Counters" to setOf(Color.BLACK, Color.GREEN),
            "Red-White Aggro" to setOf(Color.RED, Color.WHITE),
            "Green-Blue Tempo" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Eighth Edition models all ten colour pairs as core-set archetypes" {
        val synergies = SetArchetypes.getForSet("8ED")!!

        synergies.setName shouldBe "Eighth Edition"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Control" to setOf(Color.BLUE, Color.BLACK),
            "Aggro" to setOf(Color.BLACK, Color.RED),
            "Big Creatures" to setOf(Color.RED, Color.GREEN),
            "Auras" to setOf(Color.GREEN, Color.WHITE),
            "Evasion" to setOf(Color.WHITE, Color.BLACK),
            "Burn Tempo" to setOf(Color.BLUE, Color.RED),
            "Graveyard Value" to setOf(Color.BLACK, Color.GREEN),
            "Weenie" to setOf(Color.RED, Color.WHITE),
            "Ramp" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Tenth Edition models its colour pairs as core-set archetypes" {
        val synergies = SetArchetypes.getForSet("10E")!!

        synergies.setName shouldBe "Tenth Edition"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Control" to setOf(Color.BLUE, Color.BLACK),
            "Aggro" to setOf(Color.BLACK, Color.RED),
            "Big Creatures" to setOf(Color.RED, Color.GREEN),
            "Auras" to setOf(Color.GREEN, Color.WHITE),
            "Burn Tempo" to setOf(Color.BLUE, Color.RED),
            "Graveyard Value" to setOf(Color.BLACK, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Magic 2010 models its colour pairs as core-set archetypes" {
        val synergies = SetArchetypes.getForSet("M10")!!

        synergies.setName shouldBe "Magic 2010"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Control" to setOf(Color.BLUE, Color.BLACK),
            "Aggro" to setOf(Color.BLACK, Color.RED),
            "Big Creatures" to setOf(Color.RED, Color.GREEN),
            "Go Wide" to setOf(Color.GREEN, Color.WHITE),
            "Burn Tempo" to setOf(Color.BLUE, Color.RED),
            "Graveyard Value" to setOf(Color.BLACK, Color.GREEN),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Core Set 2019 exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("M19")!!

        synergies.setName shouldBe "Core Set 2019"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Artifacts" to setOf(Color.WHITE, Color.BLUE),
            "Card Advantage Control" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice Aggro" to setOf(Color.BLACK, Color.RED),
            "Dragons" to setOf(Color.RED, Color.GREEN),
            "Enchantments" to setOf(Color.GREEN, Color.WHITE),
            "Lifegain" to setOf(Color.WHITE, Color.BLACK),
            "Spells" to setOf(Color.BLUE, Color.RED),
            "Deathtouch Attrition" to setOf(Color.BLACK, Color.GREEN),
            "Go Wide Aggro" to setOf(Color.RED, Color.WHITE),
            "Flying Counters" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly
            listOf("Dragons" to listOf("Dragon"))
    }

    "Core Set 2020 exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("M20")!!

        synergies.setName shouldBe "Core Set 2020"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Loot Control" to setOf(Color.BLUE, Color.BLACK),
            "Damage Removal" to setOf(Color.BLACK, Color.RED),
            "Elemental Aggro" to setOf(Color.RED, Color.GREEN),
            "Go Wide" to setOf(Color.GREEN, Color.WHITE),
            "Life Drain" to setOf(Color.WHITE, Color.BLACK),
            "Flying Tempo" to setOf(Color.BLUE, Color.RED),
            "Creatures Dying" to setOf(Color.BLACK, Color.GREEN),
            "Air and Ground Aggro" to setOf(Color.RED, Color.WHITE),
            "Elemental Ramp" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.map { it.name to it.creatureTypes } shouldContainExactly
            listOf("Elemental Aggro" to listOf("Elemental"), "Elemental Ramp" to listOf("Elemental"))
    }

    "Ikoria exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("IKO")!!

        synergies.setName shouldBe "Ikoria: Lair of Behemoths"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Flying Counters" to setOf(Color.WHITE, Color.BLUE),
            "Flash" to setOf(Color.BLUE, Color.BLACK),
            "Menace" to setOf(Color.BLACK, Color.RED),
            "Trample" to setOf(Color.RED, Color.GREEN),
            "Vigilance" to setOf(Color.GREEN, Color.WHITE),
            "Humans" to setOf(Color.WHITE, Color.BLACK),
            "Spells" to setOf(Color.BLUE, Color.RED),
            "Mutate Graveyard" to setOf(Color.BLACK, Color.GREEN),
            "Cycling" to setOf(Color.RED, Color.WHITE),
            "Mutate" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.single { it.name == "Humans" }.creatureTypes shouldContainExactly listOf("Human")
    }

    "Kamigawa: Neon Dynasty exposes one archetype per allied and enemy pair" {
        val synergies = SetArchetypes.getForSet("NEO")!!

        synergies.setName shouldBe "Kamigawa: Neon Dynasty"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Vehicles" to setOf(Color.WHITE, Color.BLUE),
            "Ninjas" to setOf(Color.BLUE, Color.BLACK),
            "Artifact Sacrifice" to setOf(Color.BLACK, Color.RED),
            "Modified" to setOf(Color.RED, Color.GREEN),
            "Enchantments" to setOf(Color.GREEN, Color.WHITE),
            "Artifacts & Enchantments" to setOf(Color.WHITE, Color.BLACK),
            "Artifacts Tempo" to setOf(Color.BLUE, Color.RED),
            "Graveyard Value" to setOf(Color.BLACK, Color.GREEN),
            "Samurai & Warriors" to setOf(Color.RED, Color.WHITE),
            "Channel Ramp" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.single { it.name == "Ninjas" }.creatureTypes shouldContainExactly listOf("Ninja", "Rogue")
        synergies.archetypes.single { it.name == "Samurai & Warriors" }.creatureTypes shouldContainExactly
            listOf("Samurai", "Warrior")
    }

    "Innistrad: Midnight Hunt exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("MID")!!

        synergies.setName shouldBe "Innistrad: Midnight Hunt"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Disturb Spirits" to setOf(Color.WHITE, Color.BLUE),
            "Decayed Zombies" to setOf(Color.BLUE, Color.BLACK),
            "Vampire Aggro" to setOf(Color.BLACK, Color.RED),
            "Werewolves" to setOf(Color.RED, Color.GREEN),
            "Coven Humans" to setOf(Color.GREEN, Color.WHITE),
            "Sacrifice" to setOf(Color.WHITE, Color.BLACK),
            "Flashback Spells" to setOf(Color.BLUE, Color.RED),
            "Graveyard Value" to setOf(Color.BLACK, Color.GREEN),
            "Day/Night Aggro" to setOf(Color.RED, Color.WHITE),
            "Self-Mill Flashback" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.single { it.name == "Werewolves" }.creatureTypes shouldContainExactly listOf("Werewolf")
        synergies.archetypes.single { it.name == "Decayed Zombies" }.creatureTypes shouldContainExactly listOf("Zombie")
    }

    "March of the Machine: The Aftermath exposes one archetype per gold signpost uncommon" {
        val synergies = SetArchetypes.getForSet("MAT")!!

        synergies.setName shouldBe "March of the Machine: The Aftermath"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Legends Matter" to setOf(Color.WHITE, Color.BLUE),
            "Death Rewards" to setOf(Color.WHITE, Color.BLACK),
            "Artifact & Enchantment Value" to setOf(Color.RED, Color.WHITE),
            "Graveyard Recursion" to setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }
    "Strixhaven: School of Mages exposes its five college archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("stx"))

        synergies.setName shouldBe "Strixhaven: School of Mages"
        // STX prints gold cards only in the five enemy-pair colleges; the allied pairs have no signposts.
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Silverquill" to setOf(Color.WHITE, Color.BLACK),
            "Prismari" to setOf(Color.BLUE, Color.RED),
            "Witherbloom" to setOf(Color.BLACK, Color.GREEN),
            "Lorehold" to setOf(Color.RED, Color.WHITE),
            "Quandrix" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Lorehold" to listOf("Spirit"),
        )
    }
    "Core Set 2021 exposes its ten signpost color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m21"))

        synergies.setName shouldBe "Core Set 2021"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Fliers" to setOf(Color.WHITE, Color.BLUE),
            "Graveyard Value" to setOf(Color.BLUE, Color.BLACK),
            "Sacrifice Aggro" to setOf(Color.BLACK, Color.RED),
            "Big Creatures" to setOf(Color.RED, Color.GREEN),
            "+1/+1 Counters" to setOf(Color.GREEN, Color.WHITE),
            "Life Gain" to setOf(Color.WHITE, Color.BLACK),
            "Spells" to setOf(Color.BLUE, Color.RED),
            "Creatures Dying" to setOf(Color.BLACK, Color.GREEN),
            "Go-Wide Aggro" to setOf(Color.RED, Color.WHITE),
            "Card Draw" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
    }
    "Zendikar Rising exposes its ten signpost color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("znr"))

        synergies.setName shouldBe "Zendikar Rising"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Party Up" to setOf(Color.WHITE, Color.BLUE),
            "Rogue Mill" to setOf(Color.BLUE, Color.BLACK),
            "Party Aggro" to setOf(Color.BLACK, Color.RED),
            "Landfall Aggro" to setOf(Color.RED, Color.GREEN),
            "Lands Ramp" to setOf(Color.GREEN, Color.WHITE),
            "Clerics Life Gain" to setOf(Color.WHITE, Color.BLACK),
            "Wizards Spells" to setOf(Color.BLUE, Color.RED),
            "Counters & Kicker" to setOf(Color.BLACK, Color.GREEN),
            "Warriors Aggro" to setOf(Color.RED, Color.WHITE),
            "Kicker Ramp" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Rogue Mill" to listOf("Rogue"),
            "Clerics Life Gain" to listOf("Cleric"),
            "Wizards Spells" to listOf("Wizard"),
            "Warriors Aggro" to listOf("Warrior"),
        )
    }
    "Kaldheim exposes its ten signpost color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("khm"))

        synergies.setName shouldBe "Kaldheim"
        synergies.archetypes.associate { it.name to it.colors.toSet() } shouldBe mapOf(
            "Foretell" to setOf(Color.WHITE, Color.BLUE),
            "Snow Zombies" to setOf(Color.BLUE, Color.BLACK),
            "Berserkers" to setOf(Color.BLACK, Color.RED),
            "Big Spells Ramp" to setOf(Color.RED, Color.GREEN),
            "Go Wide" to setOf(Color.GREEN, Color.WHITE),
            "Double Spells" to setOf(Color.WHITE, Color.BLACK),
            "Giants & Wizards" to setOf(Color.BLUE, Color.RED),
            "Elves" to setOf(Color.BLACK, Color.GREEN),
            "Equipment & Auras" to setOf(Color.RED, Color.WHITE),
            "Snow" to setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.map { it.colors.toSet() }.toSet() shouldBe ALL_COLOR_PAIRS
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Snow Zombies" to listOf("Zombie"),
            "Berserkers" to listOf("Berserker"),
            "Giants & Wizards" to listOf("Giant", "Wizard"),
            "Elves" to listOf("Elf"),
        )
    }
    "Adventures in the Forgotten Realms exposes its ten signpost color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("afr"))

        synergies.setName shouldBe "Adventures in the Forgotten Realms"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Dungeon Delvers",
            "Evasive Control",
            "Treasure Sacrifice",
            "Pack Tactics",
            "Life Gain Counters",
            "Venture Recursion",
            "Dice Rolling",
            "Death Value",
            "Equipment Aggro",
            "Ramp Value",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
    }
    "Shadows over Innistrad exposes its ten colour-pair archetypes, five of them tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("soi"))

        synergies.setName shouldBe "Shadows over Innistrad"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spirit Fliers",
            "Zombie Self-Mill",
            "Vampire Madness",
            "Werewolves",
            "Humans",
            "Skulk Aggro",
            "Spells & Madness",
            "Delirium",
            "Equipment Aggro",
            "Clues",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Spirit Fliers" to listOf("Spirit"),
            "Zombie Self-Mill" to listOf("Zombie"),
            "Vampire Madness" to listOf("Vampire"),
            "Werewolves" to listOf("Werewolf"),
            "Humans" to listOf("Human"),
        )
    }
    "Oath of the Gatewatch exposes its ten colour-pair archetypes, one of them tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("ogw"))

        synergies.setName shouldBe "Oath of the Gatewatch"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers Tempo",
            "Colorless Control",
            "Devoid Aggro",
            "Ramp and Stomp",
            "Support Counters",
            "Lifegain Drain",
            "Surge Spells",
            "Graveyard Midrange",
            "Ally Equipment Aggro",
            "Eldrazi Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Ally Equipment Aggro" to listOf("Ally"),
        )
    }

    "Eldritch Moon exposes its ten colour-pair archetypes, four of them tribal" {
        val synergies = requireNotNull(SetArchetypes.getForSet("emn"))

        synergies.setName shouldBe "Eldritch Moon"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spirit Fliers",
            "Zombie Self-Mill",
            "Vampire Madness",
            "Werewolves",
            "Humans",
            "Go-Wide Attackers",
            "Spells",
            "Delirium",
            "Aggro",
            "Emerge",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Spirit Fliers" to listOf("Spirit"),
            "Zombie Self-Mill" to listOf("Zombie"),
            "Vampire Madness" to listOf("Vampire"),
            "Werewolves" to listOf("Werewolf"),
            "Humans" to listOf("Human"),
        )
    }
    "Dragon's Maze exposes its ten guild color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dgm"))

        synergies.setName shouldBe "Dragon's Maze"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Azorius Skies",
            "Dimir Control",
            "Rakdos Aggro",
            "Gruul Stompy",
            "Selesnya Tokens",
            "Orzhov Drain",
            "Izzet Spells",
            "Golgari Counters",
            "Boros Attackers",
            "Simic Counters",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }
    "Star Trek exposes its ten signpost color-pair archetypes" {
        val synergies = requireNotNull(SetArchetypes.getForSet("trk"))

        synergies.setName shouldBe "Star Trek"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spacecraft Tempo",
            "Dilemmas",
            "Klingon Warriors",
            "Landfall",
            "+1/+1 Counters",
            "Borg Collective",
            "Noncreature Spells",
            "Graveyard Exploration",
            "Big Attacks",
            "Strange New Worlds",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Klingon Warriors" to listOf("Klingon"),
            "Borg Collective" to listOf("Borg"),
        )
    }
    "Magic 2014 exposes its ten colour-pair archetypes with two Sliver decks" {
        val synergies = requireNotNull(SetArchetypes.getForSet("m14"))

        synergies.setName shouldBe "Magic 2014"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Mill Control",
            "Steal and Sacrifice",
            "Big Creatures",
            "Go Wide",
            "Lifegain",
            "Spells",
            "Graveyard Value",
            "Sliver Aggro",
            "Sliver Ramp",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Sliver Aggro" to listOf("Sliver"),
            "Sliver Ramp" to listOf("Sliver"),
        )
    }
    "Return to Ravnica exposes its five guild archetypes, one per guild colour pair" {
        val synergies = requireNotNull(SetArchetypes.getForSet("rtr"))

        synergies.setName shouldBe "Return to Ravnica"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Azorius Detain",
            "Izzet Overload",
            "Rakdos Unleash",
            "Golgari Scavenge",
            "Selesnya Populate",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.WHITE, Color.BLUE),
            setOf(Color.BLUE, Color.RED),
            setOf(Color.BLACK, Color.RED),
            setOf(Color.BLACK, Color.GREEN),
            setOf(Color.GREEN, Color.WHITE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Gatecrash exposes its five guild archetypes, one per guild colour pair" {
        val synergies = requireNotNull(SetArchetypes.getForSet("gtc"))

        synergies.setName shouldBe "Gatecrash"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Boros Battalion",
            "Dimir Cipher",
            "Gruul Bloodrush",
            "Orzhov Extort",
            "Simic Evolve",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly listOf(
            setOf(Color.RED, Color.WHITE),
            setOf(Color.BLUE, Color.BLACK),
            setOf(Color.RED, Color.GREEN),
            setOf(Color.WHITE, Color.BLACK),
            setOf(Color.GREEN, Color.BLUE),
        )
        synergies.archetypes.all { it.creatureTypes.isEmpty() } shouldBe true
    }

    "Avacyn Restored models its ten colour pairs from its mechanics, with one Human deck" {
        val synergies = requireNotNull(SetArchetypes.getForSet("avr"))

        synergies.setName shouldBe "Avacyn Restored"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Fliers",
            "Control",
            "Aggro",
            "Wolfir Soulbond",
            "Soulbond Counters",
            "Sacrifice Drain",
            "Miracle Spells",
            "Undying Midrange",
            "Humans Aggro",
            "Soulbond Tempo",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Humans Aggro" to listOf("Human"),
        )
    }

    "Innistrad has no gold signposts, so it models all ten pairs from its tribes and graveyard mechanics" {
        val synergies = requireNotNull(SetArchetypes.getForSet("isd"))

        synergies.setName shouldBe "Innistrad"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spirits",
            "Zombies",
            "Vampires",
            "Werewolves",
            "Travel Preparations",
            "Humans Sacrifice",
            "Burning Vengeance",
            "Spider Spawning",
            "Humans Aggro",
            "Self-Mill",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Spirits" to listOf("Spirit"),
            "Zombies" to listOf("Zombie"),
            "Vampires" to listOf("Vampire"),
            "Werewolves" to listOf("Werewolf", "Wolf"),
            "Travel Preparations" to listOf("Human"),
            "Humans Aggro" to listOf("Human"),
        )
    }

    "Dark Ascension pairs its four gold signposts' tribes with six mechanic-led decks" {
        val synergies = requireNotNull(SetArchetypes.getForSet("dka"))

        synergies.setName shouldBe "Dark Ascension"
        synergies.archetypes.map { it.name } shouldContainExactly listOf(
            "Spirits",
            "Zombies",
            "Vampires",
            "Werewolves",
            "Humans",
            "Tokens",
            "Flashback Spells",
            "Undying",
            "Aggro",
            "Self-Mill",
        )
        synergies.archetypes.map { it.colors.toSet() } shouldContainExactly ALL_COLOR_PAIRS.toList()
        synergies.archetypes.filter { it.creatureTypes.isNotEmpty() }.associate { it.name to it.creatureTypes } shouldBe mapOf(
            "Spirits" to listOf("Spirit"),
            "Zombies" to listOf("Zombie"),
            "Vampires" to listOf("Vampire"),
            "Werewolves" to listOf("Werewolf", "Wolf"),
            "Humans" to listOf("Human"),
        )
    }
})

private val ALL_COLOR_PAIRS = linkedSetOf(
    setOf(Color.WHITE, Color.BLUE),
    setOf(Color.BLUE, Color.BLACK),
    setOf(Color.BLACK, Color.RED),
    setOf(Color.RED, Color.GREEN),
    setOf(Color.GREEN, Color.WHITE),
    setOf(Color.WHITE, Color.BLACK),
    setOf(Color.BLUE, Color.RED),
    setOf(Color.BLACK, Color.GREEN),
    setOf(Color.RED, Color.WHITE),
    setOf(Color.GREEN, Color.BLUE),
)
