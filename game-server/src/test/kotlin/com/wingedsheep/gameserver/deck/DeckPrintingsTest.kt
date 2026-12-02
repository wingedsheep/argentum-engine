package com.wingedsheep.gameserver.deck

import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.gameserver.protocol.DeckEntryDTO
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.PrintingRef
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DeckPrintingsTest : FunSpec({

    fun printing(name: String, set: String, number: String) =
        Printing(oracleId = name, name = name, setCode = set, collectorNumber = number, scryfallId = null)

    val registry = PrintingRegistry().apply {
        register(printing("Lightning Bolt", "M10", "146"))
        register(printing("Counterspell", "7ED", "67"))
    }
    val bolt = PrintingRef("M10", "146")
    val counterspell = PrintingRef("7ED", "67")

    test("collects the entries' and the commanders' printings") {
        DeckPrintings.resolve(
            registry,
            listOf(DeckEntryDTO("Lightning Bolt", bolt), DeckEntryDTO("Forest")),
            commander = "Counterspell",
            commanderPrinting = counterspell,
        ) shouldBe mapOf("Lightning Bolt" to bolt, "Counterspell" to counterspell)
    }

    test("drops an unknown printing and one that shows another card") {
        DeckPrintings.resolve(
            registry,
            listOf(
                DeckEntryDTO("Lightning Bolt", counterspell),
                DeckEntryDTO("Forest", PrintingRef("XXX", "1")),
            ),
        ) shouldBe emptyMap()
    }

    test("writes the pin into the deck list and leaves the rest alone") {
        DeckPrintings.apply(mapOf("Lightning Bolt" to 4, "Forest" to 8), mapOf("Lightning Bolt" to bolt)) shouldBe
            mapOf("Lightning Bolt#M10-146" to 4, "Forest" to 8)
    }
})
