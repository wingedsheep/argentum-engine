package com.wingedsheep.gameserver.config

import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.gameserver.coverage.SetCoverageService
import com.wingedsheep.mtg.sets.definitions.emn.EldritchMoonSet
import com.wingedsheep.mtg.sets.definitions.plc.PlanarChaosSet
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.limited.DedicatedSlotBooster
import com.wingedsheep.sdk.limited.EchoedPairsPlayBooster
import com.wingedsheep.sdk.limited.LandSlotBooster
import com.wingedsheep.sdk.limited.PlayBooster
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.random.Random

/**
 * Guards booster-pool construction for both all-reprint sets and mixed sets. Every distinct
 * booster-eligible card authored in the set or contributed as a resolvable reprint must be present.
 */
class GameBeansConfigBoosterPoolTest : FunSpec({

    val config = GameBeansConfig(GameProperties())
    val cardRegistry = config.cardRegistry()
    val setCoverageService = SetCoverageService()
    val boosterSets = config.boosterGenerator(cardRegistry, setCoverageService).availableSets

    // Seeded: the tests below compare measured rates with a tolerance, and there are enough of them that
    // an unseeded run would now and then miss one by chance. Each test starts from the seed again, so
    // adding one doesn't change what the others roll.
    fun seededGenerator() = BoosterGenerator(boosterSets, Random(20020204))
    var boosterGenerator = seededGenerator()
    beforeTest { boosterGenerator = seededGenerator() }

    test("Secret Lair keeps constructed cards and printing choices without offering boosters") {
        boosterSets.keys shouldNotContain "SLD"
        cardRegistry.getCard("Stardew Valley").shouldNotBeNull()
        config.printingRegistry(cardRegistry).printingsOf("Sol Ring").map { it.setCode } shouldContain "SLD"
    }

    test("The Brothers' War draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        val bro = boosterGenerator.availableSets["BRO"].shouldNotBeNull()
        bro.fullyImplemented shouldBe true
        bro.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 23.0 / 149, commonOfEachColorChance = 0.6)
        val eligible = bro.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult }
        // Scryfall booster pool minus the three meld backs, which never open on their own.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 63, Rarity.MYTHIC to 23,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("BRO")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // The rare sheet prints each rare twice and each mythic once.
        (mythics.toDouble() / packs) shouldBe (0.154 plusOrMinus 0.03)
    }

    test("Streets of New Capenna draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // Draft Booster: 1 rare/mythic, 3 uncommons, 10 commons, 1 basic land (a full-art Metropolis
        // basic in a third of packs; the generator supplies basics at deck building) and a foil
        // replacing a common in a third of packs (cosmetic, not modelled).
        val snc = boosterGenerator.availableSets["SNC"].shouldNotBeNull()
        snc.fullyImplemented shouldBe true
        snc.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 20.0 / 140)
        val eligible = snc.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:snc is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 60, Rarity.MYTHIC to 20,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("SNC")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // The rare sheet prints each rare twice and each mythic once.
        (mythics.toDouble() / packs) shouldBe (0.143 plusOrMinus 0.03)
    }

    test("Scars of Mirrodin draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // MTGJSON's SOM draft booster: 10 commons, 3 uncommons, 1 rare or mythic and 1 basic land (the
        // generator supplies basics at deck building); a foil replacing a common in 9 of 40 packs is
        // cosmetic and not modelled. The rare sheet prints each rare twice and each mythic once:
        // 15 / (2 * 53 + 15) ≈ 1 in 8 rare slots is a mythic.
        val som = boosterGenerator.availableSets["SOM"].shouldNotBeNull()
        som.fullyImplemented shouldBe true
        som.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.15)
        val eligible = som.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:som is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("SOM")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.03)
        boosterGenerator.getBasicLands("SOM").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Mirrodin Besieged draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // Booster: 15 cards — 10 commons, 3 uncommons, 1 rare or mythic and 1 basic land (the generator
        // supplies basics at deck building); a premium foil replacing a common is cosmetic and not
        // modelled. The rare sheet prints each rare twice and each mythic once: 10 / (2 * 35 + 10) =
        // 1 in 8 rare slots is a mythic.
        val mbs = boosterGenerator.availableSets["MBS"].shouldNotBeNull()
        mbs.fullyImplemented shouldBe true
        mbs.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 10.0 / 80, commonOfEachColorChance = 0.4)
        val eligible = mbs.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:mbs is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 40, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("MBS")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.03)
        boosterGenerator.getBasicLands("MBS").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("New Phyrexia draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // Booster: 15 cards (Card Kingdom's NPH sealed listing) — 10 commons, 3 uncommons, 1 rare
        // or mythic and 1 basic land (the generator supplies basics at deck building); a premium
        // foil replacing a common is cosmetic and not modelled. The rare sheet prints each rare
        // twice and each mythic once: 10 / (2 * 35 + 10) = 1 in 8 rare slots is a mythic.
        val nph = boosterGenerator.availableSets["NPH"].shouldNotBeNull()
        nph.fullyImplemented shouldBe true
        nph.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 10.0 / 80, commonOfEachColorChance = 0.65)
        val eligible = nph.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:nph is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 60, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("NPH")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.03)
        boosterGenerator.getBasicLands("NPH").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Ixalan draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // MTGJSON's XLN draft booster: 1 rare or mythic, 3 uncommons, 10 commons and a basic land (supplied
        // at deck building). The rare sheet prints each rare twice and each mythic once: 15 mythics in 141.
        val xln = boosterGenerator.availableSets["XLN"].shouldNotBeNull()
        xln.fullyImplemented shouldBe true
        xln.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 141)
        val planeswalkerDeck = setOf(
            "Jace, Ingenious Mind-Mage", "Castaway's Despair", "Grasping Current", "Jace's Sentinel",
            "Woodland Stream", "Huatli, Dinosaur Knight", "Huatli's Snubhorn", "Huatli's Spurring",
            "Sun-Blessed Mount", "Stone Quarry",
        )
        // The Planeswalker Deck cards (#280-289) are authored but never reach the booster pool.
        xln.cards.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        val eligible = xln.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:xln is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 63, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("XLN")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (15.0 / 141 plusOrMinus 0.025)
    }

    test("Rivals of Ixalan draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // Retail pack: 1 rare or mythic, 3 uncommons, 10 commons and a basic land (supplied at deck
        // building). The rare sheet prints each rare twice and each mythic once: 13 mythics in 109.
        val rix = boosterGenerator.availableSets["RIX"].shouldNotBeNull()
        rix.fullyImplemented shouldBe true
        rix.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 13.0 / 109)
        val planeswalkerDeck = setOf(
            "Vraska, Scheming Gorgon", "Vampire Champion", "Vraska's Conquistador", "Vraska's Scorn",
            "Angrath, Minotaur Pirate", "Angrath's Ambusher", "Swab Goblin", "Angrath's Fury",
            "Cinder Barrens",
        )
        // The Planeswalker Deck cards (#197-205) are authored but never reach the booster pool.
        rix.cards.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        val eligible = rix.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:rix is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 60, Rarity.RARE to 48, Rarity.MYTHIC to 13,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("RIX")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (13.0 / 109 plusOrMinus 0.025)
    }

    test("Hour of Devastation draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // Retail pack: 1 rare or mythic, 3 uncommons, 10 commons and a basic land (supplied at deck
        // building). The rare sheet prints each rare twice and each mythic once: 12 mythics in 96.
        val hou = boosterGenerator.availableSets["HOU"].shouldNotBeNull()
        hou.fullyImplemented shouldBe true
        hou.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 12.0 / 96)
        val planeswalkerDeck = setOf(
            "Nissa, Genesis Mage", "Avid Reclaimer", "Brambleweft Behemoth", "Nissa's Encouragement",
            "Woodland Stream", "Nicol Bolas, the Deceiver", "Wasp of the Bitter End",
            "Zealot of the God-Pharaoh", "Visage of Bolas", "Cinder Barrens",
        )
        // The Planeswalker Deck cards (#200-209) are authored but never reach the booster pool.
        hou.cards.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        val eligible = hou.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:hou is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 60, Rarity.RARE to 42, Rarity.MYTHIC to 12,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("HOU")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (12.0 / 96 plusOrMinus 0.025)
    }

    test("Amonkhet draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // Retail pack: 1 rare or mythic, 3 uncommons, 10 commons and a basic land (supplied at deck
        // building). The rare sheet prints each rare twice and each mythic once: 15 mythics in 121.
        val akh = boosterGenerator.availableSets["AKH"].shouldNotBeNull()
        akh.fullyImplemented shouldBe true
        akh.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        val planeswalkerDeck = setOf(
            "Gideon, Martial Paragon", "Companion of the Trials", "Gideon's Resolve", "Graceful Cat",
            "Stone Quarry", "Liliana, Death Wielder", "Desiccated Naga", "Liliana's Influence",
            "Tattered Mummy", "Foul Orchard",
        )
        val eligible = akh.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // The Planeswalker Deck cards (#270-287) are authored or reprinted but never reach the booster pool.
        eligible.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        // Scryfall `set:akh is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("AKH")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
    }

    test("Kaladesh draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // Retail pack: 1 rare or mythic, 3 uncommons, 10 commons and a basic land (supplied at deck
        // building). The rare sheet prints each rare twice and each mythic once: 15 mythics in 121.
        val kld = boosterGenerator.availableSets["KLD"].shouldNotBeNull()
        kld.fullyImplemented shouldBe true
        kld.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        val planeswalkerDeck = setOf(
            "Chandra, Pyrogenius", "Flame Lash", "Liberating Combustion", "Renegade Firebrand",
            "Stone Quarry", "Nissa, Nature's Artisan", "Guardian of the Great Conduit", "Terrain Elemental",
            "Verdant Crescendo", "Woodland Stream",
        )
        val eligible = kld.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // The Planeswalker Deck cards (#265-274) are authored or reprinted but never reach the booster pool.
        eligible.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        // Scryfall `set:kld is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("KLD")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
    }

    test("Aether Revolt draft pack is 10 commons, 3 uncommons and a rare or mythic, never a Planeswalker Deck card") {
        // Retail pack: 1 rare or mythic, 3 uncommons, 10 commons and a token or basic land (supplied at
        // deck building). The rare sheet prints each rare twice and each mythic once: 12 mythics in 96.
        val aer = boosterGenerator.availableSets["AER"].shouldNotBeNull()
        aer.fullyImplemented shouldBe true
        aer.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 12.0 / 96)
        val planeswalkerDeck = setOf(
            "Ajani, Valiant Protector", "Inspiring Roar", "Ajani's Comrade", "Ajani's Aid", "Tranquil Expanse",
            "Tezzeret, Master of Metal", "Tezzeret's Betrayal", "Pendulum of Patterns", "Tezzeret's Simulacrum",
            "Submerged Boneyard",
        )
        val eligible = aer.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // The Planeswalker Deck cards (#185-194) are authored or reprinted but never reach the booster pool.
        eligible.map { it.name }.toSet().intersect(planeswalkerDeck) shouldBe emptySet()
        // Scryfall `set:aer is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 60, Rarity.RARE to 42, Rarity.MYTHIC to 12,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("AER")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (12.0 / 96 plusOrMinus 0.025)
    }

    test("Battlebond packs contain complete partners at the draft-sheet rates") {
        val bbd = boosterGenerator.availableSets["BBD"].shouldNotBeNull()
        bbd.fullyImplemented shouldBe true
        val eligible = bbd.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        // Collectors 1–22 are eleven consecutive pairs, independently of their keyword scripts.
        val partnerPairs = eligible.filter { checkNotNull(it.metadata.collectorNumber).toInt() in 1..22 }
            .sortedBy { checkNotNull(it.metadata.collectorNumber).toInt() }.chunked(2)
        partnerPairs.size shouldBe 11
        val pairs = partnerPairs.associate { it.first().name to it.last().name }
        val observed = mutableMapOf<Rarity, Int>()
        val packs = 5000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("BBD")
            val names = pack.map { it.name }.toSet()
            names.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
            val opened = pack.filter { it.name in pairs }
            opened.size shouldBeIn listOf(0, 1)
            for (card in opened) {
                observed.merge(card.metadata.rarity, 1, Int::plus)
            }
            pairs.all { (first, second) -> (first in names) == (second in names) } shouldBe true
            val regular = pack.filterNot { it.typeLine.isBasicLand || it.name in pairs || it.name in pairs.values }
            regular.count { it.metadata.rarity == Rarity.COMMON } shouldBeIn listOf(9, 10)
            val uncommons = regular.count { it.metadata.rarity == Rarity.UNCOMMON }
            val rares = regular.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC }
            when (opened.singleOrNull()?.metadata?.rarity) {
                null -> {
                    uncommons shouldBeIn listOf(3, 4)
                    rares shouldBeIn listOf(1, 2)
                }
                Rarity.UNCOMMON -> {
                    uncommons shouldBeIn listOf(1, 2)
                    rares shouldBeIn listOf(1, 2)
                }
                else -> {
                    uncommons shouldBeIn listOf(2, 3)
                    rares shouldBeIn listOf(0, 1)
                }
            }
        }
        fun rate(rarity: Rarity) = observed.getValue(rarity).toDouble() / packs
        rate(Rarity.UNCOMMON) shouldBe ((14080.0 / 62062) plusOrMinus 0.025)
        rate(Rarity.RARE) shouldBe ((6420.0 / 62062) plusOrMinus 0.02)
        rate(Rarity.MYTHIC) shouldBe ((642.0 / 62062) plusOrMinus 0.006)
        repeat(100) {
            val pack = boosterGenerator.generateBooster("BBD", bannedCardNames = setOf("Will Kenrith"))
            pack.size shouldBe 15
            pack.none { it.name == "Rowan Kenrith" } shouldBe true
        }
    }

    test("Modern Horizons always opens one snow basic alongside its fourteen ordinary cards") {
        val set = boosterSets.getValue("MH1")
        set.fullyImplemented shouldBe true
        set.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        val eligible = set.cards.filter { it.metadata.inBooster }
        eligible.none { it.name == "Flusterstorm" } shouldBe true
        eligible.filterNot { it.typeLine.isBasicLand }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val snow = eligible.filter { it.typeLine.isBasicLand && it.typeLine.isSnow }
        snow.size shouldBe 5
        val packs = 2000
        var mythics = 0
        val lands = mutableMapOf<String, Int>()
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("MH1")
            pack.size shouldBe 15
            pack.map { it.name }.distinct().size shouldBe 15
            val land = pack.single { it.typeLine.isBasicLand }
            land.typeLine.isSnow shouldBe true
            lands[land.name] = lands.getOrDefault(land.name, 0) + 1
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        lands.keys shouldBe snow.map { it.name }.toSet()
        lands.values.forEach { (it.toDouble() / packs) shouldBe (0.2 plusOrMinus 0.04) }
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.03)
        boosterGenerator.getBasicLands("MH1").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Modern Horizons 2 reserves its fifteenth slot for one new-to-Modern reprint") {
        val set = boosterSets.getValue("MH2")
        set.fullyImplemented shouldBe true
        set.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = set.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        eligible.none { it.name == "Sanctum Prelate" } shouldBe true
        val (reprints, ordinary) = eligible.partition { it.metadata.collectorNumber?.toIntOrNull() in 262..303 }
        reprints.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.UNCOMMON to 20, Rarity.RARE to 18, Rarity.MYTHIC to 4,
        )
        ordinary.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 60, Rarity.MYTHIC to 20,
        )
        val names = reprints.map { it.name }.toSet()
        val packs = 3000
        var mythics = 0
        var rareReprints = 0
        var mythicReprints = 0
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("MH2")
            pack.size shouldBe 15
            pack.map { it.name }.distinct().size shouldBe 15
            pack.none { it.typeLine.isBasicLand } shouldBe true
            val reprint = pack.single { it.name in names }
            val base = pack.filterNot { it.name in names }
            base.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            base.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += base.count { it.metadata.rarity == Rarity.MYTHIC }
            if (reprint.metadata.rarity == Rarity.RARE) rareReprints++
            if (reprint.metadata.rarity == Rarity.MYTHIC) mythicReprints++
        }
        (mythics.toDouble() / packs) shouldBe (320.0 / 2375 plusOrMinus 0.025)
        (rareReprints.toDouble() / packs) shouldBe (110.0 / 423 plusOrMinus 0.035)
        (mythicReprints.toDouble() / packs) shouldBe (13.0 / 423 plusOrMinus 0.015)
    }

    test("Kaldheim draft pack opens 10 commons, 3 uncommons, a rare or mythic and one snow land") {
        // WotC "Kaldheim Product Overview": 1 rare/mythic, 3 uncommons, 10 commons, 1 snow land (basic
        // or dual). MTGJSON's land sheet weights each snow dual 5 and each snow-basic art 7 (50/120
        // duals); the foil replacing a common in a third of packs is cosmetic and not modelled.
        val khm = boosterGenerator.availableSets["KHM"].shouldNotBeNull()
        khm.fullyImplemented shouldBe true
        val strategy = khm.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 20.0 / 148)
        strategy.basicLands shouldBe emptyList()
        val duals = strategy.nonbasicLandNames
        duals.size shouldBe 10
        val snowBasics = khm.cards.filter { it.typeLine.isBasicLand }
        snowBasics.map { it.name }.toSet() shouldBe setOf(
            "Snow-Covered Plains", "Snow-Covered Island", "Snow-Covered Swamp",
            "Snow-Covered Mountain", "Snow-Covered Forest",
        )
        snowBasics.all { it.typeLine.isSnow && it.metadata.inBooster && it.setCode == "KHM" } shouldBe true
        val eligible = khm.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in duals
        }
        // MTGJSON `booster.draft` sheets: the non-land commons, uncommons and rares/mythics by name.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 64, Rarity.MYTHIC to 20,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        val snowBasicNames = snowBasics.map { it.name }.toSet()
        var mythics = 0
        var dualLands = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("KHM")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val land = pack.last()
            (land.name in duals || land.name in snowBasicNames) shouldBe true
            if (land.name in duals) dualLands++
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (dualLands.toDouble() / packs) shouldBe (50.0 / 120 plusOrMinus 0.035)
        (mythics.toDouble() / packs) shouldBe (20.0 / 148 plusOrMinus 0.025)
        repeat(20) {
            val pack = boosterGenerator.generateBooster("KHM", bannedCardNames = duals)
            pack.size shouldBe 15
            (pack.last().name in snowBasicNames) shouldBe true
        }
        // Snow basics are pack cards only: deck building still offers just the nonsnow basics.
        boosterGenerator.getBasicLands("KHM").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Battle for Zendikar draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/bfz): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics
        // 1/121) and a full-art basic (supplied at deck building). The foil replacing a common is cosmetic.
        val bfz = boosterGenerator.availableSets["BFZ"].shouldNotBeNull()
        bfz.fullyImplemented shouldBe true
        bfz.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.3)
        val eligible = bfz.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:bfz is:booster -t:basic` (101 / 80 / 53 / 15): every nonbasic card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("BFZ")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        // Deck building hands out the set's own full-art basics.
        boosterGenerator.getBasicLands("BFZ").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        boosterGenerator.getBasicLands("BFZ").values.all { it.setCode == "BFZ" } shouldBe true

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("BFZ", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Dragons of Tarkir draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/dtk): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic from a basic-only land slot (supplied at deck building). The foil replacing a common in
        // 9 packs of 40 is cosmetic.
        val dtk = boosterGenerator.availableSets["DTK"].shouldNotBeNull()
        dtk.fullyImplemented shouldBe true
        dtk.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        val eligible = dtk.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:dtk is:booster -t:basic` (101 / 80 / 53 / 15) — every card of the set opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        // Reprints whose canonical lives in an earlier set still open as DTK cards.
        eligible.map { it.name } shouldContainAll listOf("Gravepurge", "Ultimate Price", "Evolving Wilds")
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("DTK")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("DTK").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("DTK", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Fate Reforged draft pack is 10 commons, 3 uncommons, a rare or mythic and a gain land or KTK fetchland") {
        // Draft Booster (mtg.wtf/pack/frf): 10 commons, 3 uncommons, a rare or mythic (35 rares 2/80, 10 mythics
        // 1/80) and a land slot that never holds a basic: a gain land (23/240 each) or a Khans of Tarkir
        // fetchland (1/120 each). The foil replacing a common in 9 packs of 40 is cosmetic.
        val frf = boosterGenerator.availableSets["FRF"].shouldNotBeNull()
        frf.fullyImplemented shouldBe true
        frf.block shouldBe "Khans of Tarkir"
        frf.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val gainLands = setOf(
            "Bloodfell Caves", "Blossoming Sands", "Dismal Backwater", "Jungle Hollow", "Rugged Highlands",
            "Scoured Barrens", "Swiftwater Cliffs", "Thornwood Falls", "Tranquil Cove", "Wind-Scarred Crag",
        )
        val fetchlands = setOf("Bloodstained Mire", "Flooded Strand", "Polluted Delta", "Windswept Heath", "Wooded Foothills")
        frf.guestCardNames shouldBe fetchlands
        // The fetchlands open as their Khans of Tarkir printing, at rare.
        frf.cards.filter { it.name in fetchlands }.forEach { fetch ->
            fetch.metadata.rarity shouldBe Rarity.RARE
            fetch.metadata.inBooster shouldBe true
        }
        frf.cards.filter { it.name in fetchlands }.map { it.setCode }.toSet() shouldBe setOf("KTK")
        val eligible = frf.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:frf is:booster -t:basic` (70 / 60 / 35 / 10), plus the five guest fetchlands at rare.
        eligible.filterNot { it.name in fetchlands }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 60, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        // The guests never count as Fate Reforged cards.
        frf.distinctCardCount shouldBe frf.cards.map { it.name }.toSet().size - fetchlands.size
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        var fetches = 0
        val packs = 6000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("FRF")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
                // Exactly one land-slot card, and it is the last one.
                pack.count { it.name in gainLands || it.name in fetchlands } shouldBe 1
                (pack.last().name in gainLands || pack.last().name in fetchlands) shouldBe true
                val body = pack.dropLast(1)
                body.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                body.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                body.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
                mythics += body.count { it.metadata.rarity == Rarity.MYTHIC }
            }
            if (pack.last().name in fetchlands) fetches++
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        // 10 of 240 land-slot sheet positions are fetchlands.
        (fetches.toDouble() / packs) shouldBe ((10.0 / 240) plusOrMinus 0.012)

        // Banning the fetchlands leaves the land slot to the gain lands.
        repeat(200) {
            val pack = boosterGenerator.generateBooster("FRF", bannedCardNames = fetchlands)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.last().name shouldBeIn gainLands
            }
        }
    }

    test("Dragon's Maze draft pack is 10 commons, 3 uncommons, a rare or mythic and a Guildgate, Maze's End or shockland") {
        // Draft Booster (mtg.wtf/pack/dgm): 10 commons, 3 uncommons, a rare or mythic (35 rares 2/80, 10 mythics
        // 1/80) and a land slot that never holds a basic: a Guildgate (23/242 each), Maze's End (2/242) or an
        // RTR/GTC shockland (1/242 each). The foil replacing a common in 9 packs of 40 is cosmetic.
        val dgm = boosterGenerator.availableSets["DGM"].shouldNotBeNull()
        dgm.fullyImplemented shouldBe true
        dgm.block shouldBe "Return to Ravnica"
        dgm.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val guildgates = setOf(
            "Azorius Guildgate", "Boros Guildgate", "Dimir Guildgate", "Golgari Guildgate", "Gruul Guildgate",
            "Izzet Guildgate", "Orzhov Guildgate", "Rakdos Guildgate", "Selesnya Guildgate", "Simic Guildgate",
        )
        val rtrShocks = setOf("Blood Crypt", "Hallowed Fountain", "Overgrown Tomb", "Steam Vents", "Temple Garden")
        val gtcShocks = setOf("Breeding Pool", "Godless Shrine", "Sacred Foundry", "Stomping Ground", "Watery Grave")
        val shocks = rtrShocks + gtcShocks
        val landSlot = guildgates + shocks + "Maze's End"
        dgm.guestCardNames shouldBe shocks
        // The shocklands open as their Return to Ravnica / Gatecrash printing, at rare.
        dgm.cards.filter { it.name in shocks }.forEach { shock ->
            shock.metadata.rarity shouldBe Rarity.RARE
            shock.metadata.inBooster shouldBe true
            shock.setCode shouldBe (if (shock.name in rtrShocks) "RTR" else "GTC")
        }
        val eligible = dgm.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:dgm is:booster -t:basic` (70 / 40 / 35 / 11), plus the ten guest shocklands at rare.
        eligible.filterNot { it.name in shocks }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 40, Rarity.RARE to 35, Rarity.MYTHIC to 11,
        )
        // The guests never count as Dragon's Maze cards.
        dgm.distinctCardCount shouldBe dgm.cards.map { it.name }.toSet().size - shocks.size
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        var shockPacks = 0
        var mazesEnds = 0
        val packs = 6000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("DGM")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
                // Exactly one land-slot card, and it is the last one: Guildgates and Maze's End never
                // open on the ordinary sheets.
                pack.count { it.name in landSlot } shouldBe 1
                pack.last().name shouldBeIn landSlot
                val body = pack.dropLast(1)
                body.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                body.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                body.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
                mythics += body.count { it.metadata.rarity == Rarity.MYTHIC }
            }
            if (pack.last().name in shocks) shockPacks++
            if (pack.last().name == "Maze's End") mazesEnds++
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        // 10 of 242 land-slot sheet positions are shocklands, 2 are Maze's End.
        (shockPacks.toDouble() / packs) shouldBe ((10.0 / 242) plusOrMinus 0.012)
        (mazesEnds.toDouble() / packs) shouldBe ((2.0 / 242) plusOrMinus 0.006)

        // Banning the shocklands and Maze's End leaves the land slot to the Guildgates.
        repeat(200) {
            val pack = boosterGenerator.generateBooster("DGM", bannedCardNames = shocks + "Maze's End")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.last().name shouldBeIn guildgates
            }
        }
    }

    test("Theros draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/ths): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val ths = boosterGenerator.availableSets["THS"].shouldNotBeNull()
        ths.fullyImplemented shouldBe true
        ths.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.55)
        val eligible = ths.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:ths is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("THS")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("THS").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("THS", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Return to Ravnica draft pack is 10 commons, 3 uncommons and one rare or mythic, Guildgates at common") {
        // Draft Booster (mtg.wtf/pack/rtr): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The five Guildgates open on the common sheet and the five
        // shocklands on the rare sheet. The foil replacing a common in 9 packs of 40 is cosmetic.
        val rtr = boosterGenerator.availableSets["RTR"].shouldNotBeNull()
        rtr.fullyImplemented shouldBe true
        rtr.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)
        val eligible = rtr.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:rtr is:booster -t:basic` (101 / 80 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val guildgates = setOf("Azorius Guildgate", "Golgari Guildgate", "Izzet Guildgate", "Rakdos Guildgate", "Selesnya Guildgate")
        val shocks = setOf("Blood Crypt", "Hallowed Fountain", "Overgrown Tomb", "Steam Vents", "Temple Garden")
        eligible.filter { it.name in guildgates }.map { it.name }.toSet() shouldBe guildgates
        eligible.filter { it.name in guildgates }.forEach { it.metadata.rarity shouldBe Rarity.COMMON }
        eligible.filter { it.name in shocks }.map { it.name }.toSet() shouldBe shocks
        eligible.filter { it.name in shocks }.forEach { it.metadata.rarity shouldBe Rarity.RARE }
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("RTR")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("RTR", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Gatecrash draft pack is 10 commons, 3 uncommons and one rare or mythic, Guildgates at common") {
        // Draft Booster (mtg.wtf/pack/gtc): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a Return to Ravnica basic land (supplied at deck building). The five Guildgates open on the common
        // sheet and the five shocklands on the rare sheet. The foil replacing a common in 9 packs of 40 is cosmetic.
        val gtc = boosterGenerator.availableSets["GTC"].shouldNotBeNull()
        gtc.fullyImplemented shouldBe true
        gtc.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.3)
        val eligible = gtc.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:gtc is:booster -t:basic` (101 / 80 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val guildgates = setOf("Boros Guildgate", "Dimir Guildgate", "Gruul Guildgate", "Orzhov Guildgate", "Simic Guildgate")
        val shocks = setOf("Breeding Pool", "Godless Shrine", "Sacred Foundry", "Stomping Ground", "Watery Grave")
        eligible.filter { it.name in guildgates }.map { it.metadata.rarity }.toSet() shouldBe setOf(Rarity.COMMON)
        eligible.filter { it.name in shocks }.map { it.name }.toSet() shouldBe shocks
        eligible.filter { it.name in shocks }.forEach { it.metadata.rarity shouldBe Rarity.RARE }
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("GTC")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("GTC", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Avacyn Restored draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/avr): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val avr = boosterGenerator.availableSets["AVR"].shouldNotBeNull()
        avr.fullyImplemented shouldBe true
        avr.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.4)
        val eligible = avr.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:avr is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("AVR")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("AVR").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("AVR", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Shards of Alara draft pack is 10 commons, 3 uncommons and one rare or mythic, with its own basics") {
        // Draft Booster (mtg.wtf/pack/ala): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val ala = boosterGenerator.availableSets["ALA"].shouldNotBeNull()
        ala.fullyImplemented shouldBe true
        ala.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.35)
        val eligible = ala.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:ala is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ALA")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.02)
        boosterGenerator.getBasicLands("ALA").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Conflux draft pack is 10 commons, 3 uncommons and one rare or mythic, with Shards of Alara basics") {
        // Draft Booster (mtg.wtf/pack/con): 10 commons, 3 uncommons, a rare or mythic (rares 2/80, mythics 1/80)
        // and a Shards of Alara basic (supplied at deck building — Conflux printed none). The foil replacing a
        // common in 9 packs of 40 is cosmetic.
        val con = boosterGenerator.availableSets["CON"].shouldNotBeNull()
        con.fullyImplemented shouldBe true
        con.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 0.125, commonOfEachColorChance = 0.5)
        val eligible = con.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:con is:booster` (60 / 40 / 35 / 10): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 40, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("CON")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 35 rares printed twice and 10 mythics once.
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        boosterGenerator.getBasicLands("CON").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Alara Reborn draft pack is 10 commons, 3 uncommons and one rare or mythic, with Shards of Alara basics") {
        // Draft Booster (mtg.wtf/pack/arb): 10 commons, 3 uncommons, a rare or mythic (rares 2/80, mythics 1/80)
        // and a Shards of Alara basic (supplied at deck building — Alara Reborn printed none). The foil replacing a
        // common in 9 packs of 40 is cosmetic.
        val arb = boosterGenerator.availableSets["ARB"].shouldNotBeNull()
        arb.fullyImplemented shouldBe true
        arb.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 0.125, commonOfEachColorChance = 0.0)
        val eligible = arb.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:arb is:booster` (60 / 40 / 35 / 10): every card opens, Terminate and Meddling Mage too.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 40, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ARB")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 35 rares printed twice and 10 mythics once.
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        boosterGenerator.getBasicLands("ARB").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Shadowmoor draft pack is 11 commons, 3 uncommons and a rare") {
        // Draft Booster (mtg.wtf/pack/shm): 11 commons, 3 uncommons and a rare — no mythics in 2008, no basic
        // land slot (basics are supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val shm = boosterGenerator.availableSets["SHM"].shouldNotBeNull()
        shm.fullyImplemented shouldBe true
        shm.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.25)
        val eligible = shm.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:shm is:booster -t:basic` (121 / 80 / 80): every non-basic card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 121, Rarity.UNCOMMON to 80, Rarity.RARE to 80,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("SHM")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("SHM").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Ice Age packs draw eleven commons, three uncommons and a rare without basic lands") {
        // The original rare sheet includes the ante card Amulet of Quoz, excluded here.
        val ice = boosterGenerator.availableSets["ICE"].shouldNotBeNull()
        ice.fullyImplemented shouldBe true
        ice.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = ice.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 121, Rarity.UNCOMMON to 121, Rarity.RARE to 120,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("ICE")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("ICE").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Coldsnap packs open its snow-covered basics as five of the sixty commons") {
        // mtg.wtf/pack/csp: 11 cards from a sheet of 55 commons and 5 snow-covered basics, 3 uncommons, a rare.
        val csp = boosterGenerator.availableSets["CSP"].shouldNotBeNull()
        csp.fullyImplemented shouldBe true
        csp.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = csp.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 55, Rarity.RARE to 40,
        )
        val snowBasics = eligible.filter { it.typeLine.isBasicLand }
        snowBasics.map { it.name }.toSet() shouldBe setOf(
            "Snow-Covered Plains", "Snow-Covered Island", "Snow-Covered Swamp",
            "Snow-Covered Mountain", "Snow-Covered Forest",
        )
        snowBasics.all { it.setCode == "CSP" } shouldBe true
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val packs = 2000
        var snowBasicsOpened = 0
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("CSP")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
            snowBasicsOpened += pack.count { it.typeLine.isBasicLand }
        }
        (snowBasicsOpened.toDouble() / packs) shouldBe (11 * 5.0 / 60 plusOrMinus 0.1)
        // Deck building offers the nonsnow basics only.
        val freeBasics = boosterGenerator.getBasicLands("CSP")
        freeBasics.keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Homelands uses eight-card packs with the original common and uncommon sheet weights") {
        val set = boosterGenerator.availableSets["HML"].shouldNotBeNull()
        set.fullyImplemented shouldBe true
        val sheets = set.boosterStrategy.shouldBeInstanceOf<PrintSheetBooster>().sheets
        sheets.map { it.slots } shouldBe listOf(6, 2)
        sheets.map { it.cardCounts.values.sum() } shouldBe listOf(121, 120)
        sheets.first().cardCounts["Abbey Matron"] shouldBe 4
        sheets.last().cardCounts["Abbey Gargoyles"] shouldBe 3
        sheets.last().cardCounts["Autumn Willow"] shouldBe 1
        sheets.flatMap { it.cardCounts.keys }.toSet() shouldBe set.cards.map { it.name }.toSet()
        repeat(500) {
            val pack = boosterGenerator.generateBooster("HML")
            pack.map { it.name }.toSet().size shouldBe 8
            for (sheet in sheets) pack.count { it.name in sheet.cardCounts } shouldBe sheet.slots
        }
        boosterGenerator.getBasicLands("HML").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Alliances uses twelve-card packs with weighted common, uncommon and rare sheets") {
        val set = boosterGenerator.availableSets["ALL"].shouldNotBeNull()
        set.fullyImplemented shouldBe true
        val sheets = set.boosterStrategy.shouldBeInstanceOf<PrintSheetBooster>().sheets
        sheets.map { it.slots } shouldBe listOf(8, 3, 1)
        sheets.map { it.cardCounts.values.sum() } shouldBe listOf(110, 110, 55)
        sheets.first().cardCounts["Storm Crow"] shouldBe 3
        sheets.last().cardCounts["Sol Grail"] shouldBe 3
        sheets.last().cardCounts["Lake of the Dead"] shouldBe 1
        sheets.flatMap { it.cardCounts.keys }.toSet() shouldBe set.cards.map { it.name }.toSet()
        repeat(500) {
            val pack = boosterGenerator.generateBooster("ALL")
            pack.map { it.name }.toSet().size shouldBe 12
            for (sheet in sheets) pack.count { it.name in sheet.cardCounts } shouldBe sheet.slots
        }
        boosterGenerator.getBasicLands("ALL").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Visions packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/vis has one configuration. Every card in Scryfall's VIS pool is booster eligible.
        val vis = boosterGenerator.availableSets["VIS"].shouldNotBeNull()
        vis.fullyImplemented shouldBe true
        vis.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = vis.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 62, Rarity.UNCOMMON to 55, Rarity.RARE to 50,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("VIS")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("VIS").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Odyssey packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/ody.
        val ody = boosterGenerator.availableSets["ODY"].shouldNotBeNull()
        ody.fullyImplemented shouldBe true
        ody.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = ody.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        ody.basicLands.size shouldBe 20
        ody.basicLands.groupingBy { it.name }.eachCount().values.toSet() shouldBe setOf(4)
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("ODY")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("ODY").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Planeshift packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/pls: Foil variants replace a card of the same rarity. The pack always has 11/3/1 slots.
        val pls = boosterGenerator.availableSets["PLS"].shouldNotBeNull()
        pls.fullyImplemented shouldBe true
        pls.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.7)
        val eligible = pls.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("PLS")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        val basics = boosterGenerator.getBasicLands("PLS")
        basics shouldBe boosterGenerator.getBasicLands("INV")
        basics.keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Apocalypse packs draw eleven commons, three uncommons and a rare from the whole set") {
        // All four variants on mtg.wtf/pack/apc use the same rarity counts.
        val apc = boosterGenerator.availableSets["APC"].shouldNotBeNull()
        apc.fullyImplemented shouldBe true
        apc.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = apc.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("APC")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        val basics = boosterGenerator.getBasicLands("APC")
        basics shouldBe boosterGenerator.getBasicLands("INV")
        basics.keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    // Nonfoil sheets at mtg.wtf/pack/cns and mtg.wtf/pack/cn2. The first set shares its
    // dedicated slot with twelve draft-matters cards (all except Coercive Portal in 53–65).
    // CN2 puts draft creatures on ordinary sheets.
    for (code in listOf("CNS", "CN2")) {
        test("$code has the complete numbered set, 10 commons, 3 uncommons, one rare and one dedicated slot") {
            val set = boosterGenerator.availableSets[code].shouldNotBeNull()
            set.fullyImplemented shouldBe true
            set.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
            val cns = code == "CNS"
            val size = if (cns) 210 else 221
            val pool = set.cards.filter { it.metadata.inBooster }
            pool.map { it.name }.toSet().size shouldBe size
            pool.map { it.metadata.collectorNumber!!.toInt() }.sorted() shouldBe (1..size).toList()
            pool.all { it.setCode == code } shouldBe true
            boosterGenerator.getBasicLands(code).keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

            val conspiracies = pool.filter { CardType.CONSPIRACY in it.typeLine.cardTypes }
            conspiracies.size shouldBe if (cns) 13 else 12
            val draftCards = pool.filter { it.script.draftAbility != null }
            draftCards.size shouldBe if (cns) 12 else 15
            val dedicated = if (cns) conspiracies + draftCards else conspiracies
            val sheet = dedicated.mapTo(hashSetOf()) { it.name }
            val normal = pool.filterNot { it.name in sheet }
            val rarities = listOf(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.MYTHIC)
            fun counts(cards: List<CardDefinition>) = rarities.map { rarity -> cards.count { it.metadata.rarity == rarity } }
            counts(dedicated) shouldBe if (cns) listOf(9, 8, 8, 0) else listOf(5, 2, 3, 2)
            counts(normal) shouldBe if (cns) listOf(80, 60, 35, 10) else listOf(85, 65, 47, 12)

            val packs = 2500
            val extra = mutableListOf<CardDefinition>()
            var mythics = 0
            val seen = mutableSetOf<String>()
            repeat(packs) {
                val pack = boosterGenerator.generateBooster(code)
                pack.map { it.name }.toSet().size shouldBe 15
                val (slot, base) = pack.partition { it.name in sheet }
                extra.add(slot.single())
                base.size shouldBe 14
                base.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                base.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                mythics += base.count { it.metadata.rarity == Rarity.MYTHIC }
                pack.mapTo(seen) { it.name }
            }
            seen shouldBe pool.map { it.name }.toSet()
            val mythicChance = if (cns) 10.0 / 80 else 12.0 / 106
            mythics.toDouble() / packs shouldBe (mythicChance plusOrMinus 0.025)
            val weights = if (cns) listOf(36, 16, 8, 0) else listOf(40, 8, 6, 2)
            counts(extra).zip(weights).forEach { (opened, weight) ->
                opened.toDouble() / packs shouldBe (weight.toDouble() / weights.sum() plusOrMinus 0.035)
            }
        }
    }

    test("Fifth Dawn packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/5dn.
        val fifth = boosterGenerator.availableSets["5DN"].shouldNotBeNull()
        fifth.fullyImplemented shouldBe true
        fifth.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = fifth.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 55, Rarity.RARE to 55,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("5DN")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("5DN").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Darksteel packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/dst.
        val dst = boosterGenerator.availableSets["DST"].shouldNotBeNull()
        dst.fullyImplemented shouldBe true
        dst.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = dst.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 55, Rarity.RARE to 55,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("DST")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("DST").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Prophecy packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/pcy.
        val pcy = boosterGenerator.availableSets["PCY"].shouldNotBeNull()
        pcy.fullyImplemented shouldBe true
        pcy.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = pcy.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("PCY")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("PCY").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Mercadian Masques packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/mmq.
        val mmq = boosterGenerator.availableSets["MMQ"].shouldNotBeNull()
        mmq.fullyImplemented shouldBe true
        mmq.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = mmq.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("MMQ")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("MMQ").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Nemesis packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Check the nonfoil configuration listed at mtg.wtf/pack/nem.
        val nem = boosterGenerator.availableSets["NEM"].shouldNotBeNull()
        nem.fullyImplemented shouldBe true
        nem.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = nem.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("NEM")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("NEM").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Urza’s Legacy packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Foil variants replace a card of the same rarity. The pack always has 11/3/1 slots.
        val ulg = boosterGenerator.availableSets["ULG"].shouldNotBeNull()
        ulg.fullyImplemented shouldBe true
        ulg.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = ulg.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("ULG")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("ULG").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Dissension packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/dis: 60 / 60 / 60 cards, and its foil variants replace a card of the same rarity.
        val dis = boosterGenerator.availableSets["DIS"].shouldNotBeNull()
        dis.fullyImplemented shouldBe true
        dis.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)
        val eligible = dis.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 60, Rarity.RARE to 60,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("DIS")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        // Dissension printed no basics; the free lands come from Ravnica.
        boosterGenerator.getBasicLands("DIS").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Urza's Saga packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/usg has one configuration. The 20 basic land printings have no dedicated slot.
        val usg = boosterGenerator.availableSets["USG"].shouldNotBeNull()
        usg.fullyImplemented shouldBe true
        usg.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.45)
        val eligible = usg.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("USG")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("USG").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Exodus packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/exo has one configuration. Every card in Scryfall's EXO pool is booster eligible.
        val exo = boosterGenerator.availableSets["EXO"].shouldNotBeNull()
        exo.fullyImplemented shouldBe true
        exo.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = exo.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("EXO")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("EXO").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Urza’s Destiny packs draw eleven commons, three uncommons and a rare from the whole set") {
        // Foils replace cards of the same rarity, preserving the eleven/three/one split.
        val uds = boosterGenerator.availableSets["UDS"].shouldNotBeNull()
        uds.fullyImplemented shouldBe true
        uds.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = uds.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("UDS")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("UDS").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Stronghold packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/sth has one configuration. Every card in Scryfall's STH pool is booster eligible.
        val sth = boosterGenerator.availableSets["STH"].shouldNotBeNull()
        sth.fullyImplemented shouldBe true
        sth.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = sth.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("STH")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("STH").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Judgment packs draw eleven commons, three uncommons and a rare from all 143 cards") {
        // All eight configurations at mtg.wtf/pack/jud have the same slots once foil finishes are ignored.
        val jud = boosterGenerator.availableSets["JUD"].shouldNotBeNull()
        jud.fullyImplemented shouldBe true
        jud.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.3)
        val eligible = jud.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        eligibleNames.size shouldBe 143
        repeat(500) {
            val pack = boosterGenerator.generateBooster("JUD")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
                    Rarity.COMMON to 11, Rarity.UNCOMMON to 3, Rarity.RARE to 1,
                )
            }
        }
        boosterGenerator.getBasicLands("JUD").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        jud.basicLands.all { it.setCode == "ODY" } shouldBe true
    }

    test("Torment packs draw eleven commons, one of each color, three uncommons and a rare from all 143 cards") {
        // All eight configurations at mtg.wtf/pack/tor have the same slots once foil finishes are ignored.
        val tor = boosterGenerator.availableSets["TOR"].shouldNotBeNull()
        tor.fullyImplemented shouldBe true
        tor.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = tor.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 44, Rarity.RARE to 44,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        eligibleNames.size shouldBe 143
        // Torment's colours are deliberately uneven: black has the most commons, white and green the fewest.
        val commonsByColor = mapOf(
            Color.WHITE to 8, Color.BLUE to 11, Color.BLACK to 17, Color.RED to 11, Color.GREEN to 8,
        )
        eligible.filter { it.metadata.rarity == Rarity.COMMON }
            .groupingBy { it.colors.single() }.eachCount() shouldBe commonsByColor
        repeat(500) {
            val pack = boosterGenerator.generateBooster("TOR")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
                    Rarity.COMMON to 11, Rarity.UNCOMMON to 3, Rarity.RARE to 1,
                )
                pack.filter { it.metadata.rarity == Rarity.COMMON }.flatMapTo(hashSetOf()) { it.colors } shouldBe Color.entries.toSet()
            }
        }
        // Every common opens equally often, so a pack averages 11 / 55 of each colour's commons.
        val random = Random(2002)
        val packs = 4000
        val opened = List(packs) { tor.boosterStrategy.generate(eligible, random) }.flatten()
            .filter { it.metadata.rarity == Rarity.COMMON }
            .groupingBy { it.colors.single() }.eachCount()
        for ((color, count) in commonsByColor) {
            withClue(color) {
                opened.getValue(color).toDouble() / packs shouldBe (count * 11 / 55.0 plusOrMinus 0.15)
            }
        }
        boosterGenerator.getBasicLands("TOR").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        tor.basicLands.all { it.setCode == "ODY" } shouldBe true
    }

    test("Tempest packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/tmp has one configuration. The 20 basic land printings have no dedicated slot.
        val tmp = boosterGenerator.availableSets["TMP"].shouldNotBeNull()
        tmp.fullyImplemented shouldBe true
        tmp.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.45)
        val eligible = tmp.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("TMP")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("TMP").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Weatherlight packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/wth has one configuration. Every card in Scryfall's WTH pool is booster eligible.
        val wth = boosterGenerator.availableSets["WTH"].shouldNotBeNull()
        wth.fullyImplemented shouldBe true
        wth.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = wth.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 62, Rarity.UNCOMMON to 55, Rarity.RARE to 50,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("WTH")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("WTH").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Mirage packs draw eleven commons, three uncommons and a rare from the whole set") {
        // mtg.wtf/pack/mir has one configuration. The five basic lands have no dedicated slot.
        val mir = boosterGenerator.availableSets["MIR"].shouldNotBeNull()
        mir.fullyImplemented shouldBe true
        mir.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.55)
        val eligible = mir.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("MIR")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("MIR").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Time Spiral draft pack is 10 commons, 3 uncommons, a rare and a Timeshifted card") {
        // Draft Booster (mtg.wtf/pack/tsp): 10 commons, 3 uncommons and a rare from 121 / 80 / 80 sheets, then one
        // of the 121 Timeshifted cards. No mythics in 2006, no basic land slot. The foil replacing a common in
        // 9 packs of 40 is cosmetic.
        val tsp = boosterGenerator.availableSets["TSP"].shouldNotBeNull()
        tsp.fullyImplemented shouldBe true
        tsp.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val timeshifted = tsp.guestCardNames
        timeshifted.size shouldBe 121
        // The guests open as their Time Spiral Timeshifted printing, and never count as Time Spiral cards.
        tsp.cards.filter { it.name in timeshifted }.forEach {
            it.metadata.rarity shouldBe Rarity.SPECIAL
            it.setCode shouldBe "TSB"
        }
        tsp.distinctCardCount shouldBe tsp.cards.map { it.name }.toSet().size - timeshifted.size
        val eligible = tsp.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:tsp is:booster -t:basic` (121 / 80 / 80) and `set:tsb` (121).
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 121, Rarity.UNCOMMON to 80, Rarity.RARE to 80, Rarity.SPECIAL to 121,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val opened = hashSetOf<String>()
        repeat(3000) {
            val pack = boosterGenerator.generateBooster("TSP")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.name in timeshifted } shouldBe 1
                pack.last().name shouldBeIn timeshifted
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
            opened += pack.last().name
        }
        withClue("every Timeshifted card opens") { opened shouldBe timeshifted }
        boosterGenerator.getBasicLands("TSP").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Future Sight draft pack is 11 commons, 3 uncommons and a rare, with Time Spiral basics") {
        // Draft Booster (mtg.wtf/pack/fut): 11 commons, 3 uncommons and a rare from 60 / 60 / 60 sheets; the
        // futureshifted cards share those sheets. No mythics in 2007, no basic land slot (Future Sight printed
        // none; Time Spiral's are supplied at deck building). The foil replacing a common in 9 packs of 40 is
        // cosmetic.
        val fut = boosterGenerator.availableSets["FUT"].shouldNotBeNull()
        fut.fullyImplemented shouldBe true
        fut.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = fut.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:fut is:booster -t:basic` (60 / 60 / 60): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 60, Rarity.RARE to 60,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("FUT")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("FUT").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Morningtide draft pack is 11 commons, 3 uncommons and a rare, with Lorwyn basics") {
        // Draft Booster (mtg.wtf/pack/mor): 11 commons, 3 uncommons and a rare — no mythics in 2008, no basic
        // land slot (Morningtide printed none; Lorwyn's are supplied at deck building). The foil replacing a
        // common in 9 packs of 40 is cosmetic.
        val mor = boosterGenerator.availableSets["MOR"].shouldNotBeNull()
        mor.fullyImplemented shouldBe true
        mor.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0)
        val eligible = mor.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:mor is:booster -t:basic` (60 / 40 / 50): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 40, Rarity.RARE to 50,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("MOR")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("MOR").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Eventide draft pack is 11 commons, 3 uncommons and a rare, with Shadowmoor basics") {
        // Draft Booster (mtg.wtf/pack/eve): 11 commons, 3 uncommons and a rare — no mythics in 2008, no basic
        // land slot (Eventide printed none; Shadowmoor's are supplied at deck building). The foil replacing a
        // common in 9 packs of 40 is cosmetic.
        val eve = boosterGenerator.availableSets["EVE"].shouldNotBeNull()
        eve.fullyImplemented shouldBe true
        eve.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)
        val eligible = eve.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:eve is:booster` (60 / 60 / 60): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 60, Rarity.RARE to 60,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("EVE")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("EVE").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Eighth Edition draft pack is 10 commons, 3 uncommons and a rare") {
        // Eighth Edition booster (mtg.wtf/pack/8ed): 10 commons, 3 uncommons, a rare and a basic land
        // (supplied at deck building). No mythics; the foils replacing same-rarity cards are cosmetic.
        val ed8 = boosterGenerator.availableSets["8ED"].shouldNotBeNull()
        ed8.fullyImplemented shouldBe true
        ed8.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 0.0)
        val eligible = ed8.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:8ed is:booster -t:basic` (110 / 110 / 110 distinct names).
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 110, Rarity.UNCOMMON to 110, Rarity.RARE to 110,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        // The Core Game box cards (S1-S7) never open in a pack.
        val boxOnly = setOf(
            "Eager Cadet", "Vengeance", "Giant Octopus", "Sea Eagle", "Vizzerdrix", "Enormous Baloth", "Silverback Ape",
        )
        eligibleNames.intersect(boxOnly) shouldBe emptySet()
        repeat(1000) {
            val pack = boosterGenerator.generateBooster("8ED")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("8ED").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Tenth Edition draft pack is 10 commons, 3 uncommons and a rare") {
        // Tenth Edition booster (mtg.wtf/pack/10e): 10 commons, 3 uncommons, a rare and a basic land
        // (supplied at deck building). No mythics; the foil replacing a common in 1 pack of 7 is cosmetic.
        val tenE = boosterGenerator.availableSets["10E"].shouldNotBeNull()
        tenE.fullyImplemented shouldBe true
        tenE.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 0.0)
        val eligible = tenE.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:10e is:booster -t:basic` (121 / 121 / 121): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 121, Rarity.UNCOMMON to 121, Rarity.RARE to 121,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        repeat(1000) {
            val pack = boosterGenerator.generateBooster("10E")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            }
        }
        boosterGenerator.getBasicLands("10E").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Magic 2010 draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/m10): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m10 = boosterGenerator.availableSets["M10"].shouldNotBeNull()
        m10.fullyImplemented shouldBe true
        m10.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)
        val eligible = m10.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m10 is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M10")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M10").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M10", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic 2011 draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/m11): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m11 = boosterGenerator.availableSets["M11"].shouldNotBeNull()
        m11.fullyImplemented shouldBe true
        m11.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)
        val eligible = m11.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m11 is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M11")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M11").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M11", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Rise of the Eldrazi draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/roe): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val roe = boosterGenerator.availableSets["ROE"].shouldNotBeNull()
        roe.fullyImplemented shouldBe true
        roe.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)
        val eligible = roe.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:roe is:booster -t:basic` (100 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 100, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ROE")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("ROE").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("ROE", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic 2012 draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/m12): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m12 = boosterGenerator.availableSets["M12"].shouldNotBeNull()
        m12.fullyImplemented shouldBe true
        m12.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)
        val eligible = m12.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m12 is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M12")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M12").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M12", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic 2013 draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/m13): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m13 = boosterGenerator.availableSets["M13"].shouldNotBeNull()
        m13.fullyImplemented shouldBe true
        m13.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.6)
        val eligible = m13.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m13 is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M13")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M13").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M13", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic 2014 draft pack is 10 commons, 3 uncommons and one rare or mythic") {
        // Draft Booster (mtg.wtf/pack/m14): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m14 = boosterGenerator.availableSets["M14"].shouldNotBeNull()
        m14.fullyImplemented shouldBe true
        m14.boosterStrategy shouldBe
            StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.6)
        val eligible = m14.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m14 is:booster -t:basic` (101 / 60 / 53 / 15): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 60, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M14")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M14").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M14", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Born of the Gods draft pack is 10 commons, 3 uncommons and one rare or mythic, with Theros basics") {
        // Draft Booster (mtg.wtf/pack/bng): 10 commons, 3 uncommons, a rare or mythic (rares 2/80, mythics 1/80)
        // and a Theros basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val bng = boosterGenerator.availableSets["BNG"].shouldNotBeNull()
        bng.fullyImplemented shouldBe true
        bng.boosterStrategy shouldBe StandardBooster(commons = 10)
        val eligible = bng.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:bng is:booster` (60 / 60 / 35 / 10): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 60, Rarity.RARE to 35, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("BNG")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 35 rares printed twice and 10 mythics once.
        (mythics.toDouble() / packs) shouldBe ((10.0 / 80) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("BNG").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("BNG", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic 2015 draft pack is 10 commons, 3 uncommons and one rare or mythic, no Sample Deck cards") {
        // Draft Booster (mtg.wtf/pack/m15): 10 commons, 3 uncommons, a rare or mythic (rares 2/121, mythics 1/121)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val m15 = boosterGenerator.availableSets["M15"].shouldNotBeNull()
        m15.fullyImplemented shouldBe true
        m15.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        val eligible = m15.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:m15 is:booster -t:basic` (101 / 80 / 53 / 15).
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        // The 15 Sample Deck cards (#270-284, Scryfall `set:m15 -is:booster`) never open.
        val sampleDeck = setOf(
            "Aegis Angel", "Divine Verdict", "Inspired Charge", "Serra Angel", "Cancel", "Mahamoti Djinn", "Nightmare",
            "Sengir Vampire", "Walking Corpse", "Furnace Whelp", "Seismic Strike", "Shivan Dragon", "Centaur Courser",
            "Garruk's Packleader", "Terra Stomper",
        )
        eligible.filter { it.name in sampleDeck } shouldBe emptyList()
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M15")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 53 rares printed twice and 15 mythics once.
        (mythics.toDouble() / packs) shouldBe ((15.0 / 121) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("M15").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("M15", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Magic Origins draft pack is 10 commons, 3 uncommons and one rare or mythic, no Welcome Deck cards") {
        // Draft Booster (mtg.wtf/pack/ori): 10 commons, 3 uncommons, a rare or mythic (rares 1/63, mythics 1/126)
        // and a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val ori = boosterGenerator.availableSets["ORI"].shouldNotBeNull()
        ori.fullyImplemented shouldBe true
        ori.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 16.0 / 126)
        val eligible = ori.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:ori is:booster -t:basic` (101 / 80 / 55 / 16).
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 55, Rarity.MYTHIC to 16,
        )
        // The 16 Welcome Deck cards (#273-288, Scryfall `set:ori -is:booster`) never open.
        val welcomeDeck = setOf(
            "Aegis Angel", "Divine Verdict", "Eagle of the Watch", "Fiery Hellhound", "Flesh to Dust", "Into the Void",
            "Mahamoti Djinn", "Mind Rot", "Nightmare", "Plummet", "Prized Unicorn", "Sengir Vampire", "Serra Angel",
            "Shivan Dragon", "Terra Stomper", "Weave Fate",
        )
        eligible.filter { it.name in welcomeDeck } shouldBe emptyList()
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ORI")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 55 rares printed twice and 16 mythics once.
        (mythics.toDouble() / packs) shouldBe ((16.0 / 126) plusOrMinus 0.02)
        boosterGenerator.getBasicLands("ORI").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

        // A host ban leaves the banned commons' slots to other commons.
        val banned = eligible.filter { it.metadata.rarity == Rarity.COMMON }.take(5).mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("ORI", bannedCardNames = banned)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name in banned } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Oath of the Gatewatch's two Wastes printings are common pack cards, not land-station basics") {
        // Wastes is a pack-only basic: in Limited a player plays only the Wastes they open or draft,
        // and the set prints two at common, so the name opens twice as often as any other common.
        val ogw = boosterGenerator.availableSets["OGW"].shouldNotBeNull()
        val wastes = ogw.cards.filter { it.name == "Wastes" }
        wastes.map { it.metadata.collectorNumber }.toSet() shouldBe setOf("183", "184")
        wastes.all { it.metadata.rarity == Rarity.COMMON && it.setCode == "OGW" } shouldBe true
        boosterGenerator.getBasicLands("OGW").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        boosterGenerator.getBasicLands("OGW").values.all { it.setCode == "BFZ" } shouldBe true
    }

    test("Oath of the Gatewatch draft pack is 10 commons, 3 uncommons and one rare or mythic, Wastes at common") {
        // Draft Booster (taw/magic-search-engine data/boosters/ogw/draft.yaml): 10 commons — the two full-art
        // Wastes on the common sheet — 3 uncommons, a rare or mythic, and a full-art BFZ basic (supplied at deck
        // building). The foil/Expedition replacing a common in 9 packs of 40 is cosmetic and not modelled.
        val ogw = boosterGenerator.availableSets["OGW"].shouldNotBeNull()
        ogw.fullyImplemented shouldBe true
        ogw.boosterStrategy shouldBe StandardBooster(commons = 10, commonOfEachColorChance = 0.25)
        val eligible = ogw.cards.filter { it.metadata.inBooster && !it.typeLine.isFreelyAddedBasicLand }
        // Scryfall `set:ogw is:booster -t:basic` (68 / 60 / 42 / 12) plus the two full-art Wastes at common.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 70, Rarity.UNCOMMON to 60, Rarity.RARE to 42, Rarity.MYTHIC to 12,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val otherCommons = eligible.filter { it.metadata.rarity == Rarity.COMMON && it.name != "Wastes" }
            .mapTo(hashSetOf()) { it.name }
        var mythics = 0
        var wastes = 0
        var otherCommonCount = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("OGW")
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
                pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                pack.none { it.typeLine.isFreelyAddedBasicLand } shouldBe true
            }
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
            wastes += pack.count { it.name == "Wastes" }
            otherCommonCount += pack.count { it.name in otherCommons }
        }
        // 42 rares printed twice and 12 mythics once.
        (mythics.toDouble() / packs) shouldBe ((12.0 / 96) plusOrMinus 0.02)
        // Two printings on the 70-card common sheet, never both in one pack (the picker draws distinct names):
        // Wastes opens in 1 - C(68,10)/C(70,10) ≈ 26.7% of packs, ~1.9x any other common.
        (wastes.toDouble() / packs) shouldBe ((1 - 60.0 * 59 / (70 * 69)) plusOrMinus 0.03)
        val perOtherCommon = otherCommonCount.toDouble() / otherCommons.size
        (wastes / perOtherCommon) shouldBe (1.9 plusOrMinus 0.3)

        // A host ban on Wastes leaves its slot to an ordinary common.
        repeat(200) {
            val pack = boosterGenerator.generateBooster("OGW", bannedCardNames = setOf("Wastes"))
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.name == "Wastes" } shouldBe true
                pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            }
        }
    }

    test("Final Fantasy's Wastes opens only in the land slot and is never a land-station basic") {
        val fin = boosterGenerator.availableSets["FIN"].shouldNotBeNull()
        val strategy = fin.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.basicLands.none { it.name == "Wastes" } shouldBe true
        fin.cards.count { it.name == "Wastes" } shouldBe 1
        boosterGenerator.getBasicLands("FIN").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        repeat(300) {
            val pack = boosterGenerator.generateBooster("FIN")
            pack.dropLast(1).none { it.name == "Wastes" } shouldBe true
        }
    }

    test("Core Set 2019 draft pack opens 10 commons, 3 uncommons, a rare or mythic and a land-slot card") {
        // M19 draft sheets (taw/magic-search-engine, mtg.wtf/pack/m19): 10 commons, 3 uncommons,
        // 1 rare/mythic (rares weighted 2, mythics 1 -> 16/122), and a land slot of 30 cards at 1/30 each:
        // the ten common dual taplands and the twenty basic arts. The foil replacing a common in 9 of 40
        // packs is cosmetic and not modelled. The Planeswalker Deck cards (#281-314) never open.
        val m19 = boosterGenerator.availableSets["M19"].shouldNotBeNull()
        m19.fullyImplemented shouldBe true
        val strategy = m19.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 16.0 / 122)
        strategy.nonbasicChance shouldBe 10.0 / 30
        strategy.basicLands.map { it.name }.toSet() shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        strategy.basicLands.size shouldBe 20
        val slotLands = strategy.nonbasicLandNames
        slotLands.size shouldBe 10
        // The taplands are reprints here: the pool must resolve every one of them from its canonical.
        m19.cards.map { it.name }.toSet().containsAll(slotLands) shouldBe true
        val eligible = m19.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in slotLands
        }
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 16,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        // Planeswalker Deck exclusives and the Buy-a-Box promo stay out of packs.
        listOf("Ajani, Wise Counselor", "Tezzeret's Gatebreaker", "Nexus of Fate", "Shivan Dragon").forEach {
            eligibleNames shouldNotContain it
        }
        var mythics = 0
        var nonbasicPacks = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M19")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val land = pack.last()
            (land.name in slotLands || land.typeLine.isBasicLand) shouldBe true
            if (land.name in slotLands) nonbasicPacks++
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (nonbasicPacks.toDouble() / packs) shouldBe (10.0 / 30 plusOrMinus 0.035)
        (mythics.toDouble() / packs) shouldBe (16.0 / 122 plusOrMinus 0.025)
        // A host ban on every land-slot nonbasic leaves the land slot to the basics.
        repeat(20) {
            val pack = boosterGenerator.generateBooster("M19", bannedCardNames = slotLands)
            pack.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Core Set 2020 draft pack opens 10 commons, 3 uncommons, a rare or mythic and a land-slot card") {
        // M20 draft sheets (taw/magic-search-engine, mtg.wtf/pack/m20): 10 commons, 3 uncommons,
        // 1 rare/mythic (rares weighted 2, mythics 1 -> 15/121), and a land slot of 31 cards at 1/31 each:
        // the ten gain lands, Evolving Wilds and the twenty basic arts. The foil replacing a common in a
        // third of packs is cosmetic and not modelled.
        val m20 = boosterGenerator.availableSets["M20"].shouldNotBeNull()
        m20.fullyImplemented shouldBe true
        val strategy = m20.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        strategy.nonbasicChance shouldBe 11.0 / 31
        strategy.basicLands.map { it.name }.toSet() shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        val slotLands = strategy.nonbasicLandNames
        slotLands.size shouldBe 11
        val eligible = m20.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in slotLands
        }
        // The draft sheets' commons (Evolving Wilds and the gain lands sit in the land slot), uncommons and
        // rares/mythics, by distinct name.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        var nonbasicPacks = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("M20")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val land = pack.last()
            (land.name in slotLands || land.typeLine.isBasicLand) shouldBe true
            if (land.name in slotLands) nonbasicPacks++
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (nonbasicPacks.toDouble() / packs) shouldBe (11.0 / 31 plusOrMinus 0.035)
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
        // A host ban on every land-slot nonbasic leaves the land slot to the basics.
        repeat(20) {
            val pack = boosterGenerator.generateBooster("M20", bannedCardNames = slotLands)
            pack.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Ravnica Allegiance draft pack opens 10 commons, 3 uncommons, a rare or mythic and a Guildgate") {
        // RNA draft sheets (taw/magic-search-engine, mtg.wtf/pack/rna): 10 commons, 3 uncommons,
        // 1 rare/mythic (rares weighted 2, mythics 1 -> 15/121), and a land slot that is always one of the
        // five Guildgates, which the common sheet never carries. The foil replacing a common is not modelled.
        val rna = boosterGenerator.availableSets["RNA"].shouldNotBeNull()
        rna.fullyImplemented shouldBe true
        val strategy = rna.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.65)
        strategy.nonbasicChance shouldBe 1.0
        val gates = strategy.nonbasicLandNames
        gates shouldBe setOf("Azorius Guildgate", "Gruul Guildgate", "Orzhov Guildgate", "Rakdos Guildgate", "Simic Guildgate")
        val eligible = rna.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in gates
        }
        // The draft sheets by distinct name: commons (with Gateway Plaza), uncommons and rares/mythics;
        // the Planeswalker Deck cards and the buy-a-box promo are off every sheet.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        eligibleNames shouldContain "Gateway Plaza"
        // Scryfall's booster list names split cards by their first half; the pool still admits them.
        eligibleNames shouldContain "Carnival // Carnage"
        for (deckOnly in listOf("Dovin, Architect of Law", "Domri, City Smasher", "Ragefire", "The Haunt of Hightower")) {
            eligibleNames shouldNotContain deckOnly
        }
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("RNA")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            (pack.last().name in gates) shouldBe true
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
        // A host ban on every Guildgate falls back to a basic land in the land slot.
        repeat(20) {
            val pack = boosterGenerator.generateBooster("RNA", bannedCardNames = gates)
            pack.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Guilds of Ravnica draft pack opens 10 commons, 3 uncommons, a rare or mythic and a Guildgate") {
        // GRN draft sheets (taw/magic-search-engine, mtg.wtf/pack/grn): 10 commons, 3 uncommons,
        // 1 rare/mythic (rares weighted 2, mythics 1 -> 15/121), and a land slot that is always one of the
        // five Guildgates, which the common sheet never carries. The foil replacing a common is not modelled.
        val grn = boosterGenerator.availableSets["GRN"].shouldNotBeNull()
        grn.fullyImplemented shouldBe true
        val strategy = grn.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.8)
        strategy.nonbasicChance shouldBe 1.0
        val gates = strategy.nonbasicLandNames
        gates shouldBe setOf("Boros Guildgate", "Dimir Guildgate", "Golgari Guildgate", "Izzet Guildgate", "Selesnya Guildgate")
        val eligible = grn.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in gates
        }
        // The draft sheets by distinct name: commons (with Gateway Plaza), uncommons and rares/mythics;
        // the Planeswalker Deck cards and the buy-a-box promo are off every sheet.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        eligibleNames shouldContain "Gateway Plaza"
        // Scryfall's booster list names split cards by their first half; the pool still admits them.
        eligibleNames shouldContain "Discovery // Dispersal"
        for (deckOnly in listOf("Ral, Caller of Storms", "Vraska, Regal Gorgon", "Kraul Raider", "Impervious Greatwurm")) {
            eligibleNames shouldNotContain deckOnly
        }
        var mythics = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("GRN")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            (pack.last().name in gates) shouldBe true
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
        // A host ban on every Guildgate falls back to a basic land in the land slot.
        repeat(20) {
            val pack = boosterGenerator.generateBooster("GRN", bannedCardNames = gates)
            pack.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Ikoria draft pack opens 10 commons, 3 uncommons, a rare or mythic and a gain land or basic") {
        // IKO draft sheets (taw/magic-search-engine, mtg.wtf/pack/iko-draft): 10 commons, 3 uncommons,
        // 1 rare/mythic (rares weighted 2, mythics 1 -> 15/121), and a basic_or_gainland slot where the ten
        // gain lands (1/20 each) and fifteen basic arts (1/30 each) split it 50/50. Showcase variants and
        // the foil replacing a common in a third of packs are cosmetic and not modelled.
        val iko = boosterGenerator.availableSets["IKO"].shouldNotBeNull()
        iko.fullyImplemented shouldBe true
        val strategy = iko.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        strategy.base shouldBe StandardBooster(commons = 10, mythicChance = 15.0 / 121)
        strategy.nonbasicChance shouldBe 0.5
        strategy.basicLands.map { it.name }.toSet() shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        val gainLands = strategy.nonbasicLandNames
        gainLands.size shouldBe 10
        val eligible = iko.cards.filter {
            it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult && it.name !in gainLands
        }
        // The draft sheets' non-land commons, uncommons and rares/mythics, by distinct name.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        var gainLandPacks = 0
        val packs = 3000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("IKO")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card outside the land slot") {
                pack.dropLast(1).all { it.name in eligibleNames } shouldBe true
            }
            pack.dropLast(1).count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val land = pack.last()
            (land.name in gainLands || land.typeLine.isBasicLand) shouldBe true
            if (land.name in gainLands) gainLandPacks++
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (gainLandPacks.toDouble() / packs) shouldBe (0.5 plusOrMinus 0.035)
        (mythics.toDouble() / packs) shouldBe (15.0 / 121 plusOrMinus 0.025)
        // A host ban on every gain land leaves the land slot to the basics.
        repeat(20) {
            val pack = boosterGenerator.generateBooster("IKO", bannedCardNames = gainLands)
            pack.size shouldBe 15
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Throne of Eldraine draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // Draft Booster (Project Booster Fun, magic.wizards.com 2019-07-20): 1 rare/mythic, 3 uncommons,
        // 10 commons, 1 basic land (the generator supplies basics at deck building) and an ad/token card.
        // Showcase and borderless variants and the foil replacing a common are cosmetic, not modelled.
        // The Brawl-deck cards (Oko, the Trickster etc.) are not booster cards.
        val eld = boosterGenerator.availableSets["ELD"].shouldNotBeNull()
        eld.fullyImplemented shouldBe true
        eld.boosterStrategy shouldBe StandardBooster(commons = 10)
        val eligible = eld.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:eld is:booster -t:basic`.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        eligible.map { it.name } shouldNotContain "Oko, the Trickster"
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ELD")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // 1 in 8 rare slots upgrades to a mythic.
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.03)
    }

    test("Adventures in the Forgotten Realms draft pack is 10 commons, 3 uncommons and one rare or mythic from its booster pool") {
        // Draft Booster: 1 rare/mythic, 3 uncommons, 10 commons, 1 basic land (the generator supplies
        // basics at deck building), a token/ad card, and a foil of any rarity replacing a common in a
        // third of packs (cosmetic, not modelled). Dungeons are tokens, not booster cards.
        val afr = boosterGenerator.availableSets["AFR"].shouldNotBeNull()
        afr.fullyImplemented shouldBe true
        afr.boosterStrategy shouldBe StandardBooster(commons = 10, mythicChance = 20.0 / 140)
        val eligible = afr.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:afr is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 60, Rarity.MYTHIC to 20,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("AFR")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // The rare sheet prints each rare twice and each mythic once.
        (mythics.toDouble() / packs) shouldBe (0.143 plusOrMinus 0.03)
    }

    test("Kamigawa: Neon Dynasty draft pack opens one double-faced common or uncommon beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (product overview): 1 rare/mythic, 1 double-faced common or uncommon, 3 uncommons,
        // 9 commons, 1 basic land (an ukiyo-e basic in a third of packs; the generator supplies basics at
        // deck building) and a foil replacing a common in a third of packs (cosmetic, not modelled).
        val neo = boosterGenerator.availableSets["NEO"].shouldNotBeNull()
        neo.fullyImplemented shouldBe true
        neo.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = neo.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:neo is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 117, Rarity.UNCOMMON to 88, Rarity.RARE to 59, Rarity.MYTHIC to 18,
        )
        // Scryfall `set:neo is:booster is:dfc (r:c or r:u)`: 6 commons and 8 uncommons.
        val dfcSheet = eligible.filter {
            it.isDoubleFaced && (it.metadata.rarity == Rarity.COMMON || it.metadata.rarity == Rarity.UNCOMMON)
        }
        dfcSheet.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(Rarity.COMMON to 6, Rarity.UNCOMMON to 8)
        val dfcSheetNames = dfcSheet.mapTo(hashSetOf()) { it.name }
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("NEO")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.name in dfcSheetNames } shouldBe 1
            pack.count { it.metadata.rarity == Rarity.COMMON && it.name !in dfcSheetNames } shouldBe 9
            pack.count { it.metadata.rarity == Rarity.UNCOMMON && it.name !in dfcSheetNames } shouldBe 3
            mythics += pack.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (mythics.toDouble() / packs) shouldBe (0.125 plusOrMinus 0.03)
    }

    test("Innistrad: Midnight Hunt draft pack opens two double-faced cards beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (collation per mtg.wtf/pack/mid-draft): 1 double-faced common, 9 single-faced commons,
        // 2 single-faced uncommons, and a double-faced/single-faced pair holding one uncommon and one
        // rare/mythic (the double-faced card is the rare in 3 packs of 18), plus a basic land (supplied at
        // deck building). The foil replacing a common in a third of packs is cosmetic and not modelled.
        val mid = boosterGenerator.availableSets["MID"].shouldNotBeNull()
        mid.fullyImplemented shouldBe true
        mid.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = mid.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:mid is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 100, Rarity.UNCOMMON to 83, Rarity.RARE to 64, Rarity.MYTHIC to 20,
        )
        // Scryfall `set:mid is:booster is:dfc`: 10 commons, 23 uncommons, 11 rares, 5 mythics.
        eligible.filter { it.isDoubleFaced }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 10, Rarity.UNCOMMON to 23, Rarity.RARE to 11, Rarity.MYTHIC to 5,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var dfcRares = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("MID")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.isDoubleFaced } shouldBe 2
            pack.count { it.isDoubleFaced && it.metadata.rarity == Rarity.COMMON } shouldBe 1
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val rare = pack.single { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC }
            if (rare.isDoubleFaced) dfcRares++
        }
        (dfcRares.toDouble() / packs) shouldBe ((1.0 / 6) plusOrMinus 0.03)
    }

    test("Innistrad draft pack opens a double-faced card of any rarity beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (collation per taw/magic-search-engine data/boosters/isd/draft.yaml): 9 single-faced commons,
        // 3 single-faced uncommons, a single-faced rare or mythic, a basic (supplied at deck building), and a
        // double-faced slot replacing a common (121-card sheet: each common x11, each uncommon x6, each rare x2, the
        // mythic x1). The foil replacing a common in 9 packs of 40 is cosmetic and not modelled.
        val isd = boosterGenerator.availableSets["ISD"].shouldNotBeNull()
        isd.fullyImplemented shouldBe true
        isd.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = isd.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:isd is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 107, Rarity.UNCOMMON to 67, Rarity.RARE to 59, Rarity.MYTHIC to 16,
        )
        // Scryfall `set:isd is:dfc`: 6 commons, 7 uncommons, 6 rares, 1 mythic.
        eligible.filter { it.isDoubleFaced }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 6, Rarity.UNCOMMON to 7, Rarity.RARE to 6, Rarity.MYTHIC to 1,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val dfcRarities = mutableMapOf<Rarity, Int>()
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ISD")
            val (dfcs, singles) = pack.partition { it.isDoubleFaced }
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                dfcs.size shouldBe 1
                singles.count { it.metadata.rarity == Rarity.COMMON } shouldBe 9
                singles.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                singles.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
            }
            dfcRarities.merge(dfcs.single().metadata.rarity, 1, Int::plus)
        }
        // 66 : 42 : 12 : 1 out of 121.
        (dfcRarities.getOrDefault(Rarity.COMMON, 0).toDouble() / packs) shouldBe ((66.0 / 121) plusOrMinus 0.03)
        (dfcRarities.getOrDefault(Rarity.UNCOMMON, 0).toDouble() / packs) shouldBe ((42.0 / 121) plusOrMinus 0.03)
        (dfcRarities.getOrDefault(Rarity.RARE, 0).toDouble() / packs) shouldBe ((12.0 / 121) plusOrMinus 0.015)
        (dfcRarities.getOrDefault(Rarity.MYTHIC, 0).toDouble() / packs) shouldBe ((1.0 / 121) plusOrMinus 0.006)
    }

    test("Dark Ascension draft pack opens a double-faced card of any rarity beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (collation per taw/magic-search-engine data/boosters/dka/draft.yaml): 9 single-faced commons,
        // 3 single-faced uncommons, a single-faced rare or mythic, and an extra double-faced slot (sheet: each common
        // x12, each uncommon x6, each rare x2, each mythic x1), plus an Innistrad basic (supplied at deck building).
        // The foil replacing a common in 9 packs of 40 is cosmetic and not modelled.
        val dka = boosterGenerator.availableSets["DKA"].shouldNotBeNull()
        dka.fullyImplemented shouldBe true
        dka.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = dka.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:dka is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 64, Rarity.UNCOMMON to 44, Rarity.RARE to 38, Rarity.MYTHIC to 12,
        )
        // Scryfall `set:dka is:dfc`: 4 commons, 4 uncommons, 3 rares, 2 mythics.
        eligible.filter { it.isDoubleFaced }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 4, Rarity.UNCOMMON to 4, Rarity.RARE to 3, Rarity.MYTHIC to 2,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val dfcRarities = mutableMapOf<Rarity, Int>()
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("DKA")
            val (dfcs, singles) = pack.partition { it.isDoubleFaced }
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                dfcs.size shouldBe 1
                singles.count { it.metadata.rarity == Rarity.COMMON } shouldBe 9
                singles.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
                singles.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
            }
            dfcRarities.merge(dfcs.single().metadata.rarity, 1, Int::plus)
        }
        // 48 : 24 : 6 : 2 out of 80.
        (dfcRarities.getOrDefault(Rarity.COMMON, 0).toDouble() / packs) shouldBe (0.6 plusOrMinus 0.03)
        (dfcRarities.getOrDefault(Rarity.UNCOMMON, 0).toDouble() / packs) shouldBe (0.3 plusOrMinus 0.03)
        (dfcRarities.getOrDefault(Rarity.RARE, 0).toDouble() / packs) shouldBe (0.075 plusOrMinus 0.015)
        (dfcRarities.getOrDefault(Rarity.MYTHIC, 0).toDouble() / packs) shouldBe (0.025 plusOrMinus 0.01)
    }

    test("Planar Chaos draft pack is 8 commons, 2 uncommons and a rare plus 4 colour-shifted cards, with Time Spiral basics") {
        // Draft Booster (mtg.wtf/pack/plc): 8 commons, 2 uncommons and a rare from the 120 ordinary cards, then
        // 3 colour-shifted commons and 1 colour-shifted uncommon or rare (that sheet prints each uncommon twice,
        // each rare once). No mythics in 2007, no basic land slot (Planar Chaos printed none; Time Spiral's are
        // supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic.
        val plc = boosterGenerator.availableSets["PLC"].shouldNotBeNull()
        plc.fullyImplemented shouldBe true
        plc.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = plc.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:plc is:booster -t:basic` (60 / 55 / 50): every card opens.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 60, Rarity.UNCOMMON to 55, Rarity.RARE to 50,
        )
        // Scryfall `set:plc frame:colorshifted`: 20 commons, 15 uncommons, 10 rares.
        val shifted = eligible.filter { it.name in PlanarChaosSet.COLOUR_SHIFTED }
        shifted.size shouldBe PlanarChaosSet.COLOUR_SHIFTED.size
        shifted.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 20, Rarity.UNCOMMON to 15, Rarity.RARE to 10,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var shiftedRares = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("PLC")
            val (onSheet, ordinary) = pack.partition { it.name in PlanarChaosSet.COLOUR_SHIFTED }
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 15
                pack.map { it.name }.toSet().size shouldBe 15
                pack.all { it.name in eligibleNames } shouldBe true
                ordinary.count { it.metadata.rarity == Rarity.COMMON } shouldBe 8
                ordinary.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 2
                ordinary.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
                onSheet.size shouldBe 4
                onSheet.count { it.metadata.rarity == Rarity.COMMON } shouldBe 3
            }
            shiftedRares += onSheet.count { it.metadata.rarity == Rarity.RARE }
        }
        (shiftedRares.toDouble() / packs) shouldBe (0.25 plusOrMinus 0.03)
        boosterGenerator.getBasicLands("PLC").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Eldritch Moon draft pack opens a double-faced or meld card beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (collation per mtg.wtf/pack/emn-draft, after lethe.xyz): 8 single-faced commons, 3 uncommons,
        // a single-faced rare or mythic, one double-faced-or-meld common or uncommon (sheet: each common x5, each
        // uncommon x2), and a slot that is a single-faced common in 7 packs of 8 and a double-faced-or-meld rare or
        // mythic in the eighth, plus a Shadows over Innistrad basic (supplied at deck building). The foil replacing
        // a common in 9 packs of 40 is cosmetic and not modelled.
        val emn = boosterGenerator.availableSets["EMN"].shouldNotBeNull()
        emn.fullyImplemented shouldBe true
        emn.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = emn.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand && !it.meldResult }
        // Scryfall `set:emn is:booster -t:basic`, minus the three meld results.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 74, Rarity.UNCOMMON to 70, Rarity.RARE to 47, Rarity.MYTHIC to 14,
        )
        // Scryfall `set:emn (is:dfc or is:meld) -is:meldresult`: 4 commons, 10 uncommons, 5 rares, 2 mythics.
        val sheet = eligible.filter { it.name in EldritchMoonSet.DOUBLE_FACED_SHEET }
        sheet.size shouldBe EldritchMoonSet.DOUBLE_FACED_SHEET.size
        sheet.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 4, Rarity.UNCOMMON to 10, Rarity.RARE to 5, Rarity.MYTHIC to 2,
        )
        eligible.filter { it.isDoubleFaced }.all { it.name in EldritchMoonSet.DOUBLE_FACED_SHEET } shouldBe true
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        fun CardDefinition.isRareOrMythic() = metadata.rarity == Rarity.RARE || metadata.rarity == Rarity.MYTHIC
        var sheetCommons = 0
        var sheetRares = 0
        var sheetMythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("EMN")
            val onSheet = pack.filter { it.name in EldritchMoonSet.DOUBLE_FACED_SHEET }
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                onSheet.count { !it.isRareOrMythic() } shouldBe 1
                pack.count { it.isRareOrMythic() && it.name !in EldritchMoonSet.DOUBLE_FACED_SHEET } shouldBe 1
                pack.count { it.metadata.rarity == Rarity.UNCOMMON && it.name !in EldritchMoonSet.DOUBLE_FACED_SHEET } shouldBe 3
                val sheetRare = onSheet.count { it.isRareOrMythic() }
                pack.count { it.metadata.rarity == Rarity.COMMON && it.name !in EldritchMoonSet.DOUBLE_FACED_SHEET } shouldBe
                    9 - sheetRare
            }
            if (onSheet.any { it.metadata.rarity == Rarity.COMMON }) sheetCommons++
            sheetRares += onSheet.count { it.metadata.rarity == Rarity.RARE }
            sheetMythics += onSheet.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (sheetCommons.toDouble() / packs) shouldBe (0.5 plusOrMinus 0.03)
        ((sheetRares + sheetMythics).toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        (sheetMythics.toDouble() / (sheetRares + sheetMythics)) shouldBe ((1.0 / 6) plusOrMinus 0.06)
    }

    test("Shadows over Innistrad draft pack opens a double-faced card beside 9 commons, 3 uncommons and a rare") {
        // Draft Booster (collation per mtg.wtf/pack/soi-draft, after lethe.xyz): 8 single-faced commons, 3 uncommons,
        // a single-faced rare or mythic, one double-faced common or uncommon (sheet: each common x5, each uncommon x2),
        // and a slot that is a single-faced common in 7 packs of 8 and a double-faced rare or mythic in the eighth,
        // plus a basic land (supplied at deck building). The foil replacing a common in 9 packs of 40 is cosmetic and
        // not modelled.
        val soi = boosterGenerator.availableSets["SOI"].shouldNotBeNull()
        soi.fullyImplemented shouldBe true
        soi.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = soi.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:soi is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 105, Rarity.UNCOMMON to 100, Rarity.RARE to 59, Rarity.MYTHIC to 18,
        )
        // Scryfall `set:soi is:booster is:dfc`: 4 commons, 20 uncommons, 6 rares, 3 mythics.
        eligible.filter { it.isDoubleFaced }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 4, Rarity.UNCOMMON to 20, Rarity.RARE to 6, Rarity.MYTHIC to 3,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        fun CardDefinition.isRareOrMythic() = metadata.rarity == Rarity.RARE || metadata.rarity == Rarity.MYTHIC
        var dfcCommons = 0
        var dfcRares = 0
        var dfcMythics = 0
        val packs = 4000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("SOI")
            val dfcs = pack.filter { it.isDoubleFaced }
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.map { it.name }.toSet().size shouldBe 14
                pack.all { it.name in eligibleNames } shouldBe true
                dfcs.count { !it.isRareOrMythic() } shouldBe 1
                pack.count { it.isRareOrMythic() && !it.isDoubleFaced } shouldBe 1
                pack.count { it.metadata.rarity == Rarity.UNCOMMON && !it.isDoubleFaced } shouldBe 3
                val dfcRare = dfcs.count { it.isRareOrMythic() }
                pack.count { it.metadata.rarity == Rarity.COMMON && !it.isDoubleFaced } shouldBe 9 - dfcRare
            }
            if (dfcs.any { it.metadata.rarity == Rarity.COMMON }) dfcCommons++
            dfcRares += dfcs.count { it.metadata.rarity == Rarity.RARE }
            dfcMythics += dfcs.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        (dfcCommons.toDouble() / packs) shouldBe ((1.0 / 3) plusOrMinus 0.03)
        ((dfcRares + dfcMythics).toDouble() / packs) shouldBe (0.125 plusOrMinus 0.02)
        (dfcMythics.toDouble() / (dfcRares + dfcMythics)) shouldBe (0.2 plusOrMinus 0.07)

        // A host ban on every double-faced card leaves the double-faced slots to single-faced commons and uncommons: no extra rare.
        val dfcNames = eligible.filter { it.isDoubleFaced }.mapTo(hashSetOf()) { it.name }
        repeat(200) {
            val pack = boosterGenerator.generateBooster("SOI", bannedCardNames = dfcNames)
            withClue("pack ${pack.map { it.name }}") {
                pack.size shouldBe 14
                pack.none { it.isDoubleFaced } shouldBe true
                pack.count { it.isRareOrMythic() } shouldBe 1
            }
        }
    }

    test("Eldritch Moon offers Shadows over Innistrad basic lands for sealed deckbuilding") {
        val emn = boosterGenerator.availableSets["EMN"].shouldNotBeNull()

        emn.basicLands.map { it.name }.toSet() shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        emn.basicLands.all { it.setCode == "SOI" } shouldBe true
        boosterGenerator.getBasicLands("EMN").keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("Zendikar Rising draft pack opens exactly one modal double-faced card beside 10 commons and a rare") {
        // Draft Booster (MTGJSON `booster.draft`): 10 commons, 3 uncommons, 1 rare or mythic and a basic land
        // (supplied at deck building), one of the uncommons or the rare being a modal double-faced card — the
        // double-faced card is the rare in 81 packs of 444. The foil replacing a common is not modelled.
        val znr = boosterGenerator.availableSets["ZNR"].shouldNotBeNull()
        znr.fullyImplemented shouldBe true
        znr.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = znr.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:znr is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 64, Rarity.MYTHIC to 20,
        )
        // Scryfall `set:znr is:booster is:dfc`: 20 uncommons, 11 rares, 5 mythics.
        eligible.filter { it.isDoubleFaced }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.UNCOMMON to 20, Rarity.RARE to 11, Rarity.MYTHIC to 5,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        var dfcRares = 0
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("ZNR")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.isDoubleFaced } shouldBe 1
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val rare = pack.single { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC }
            if (rare.isDoubleFaced) dfcRares++
            if (rare.metadata.rarity == Rarity.MYTHIC) mythics++
        }
        (dfcRares.toDouble() / packs) shouldBe ((81.0 / 444) plusOrMinus 0.03)
        (mythics.toDouble() / packs) shouldBe (((15.0 + 45.0) / 444) plusOrMinus 0.03)
    }

    test("Strixhaven draft pack opens a Lesson beside 10 non-Lesson commons, 3 uncommons and a rare") {
        // Draft Booster (MTGJSON `booster.draft`): 9 non-Lesson commons, 3 uncommons, a non-Lesson rare or
        // mythic (60 mythic draws in 444), a Lesson (137 per common, 18 per rare, 9 for the mythic Lesson:
        // rare or mythic in 99 of 1332) and a Mystical Archive card. STA isn't a set here, so the Archive
        // slot opens a tenth STX common; the foil replacing a common is not modelled.
        val stx = boosterGenerator.availableSets["STX"].shouldNotBeNull()
        stx.fullyImplemented shouldBe true
        stx.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = stx.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:stx is:booster -t:basic`.
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 105, Rarity.UNCOMMON to 80, Rarity.RARE to 69, Rarity.MYTHIC to 21,
        )
        val isLesson = { card: CardDefinition -> card.typeLine.hasSubtype(Subtype.LESSON) }
        // Scryfall `set:stx t:lesson`: 9 commons, 5 uncommons, 5 rares, 1 mythic.
        eligible.filter(isLesson).groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 9, Rarity.UNCOMMON to 5, Rarity.RARE to 5, Rarity.MYTHIC to 1,
        )
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val rareOrMythic = { card: CardDefinition -> card.metadata.rarity == Rarity.RARE || card.metadata.rarity == Rarity.MYTHIC }
        var rareLessons = 0
        var mythics = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("STX")
            pack.size shouldBe 15
            pack.map { it.name }.toSet().size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            val slotLesson = pack.single { isLesson(it) && it.metadata.rarity != Rarity.UNCOMMON }
            pack.count { it.metadata.rarity == Rarity.COMMON && !isLesson(it) } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val rare = pack.single { rareOrMythic(it) && !isLesson(it) }
            if (rareOrMythic(slotLesson)) rareLessons++
            if (rare.metadata.rarity == Rarity.MYTHIC) mythics++
        }
        (rareLessons.toDouble() / packs) shouldBe ((99.0 / 1332) plusOrMinus 0.02)
        (mythics.toDouble() / packs) shouldBe ((60.0 / 444) plusOrMinus 0.03)
    }

    test("March of the Machine: The Aftermath opens a 5-card Epilogue Booster from its 50-card pool") {
        // 2 uncommons, a rare/mythic and two any-rarity wildcards (foil + Booster Fun) that are each a
        // rare or mythic about 1 time in 6; the ad card/token slot is not modelled, so 5 playable cards.
        val mat = boosterGenerator.availableSets["MAT"].shouldNotBeNull()
        mat.fullyImplemented shouldBe true
        mat.extensionSet shouldBe true
        mat.boosterStrategy.shouldBeInstanceOf<PlayBooster>()
        val eligible = mat.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.UNCOMMON to 15, Rarity.RARE to 25, Rarity.MYTHIC to 10,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        val packs = 2000
        var extraRares = 0
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("MAT")
            pack.size shouldBe 5
            pack.map { it.name }.toSet().size shouldBe 5
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            val uncommons = pack.count { it.metadata.rarity == Rarity.UNCOMMON }
            (uncommons >= 2) shouldBe true
            extraRares += 4 - uncommons
        }
        (extraRares.toDouble() / (packs * 2)) shouldBe (1.0 / 6 plusOrMinus 0.03)

        // Host bans thin the pool: with every rare banned the rare slot falls through, no banned card opens.
        val bannedRares = eligible.filter { it.metadata.rarity == Rarity.RARE }.map { it.name }.toSet()
        repeat(200) {
            val pack = boosterGenerator.generateBooster("MAT", bannedCardNames = bannedRares)
            pack.size shouldBe 5
            pack.none { it.name in bannedRares } shouldBe true
        }
    }

    test("Legends draft pack is the classic 11 commons, 3 uncommons and a rare from its full pool") {
        // 15-card booster, 11C / 3U / 1R from the three print sheets; the set is 75 commons, 114
        // uncommons and 121 rares, with 46 commons and 7 uncommons printed twice on their sheets.
        val leg = boosterGenerator.availableSets["LEG"].shouldNotBeNull()
        leg.fullyImplemented shouldBe true
        leg.boosterStrategy.shouldBeInstanceOf<PrintSheetBooster>()
        val eligible = leg.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 75, Rarity.UNCOMMON to 114, Rarity.RARE to 121,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        repeat(500) {
            val pack = boosterGenerator.generateBooster("LEG")
            pack.size shouldBe 15
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            pack.count { it.metadata.rarity == Rarity.RARE } shouldBe 1
            // The uncommon sheet was cut in two: Mana Drain and Karakas are never in the same pack.
            pack.map { it.name }.containsAll(listOf("Mana Drain", "Karakas")) shouldBe false
        }
        leg.basicLands.map { it.name }.toSet() shouldBe
            setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
    }

    test("every Dominaria United draft pack opens exactly one legendary creature from its booster pool") {
        val dmu = boosterGenerator.availableSets["DMU"].shouldNotBeNull()
        dmu.fullyImplemented shouldBe true
        dmu.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligibleNames = dmu.cards
            .filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
            .mapTo(hashSetOf()) { it.name }
        repeat(500) {
            val pack = boosterGenerator.generateBooster("DMU")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.typeLine.isLegendary && it.typeLine.isCreature } shouldBe 1
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
        }
    }

    test("every War of the Spark draft pack opens exactly one planeswalker and no Planeswalker Deck card") {
        // taw/magic-search-engine `war/draft.yaml`: 10 commons, 3 uncommons, 1 rare or mythic, and one
        // planeswalker — at the rare slot in 29 of 121 packs, otherwise one of the three uncommons.
        val war = boosterGenerator.availableSets["WAR"].shouldNotBeNull()
        war.fullyImplemented shouldBe true
        war.boosterStrategy.shouldBeInstanceOf<DedicatedSlotBooster>()
        val eligible = war.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // Scryfall `set:war is:booster -t:basic` and `set:war is:booster t:planeswalker`.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 101, Rarity.UNCOMMON to 80, Rarity.RARE to 53, Rarity.MYTHIC to 15,
        )
        eligible.filter { it.isPlaneswalker() }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.UNCOMMON to 20, Rarity.RARE to 13, Rarity.MYTHIC to 3,
        )
        val deckExclusives = listOf(
            "Gideon, the Oathsworn", "Desperate Lunge", "Gideon's Battle Cry", "Gideon's Company",
            "Orzhov Guildgate", "Jace, Arcane Strategist", "Guildpact Informant", "Jace's Projection",
            "Jace's Ruse", "Simic Guildgate", "Tezzeret, Master of the Bridge",
        )
        deckExclusives.forEach { eligible.map { card -> card.name } shouldNotContain it }
        val eligibleNames = eligible.mapTo(hashSetOf()) { it.name }
        val packs = 2000
        var rarePlaneswalkers = 0
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("WAR")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                pack.all { it.name in eligibleNames } shouldBe true
            }
            pack.count { it.isPlaneswalker() } shouldBe 1
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 10
            pack.count { it.metadata.rarity == Rarity.UNCOMMON } shouldBe 3
            val rare = pack.single { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC }
            if (rare.isPlaneswalker()) rarePlaneswalkers++
        }
        (rarePlaneswalkers.toDouble() / packs) shouldBe ((29.0 / 121) plusOrMinus 0.04)
    }

    test("Reality Fracture is selectable as a complete set and generates a nonempty pack") {
        val fra = boosterGenerator.availableSets["FRA"].shouldNotBeNull()
        fra.setName shouldBe "Reality Fracture"
        fra.fullyImplemented shouldBe true
        fra.cards.map { it.name } shouldContain "Rank Rat"
        fra.cards.map { it.name } shouldContain "Unsummon"
        fra.cards.all { it.metadata.inBooster } shouldBe true
        boosterGenerator.generateBooster("FRA").size shouldBeGreaterThan 0
    }

    test("every Reality Fracture pack opens a complete echoed pair") {
        val strategy = boosterGenerator.availableSets["FRA"].shouldNotBeNull().boosterStrategy
            .shouldBeInstanceOf<LandSlotBooster>().base.shouldBeInstanceOf<EchoedPairsPlayBooster>()
        repeat(200) {
            val names = boosterGenerator.generateBooster("FRA").map { it.name }.toSet()
            val pairs = strategy.echoedPairs.filter { it.first in names && it.second in names }
            withClue("pack $names has no echoed pair") { pairs.size shouldBeGreaterThan 0 }
        }
    }

    test("Reality Fracture reserves common duals for the fourteenth land slot") {
        val strategy = boosterGenerator.availableSets["FRA"].shouldNotBeNull().boosterStrategy
            .shouldBeInstanceOf<LandSlotBooster>()
        strategy.nonbasicLandNames.size shouldBe 10
        strategy.basicLands.size shouldBe 25
        strategy.basicLands.all { it.setCode == "FRA" } shouldBe true
        repeat(200) {
            val pack = boosterGenerator.generateBooster("FRA")
            pack.size shouldBe 14
            pack.dropLast(1).none { it.name in strategy.nonbasicLandNames || it.typeLine.isBasicLand } shouldBe true
            val land = pack.last()
            (land.typeLine.isBasicLand || land.name in strategy.nonbasicLandNames) shouldBe true
        }
        repeat(20) {
            val pack = boosterGenerator.generateBooster("FRA", bannedCardNames = strategy.nonbasicLandNames)
            pack.size shouldBe 14
            pack.last().typeLine.isBasicLand shouldBe true
            pack.none { it.name in strategy.nonbasicLandNames } shouldBe true
        }
    }

    test("Star Trek play booster is 7 commons, 3 uncommons, two wildcards, a rare or mythic and a land slot") {
        // Play Booster per magic.wizards.com/en/news/feature/collecting-star-trek (2026-10-20). The
        // 1-in-25 Stardates common replacement and the sub-2% treatment variants are not modelled.
        val trk = boosterGenerator.availableSets["TRK"].shouldNotBeNull()
        trk.fullyImplemented shouldBe true
        val strategy = trk.boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        val base = strategy.base.shouldBeInstanceOf<PlayBooster>()
        base.commons shouldBe 7
        base.uncommons shouldBe 3
        base.mythicChance shouldBe (0.134 plusOrMinus 0.001)
        base.wildcardSlots.size shouldBe 2
        strategy.nonbasicChance shouldBe 0.5
        strategy.nonbasicLandNames.size shouldBe 10
        strategy.basicLands.size shouldBe 20
        val eligible = trk.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        // The article's main set: 81 commons + 10 common duals, 110 uncommons, 80 rares (incl. the ten
        // default-frame shock lands), 25 mythics.
        eligible.distinctBy { it.name }.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 91, Rarity.UNCOMMON to 110, Rarity.RARE to 80, Rarity.MYTHIC to 25,
        )
        val eligibleNames = eligible.map { it.name }.toSet()
        var mythics = 0
        var duals = 0
        val packs = 2000
        repeat(packs) {
            val pack = boosterGenerator.generateBooster("TRK")
            pack.size shouldBe 14
            pack.map { it.name }.toSet().size shouldBe 14
            val land = pack.last()
            val rest = pack.dropLast(1)
            withClue("pack ${pack.map { it.name }} holds an off-sheet card") {
                rest.all { it.name in eligibleNames && it.name !in strategy.nonbasicLandNames } shouldBe true
            }
            (land.typeLine.isBasicLand || land.name in strategy.nonbasicLandNames) shouldBe true
            if (land.name in strategy.nonbasicLandNames) duals++
            (rest.count { it.metadata.rarity == Rarity.COMMON } >= 7) shouldBe true
            (rest.count { it.metadata.rarity == Rarity.UNCOMMON } >= 3) shouldBe true
            (rest.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } >= 1) shouldBe true
            mythics += rest.count { it.metadata.rarity == Rarity.MYTHIC }
        }
        // Rare slot 12.4 / 92.5 mythic, plus the wildcards' 2.6% and 1.0% mythic shares, normalised by each mix's sum.
        (mythics.toDouble() / packs) shouldBe (0.172 plusOrMinus 0.03)
        (duals.toDouble() / packs) shouldBe (0.5 plusOrMinus 0.05)
        repeat(20) {
            val pack = boosterGenerator.generateBooster("TRK", bannedCardNames = strategy.nonbasicLandNames)
            pack.size shouldBe 14
            pack.last().typeLine.isBasicLand shouldBe true
        }
    }

    test("Eighth Edition appears as a selectable set") {
        boosterGenerator.availableSets shouldContainKey "8ED"
    }

    test("Eighth Edition's booster pool is resolved from its reprints") {
        val ed8 = boosterGenerator.availableSets["8ED"].shouldNotBeNull()
        // 8ED is an all-reprint set: its cards are resolved from printings, not own definitions.
        ed8.cards.size shouldBeGreaterThan 150
        ed8.distinctCardCount shouldBeGreaterThan 150
        // Every resolved card is stamped as the 8ED printing.
        ed8.cards.all { it.setCode == "8ED" } shouldBe true
    }

    test("resolved reprints span multiple rarities so booster slots can be filled") {
        val ed8 = boosterGenerator.availableSets["8ED"].shouldNotBeNull()
        val rarities = ed8.cards.map { it.metadata.rarity }.toSet()
        rarities shouldContain Rarity.COMMON
        rarities shouldContain Rarity.RARE
    }

    test("own cards are stamped with their Limited set printing identity") {
        val por = boosterGenerator.availableSets["POR"].shouldNotBeNull()
        val ragingGoblin = por.cards.first { it.name == "Raging Goblin" }

        ragingGoblin.setCode shouldBe "POR"
        ragingGoblin.metadata.collectorNumber shouldBe "145"
        com.wingedsheep.engine.limited.BoosterGenerator.withCardArt(
            mapOf("Raging Goblin" to 1), listOf(ragingGoblin),
        ) shouldBe mapOf("Raging Goblin#POR-145" to 1)
    }

    test("The Dark offers Portal basic lands for sealed deckbuilding") {
        val drk = boosterGenerator.availableSets["DRK"].shouldNotBeNull()

        drk.basicLands.map { it.name }.toSet() shouldBe
            setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        drk.basicLands.all { it.setCode == "POR" } shouldBe true
    }

    test("Foundations includes its own cards and its reprints in the booster pool") {
        val fdn = boosterGenerator.availableSets["FDN"].shouldNotBeNull()
        val names = fdn.cards.map { it.name }

        // The baked Scryfall draft universe has 276 distinct names: 271 gameplay cards plus the
        // five basic-land names (20 physical basic-land printings), which live in basicLands.
        names.size shouldBe 271
        fdn.distinctCardCount shouldBe 271
        names.toSet().size shouldBe names.size
        names shouldContain "Abyssal Harvester" // Canonical definition originates in FDN.
        names shouldContain "Serra Angel" // The canonical definition lives in an earlier set.
        names.contains("Gilded Lotus") shouldBe false // Starter Collection, not a Play Booster card.
        fdn.cards.first { it.name == "Serra Angel" }.setCode shouldBe "FDN"
    }

    test("Foundations keeps implemented non-booster products available as optional extras") {
        val fdn = boosterGenerator.availableSets["FDN"].shouldNotBeNull()
        val beginnerBox = fdn.extraCardsByProduct["beginnerbox"].shouldNotBeNull().map { it.name }
        val starterCollection = fdn.extraCardsByProduct["startercollection"].shouldNotBeNull().map { it.name }

        beginnerBox shouldContain "Ancestor Dragon"
        starterCollection shouldContain "Angelic Destiny"
        val pacifism = fdn.extraCardsByProduct.values.flatten().first { it.name == "Pacifism" }
        pacifism.setCode shouldBe "FDN"
        pacifism.metadata.collectorNumber shouldBe "501"
        pacifism.metadata.imageUri shouldBe
            "https://cards.scryfall.io/normal/front/8/3/839160d2-44a3-4566-be9d-558d043beac8.jpg?1730490501"
        fdn.cards.map { it.name }.contains("Ancestor Dragon") shouldBe false
        fdn.cards.map { it.name }.contains("Angelic Destiny") shouldBe false
    }

    test("every resolvable reprint is included for every mixed set") {
        for ((setCode, setConfig) in boosterGenerator.availableSets) {
            val poolNames = setConfig.cards.mapTo(hashSetOf()) { it.name }
            val eligibleNames = setCoverageService.limitedCardNames(setCode)
            val missing = setConfig.printings
                .asSequence()
                .map { it.name }
                .distinct()
                .filter { eligibleNames == null || it in eligibleNames }
                .filter { cardRegistry.getCardsByName(it).isNotEmpty() }
                .filterNot { it in poolNames }
                .toList()

            missing shouldBe emptyList<String>()
        }
    }

    test("Guildpact opens its three equal sheets and supplies Ravnica basics separately") {
        // mtg.wtf gpt-draft has 55 names per sheet. Foils replace the same rarity.
        val gpt = boosterGenerator.availableSets["GPT"].shouldNotBeNull()
        gpt.fullyImplemented shouldBe true
        gpt.boosterStrategy shouldBe StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)
        val eligible = gpt.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
        eligible.map { it.metadata.collectorNumber }.toSet() shouldBe (1..165).map { it.toString() }.toSet()
        eligible.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
            Rarity.COMMON to 55, Rarity.UNCOMMON to 55, Rarity.RARE to 55,
        )
        repeat(100) {
            val pack = boosterGenerator.generateBooster("GPT")
            pack.map { it.name }.toSet().size shouldBe 15
            pack.groupingBy { it.metadata.rarity }.eachCount() shouldBe mapOf(
                Rarity.COMMON to 11, Rarity.UNCOMMON to 3, Rarity.RARE to 1,
            )
        }
        val basics = boosterGenerator.getBasicLands("GPT")
        basics.keys shouldBe setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        basics.values.all { it.setCode == "RAV" } shouldBe true
    }

    test("complete sets open their paper pack size, repeating a name only where the print sheet does") {
        // Paper pack minus what the engine doesn't model (basic-land slots outside a land-slot set,
        // foil/List/Special Guest/bonus-sheet cards).
        val expected = mapOf(
            "ARN" to 8, "ATQ" to 8, "DRK" to 8, "FEM" to 8, "LEG" to 15, "PTK" to 8,
            "POR" to 13, "P02" to 13, "S99" to 13, "VOW" to 14, "SOI" to 14, "EMN" to 14, "OGW" to 14, "ORI" to 14, "M15" to 14, "THS" to 14, "GTC" to 14, "RTR" to 14, "FRF" to 15, "DTK" to 14, "KHM" to 15, "IKO" to 15, "M20" to 15, "M21" to 15, "LEA" to 15, "LEB" to 15, "WOE" to 13, "LTR" to 14, "ONE" to 14, "RNA" to 15, "GRN" to 15, "LCI" to 15, "MOM" to 14,
            "MKM" to 13, "OTJ" to 13, "MH3" to 13, "BLB" to 13, "DSK" to 14, "FDN" to 14, "INR" to 13,
            "DFT" to 14, "TDM" to 14, "FIN" to 14, "EOE" to 13, "SPM" to 14, "TLA" to 14, "ECL" to 13,
            "TMT" to 14, "SOS" to 13, "MSH" to 14, "HOB" to 14, "ZNR" to 14, "STX" to 15,
            "CNS" to 15, "CN2" to 15,
            "ICE" to 15, "HML" to 8, "ALL" to 12, "MIR" to 15, "ODY" to 15, "DST" to 15, "5DN" to 15, "MMQ" to 15, "PCY" to 15, "UDS" to 15, "NEM" to 15, "ULG" to 15, "USG" to 15, "EXO" to 15, "STH" to 15, "TMP" to 15, "WTH" to 15, "VIS" to 15, "PLS" to 15, "APC" to 15, "TOR" to 15, "JUD" to 15, "PLC" to 15, "FUT" to 15, "TSP" to 15, "CSP" to 15, "DIS" to 15,
        )
        for ((code, size) in expected) {
            boosterGenerator.availableSets[code].shouldNotBeNull().fullyImplemented shouldBe true
            repeat(100) {
                val pack = boosterGenerator.generateBooster(code)
                withClue("$code pack ${pack.map { it.name }}") {
                    pack.size shouldBe size
                    // Neighbors on an early sheet can be the same card.
                    if (code !in STRIPED_SETS) pack.map { it.name }.toSet().size shouldBe size
                }
            }
        }
    }

    test("land-slot sets open their common nonbasic lands only in the land slot") {
        for ((code, setConfig) in boosterGenerator.availableSets) {
            val strategy = setConfig.boosterStrategy as? LandSlotBooster ?: continue
            val poolNames = setConfig.cards.mapTo(hashSetOf()) { it.name }
            withClue("$code land-slot names missing from its pool") {
                strategy.nonbasicLandNames.filterNot { it in poolNames } shouldBe emptyList<String>()
            }
            repeat(100) {
                val pack = boosterGenerator.generateBooster(code)
                withClue("$code pack ${pack.map { it.name }}") {
                    // Battlebond can also open a basic in the foil slot just before the land.
                    val ordinary = if (code == "BBD" && pack[pack.lastIndex - 1].typeLine.isBasicLand) {
                        pack.dropLast(2)
                    } else pack.dropLast(1)
                    ordinary.none { it.name in strategy.nonbasicLandNames || it.typeLine.isBasicLand } shouldBe true
                    val land = pack.last()
                    (land.typeLine.isBasicLand || land.name in strategy.nonbasicLandNames) shouldBe true
                }
            }
        }
    }

    test("Arabian Nights opens 8-card packs from its print sheets") {
        val arn = boosterGenerator.availableSets["ARN"].shouldNotBeNull()
        val sheets = arn.boosterStrategy.shouldBeInstanceOf<PrintSheetBooster>().sheets
        sheets.map { it.slots } shouldBe listOf(6, 2)
        // Every booster-eligible card sits on a sheet, so none is unreachable.
        val sheetNames = sheets.flatMap { it.cardCounts.keys }.toSet()
        arn.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }
            .map { it.name }.filterNot { it in sheetNames } shouldBe emptyList<String>()
        repeat(200) {
            val pack = boosterGenerator.generateBooster("ARN")
            pack.take(6).all { it.metadata.rarity == Rarity.COMMON || it.name == "Mountain" } shouldBe true
            pack.drop(6).none { it.metadata.rarity == Rarity.COMMON } shouldBe true
        }
    }

    test("the early sets' print sheets hold exactly their set's cards, on full 11 by 11 sheets") {
        for (code in STRIPED_SETS) {
            val set = boosterGenerator.availableSets[code].shouldNotBeNull()
            val sheets = set.boosterStrategy.shouldBeInstanceOf<PrintSheetBooster>().sheets
            withClue(code) {
                sheets.map { (it as StripedSheet).rows.map { row -> row.size } }.distinct() shouldBe listOf(List(11) { 11 })
                // A misspelled name would silently never open, and a card left off its sheet couldn't.
                val onSheets = sheets.flatMapTo(hashSetOf()) { it.cardCounts.keys } - BASICS
                val eligible = set.cards.filter { it.metadata.inBooster && !it.typeLine.isBasicLand }.map { it.name }.toSet()
                (onSheets - eligible) shouldBe emptySet()
                (eligible - onSheets) shouldBe emptySet()
            }
        }
    }

    test("Alpha and Beta packs hold the basic lands printed among the spells, in the set's own art") {
        for (code in listOf("LEA", "LEB")) {
            val packs = List(4_000) { boosterGenerator.generateBooster(code) }
            val (commons, uncommons, rares) = Triple(
                packs.flatMap { it.take(11) }, packs.flatMap { it.subList(11, 14) }, packs.map { it.last() },
            )
            withClue(code) {
                // Both common sheets hold 46 or 47 basics, the uncommon sheet 26, and the rare sheet 5 Islands or 4.
                fun List<CardDefinition>.basicShare() = count { it.typeLine.isBasicLand }.toDouble() / size
                commons.basicShare() shouldBe ((if (code == "LEA") 47.0 else 46.0) / 121 plusOrMinus 0.02)
                uncommons.basicShare() shouldBe (26.0 / 121 plusOrMinus 0.02)
                rares.basicShare() shouldBe ((if (code == "LEA") 5.0 else 4.0) / 121 plusOrMinus 0.015)
                rares.filter { it.typeLine.isBasicLand }.map { it.name }.toSet() shouldBe setOf("Island")
                packs.flatten().filter { it.typeLine.isBasicLand }.map { it.setCode }.toSet() shouldBe setOf(code)
            }
        }
    }

    test("Core Set 2021 opens its gain lands only in the land slot, half of the time") {
        val strategy = boosterGenerator.availableSets["M21"].shouldNotBeNull().boosterStrategy.shouldBeInstanceOf<LandSlotBooster>()
        val packs = List(2_000) { boosterGenerator.generateBooster("M21") }
        packs.none { pack -> pack.dropLast(1).any { it.name in strategy.nonbasicLandNames } } shouldBe true
        packs.count { it.last().name in strategy.nonbasicLandNames } / 2_000.0 shouldBe (0.5 plusOrMinus 0.05)
    }

    test("packs hold all five colors of common as often as their print runs give them") {
        // Shares of packs cut from the runs published at https://www.lethe.xyz/mtg/collation/. Independent draws give
        // 60%, 36%, 52%, 20% and 30%.
        val paper = mapOf("ONS" to 1.0, "KTK" to 1.0, "INV" to 0.71, "SOM" to 0.33, "RTR" to 0.66)
        for ((code, share) in paper) {
            val packs = List(3_000) { boosterGenerator.generateBooster(code) }
            val fiveColors = packs.count { pack ->
                pack.filter { it.metadata.rarity == Rarity.COMMON }.mapNotNull { it.colors.singleOrNull() }.toSet().size == 5
            }
            withClue(code) { fiveColors / 3_000.0 shouldBe (share plusOrMinus 0.05) }
        }
    }

    test("March of the Machine opens one battle and one transforming double-faced card per pack") {
        repeat(300) {
            val pack = boosterGenerator.generateBooster("MOM")
            withClue("pack ${pack.map { it.name }}") {
                pack.count { it.typeLine.isBattle } shouldBe 1
                pack.count { it.isDoubleFaced && !it.typeLine.isBattle } shouldBe 1
                pack.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
            }
        }
    }

    test("Crimson Vow opens a double-faced common and a double-faced uncommon-or-rare per pack") {
        repeat(300) {
            val pack = boosterGenerator.generateBooster("VOW")
            withClue("pack ${pack.map { it.name }}") {
                pack.count { it.isDoubleFaced } shouldBe 2
                pack.count { it.isDoubleFaced && it.metadata.rarity == Rarity.COMMON } shouldBe 1
                pack.count { it.metadata.rarity == Rarity.RARE || it.metadata.rarity == Rarity.MYTHIC } shouldBe 1
            }
        }
    }
})

/** The sets whose packs are cut from known print sheets, neighbor by neighbor. */
private val STRIPED_SETS = setOf("LEA", "LEB", "ARN", "ATQ", "LEG", "DRK", "FEM")

private val BASICS = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")

private fun CardDefinition.isPlaneswalker() = CardType.PLANESWALKER in typeLine.cardTypes
