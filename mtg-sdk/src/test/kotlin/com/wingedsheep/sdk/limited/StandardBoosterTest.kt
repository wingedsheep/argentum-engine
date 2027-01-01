package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.ScryfallMetadata
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.random.Random

class StandardBoosterTest : FunSpec({

    fun cards(count: Int, cost: String, rarity: Rarity = Rarity.COMMON) = (1..count).map {
        CardDefinition(
            name = "$rarity $cost $it",
            manaCost = ManaCost.parse(cost),
            typeLine = TypeLine.parse("Creature — Bear"),
            creatureStats = CreatureStats(2, 2),
            metadata = ScryfallMetadata(rarity = rarity),
        )
    }
    val rest = cards(20, "{1}", Rarity.UNCOMMON) + cards(20, "{1}", Rarity.RARE)
    // Torment's commons, with some that have no color or two.
    val commons = cards(8, "{W}") + cards(11, "{U}") + cards(17, "{B}") + cards(11, "{R}") + cards(8, "{G}") + cards(6, "{1}") + cards(5, "{W}{U}")
    val balanced = StandardBooster(mythicChance = 0.0, commonOfEachColorChance = 1.0)

    test("a common of each color in every pack, and every common equally often") {
        val random = Random(2002)
        val packs = List(20_000) { balanced.generate(commons + rest, random) }
        for (pack in packs) {
            pack.map { it.name }.toSet().size shouldBe 15
            pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
            pack.filter { it.metadata.rarity == Rarity.COMMON }.mapNotNull { it.colors.singleOrNull() } shouldContainAll Color.entries
        }
        val opened = packs.flatten().groupingBy { it.name }.eachCount()
        for (common in commons) withClue(common.name) {
            opened.getValue(common.name).toDouble() / packs.size shouldBe (11.0 / commons.size plusOrMinus 0.02)
        }
    }

    test("the chance sets how many packs are sure of five colors, and every common still opens equally often") {
        fun fiveColorRate(chance: Double): Double {
            val random = Random(2011)
            val packs = List(20_000) { balanced.copy(commonOfEachColorChance = chance).generate(commons + rest, random) }
            val opened = packs.flatten().groupingBy { it.name }.eachCount()
            for (common in commons) withClue(common.name) {
                opened.getValue(common.name).toDouble() / packs.size shouldBe (11.0 / commons.size plusOrMinus 0.02)
            }
            return packs.count { pack ->
                pack.filter { it.metadata.rarity == Rarity.COMMON }.mapNotNull { it.colors.singleOrNull() }.toSet().size == 5
            } / 20_000.0
        }
        val independent = fiveColorRate(0.0)
        fiveColorRate(0.5) shouldBe (independent + 0.5 * (1 - independent) plusOrMinus 0.02)
    }

    test("a pool missing a color fills the pack with the others") {
        val pack = balanced.generate(cards(9, "{W}") + cards(9, "{B}") + rest, Random(1))
        pack.count { it.metadata.rarity == Rarity.COMMON } shouldBe 11
        pack.flatMap { it.colors } shouldContainAll listOf(Color.WHITE, Color.BLACK)
    }

    test("too few commons for five colors") {
        shouldThrow<IllegalArgumentException> { StandardBooster(commons = 4, commonOfEachColorChance = 1.0) }
    }
})
