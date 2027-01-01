package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.random.Random

class StripedSheetTest : FunSpec({

    fun card(name: String, type: String = "Sorcery") =
        CardDefinition(name = name, manaCost = ManaCost.ZERO, typeLine = TypeLine.parse(type))

    // Row 0 is the top of the sheet, column 0 its left edge: "r2c3" lies in the third row, fourth column.
    fun grid(rows: Int, columns: Int) = List(rows) { r -> List(columns) { c -> "r${r}c$c" } }
    fun pool(rows: List<List<String>>) = rows.flatten().distinct().map { card(it) }

    fun packs(sheet: StripedSheet, count: Int, pool: List<CardDefinition> = pool(sheet.rows), seed: Int = 1994): List<List<String>> {
        val random = Random(seed)
        val booster = PrintSheetBooster(listOf(sheet))
        return List(count) { booster.generate(pool, random).map { it.name } }
    }

    test("a stripe is taken column by column, bottom to top and right to left, then the stripe above it") {
        // Two rows a stripe on a 4 x 3 sheet: the whole sheet is two stripes, and the sequence is a fixed loop.
        val sheet = StripedSheet(slots = 12, grid(4, 3), stripeHeights = listOf(2))
        val lowerFirst = listOf(
            "r3c2", "r2c2", "r3c1", "r2c1", "r3c0", "r2c0",
            "r1c2", "r0c2", "r1c1", "r0c1", "r1c0", "r0c0",
        )
        // The same walk with the stripes offset by a row, so the sheet wraps from its top row to its bottom row.
        val offset = listOf(
            "r0c2", "r3c2", "r0c1", "r3c1", "r0c0", "r3c0",
            "r2c2", "r1c2", "r2c1", "r1c1", "r2c0", "r1c0",
        )
        fun rotations(loop: List<String>) = loop.indices.map { loop.drop(it) + loop.take(it) }
        packs(sheet, 2_000).toSet() shouldBe (rotations(lowerFirst) + rotations(offset)).toSet()
    }

    test("stripe heights follow each other in order") {
        val sheet = StripedSheet(slots = 7, grid(7, 2), stripeHeights = listOf(2, 3))
        val seen = packs(sheet, 4_000).toSet()
        // A height-2 stripe on rows 5-6, followed by a height-3 stripe on rows 2-4.
        seen shouldContain listOf("r6c1", "r5c1", "r6c0", "r5c0", "r4c1", "r3c1", "r2c1")
        // A height-3 stripe on rows 4-6, followed by a height-2 stripe on rows 2-3.
        seen shouldContain listOf("r5c1", "r4c1", "r6c0", "r5c0", "r4c0", "r3c1", "r2c1")
        // Two height-2 stripes never stack.
        seen.contains(listOf("r6c1", "r5c1", "r6c0", "r5c0", "r4c1", "r3c1", "r4c0")) shouldBe false
    }

    test("every position on the sheet opens equally often") {
        val sheet = StripedSheet(slots = 6, grid(11, 11), stripeHeights = listOf(2, 3, 4, 4, 3, 5))
        val packs = packs(sheet, 60_000)
        val opened = packs.flatten().groupingBy { it }.eachCount()
        for (name in sheet.rows.flatten()) withClue(name) {
            opened.getValue(name).toDouble() / packs.size shouldBe (6.0 / 121 plusOrMinus 0.006)
        }
    }

    test("a card printed twice side by side can open twice in one pack") {
        val rows = listOf(listOf("A", "B"), listOf("A", "C"), listOf("D", "E"))
        val sheet = StripedSheet(slots = 2, rows, stripeHeights = listOf(3))
        sheet.cardCounts shouldBe mapOf("A" to 2, "B" to 1, "C" to 1, "D" to 1, "E" to 1)
        packs(sheet, 200) shouldContain listOf("A", "A")
    }

    test("a split sheet fills a pack from one half, in proportion to its size") {
        val sheet = StripedSheet(slots = 3, grid(11, 11), stripeHeights = listOf(2, 3, 4), splitAfterRow = 6)
        val halves = packs(sheet, 11_000).map { pack -> pack.map { it.substringAfter('r').substringBefore('c').toInt() < 6 }.toSet() }
        halves.all { it.size == 1 } shouldBe true
        halves.count { it == setOf(true) } / 11_000.0 shouldBe (6.0 / 11 plusOrMinus 0.02)
    }

    test("a banned card is passed over and the pack keeps its size") {
        val rows = grid(5, 5)
        val sheet = StripedSheet(slots = 6, rows, stripeHeights = listOf(2, 3))
        val pool = pool(rows).filter { it.name != "r2c2" }
        for (pack in packs(sheet, 500, pool)) {
            pack shouldHaveSize 6
            pack.contains("r2c2") shouldBe false
        }
        packs(sheet, 5, pool = listOf(card("off sheet"))).flatten() shouldBe emptyList()
    }

    test("basic lands on the sheet open in any of their arts, though the pool holds none") {
        val sheet = StripedSheet(slots = 2, listOf(listOf("Island", "Bolt"), listOf("Bolt", "Island")), stripeHeights = listOf(1))
        val islands = listOf("288", "289").map { number ->
            card("Island", "Basic Land — Island").let { it.copy(metadata = it.metadata.copy(collectorNumber = number)) }
        }
        val booster = PrintSheetBooster(listOf(sheet), basicLands = islands)
        val random = Random(7)
        val opened = List(200) { booster.generate(listOf(card("Bolt")), random) }.flatten()
        opened.filter { it.name == "Island" }.map { it.metadata.collectorNumber }.toSet() shouldBe setOf("288", "289")
        opened.map { it.name } shouldContainAll listOf("Bolt")
        shouldThrow<IllegalArgumentException> { PrintSheetBooster(listOf(sheet), basicLands = listOf(card("Bolt"))) }
    }

    test("a sheet that can't be collated is refused") {
        shouldThrow<IllegalArgumentException> { StripedSheet(1, listOf(listOf("A", "B"), listOf("C")), listOf(1)) }
        shouldThrow<IllegalArgumentException> { StripedSheet(1, grid(3, 3), listOf(4)) }
        shouldThrow<IllegalArgumentException> { StripedSheet(1, grid(6, 3), listOf(4), splitAfterRow = 3) }
        shouldThrow<IllegalArgumentException> { StripedSheet(1, grid(3, 3), listOf(1), splitAfterRow = 3) }
    }
})
