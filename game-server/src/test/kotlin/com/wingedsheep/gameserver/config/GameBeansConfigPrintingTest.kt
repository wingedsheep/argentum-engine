package com.wingedsheep.gameserver.config

import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.gameserver.deck.DeckValidator
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Guards the deckbuilder default-printing wiring against the regression where a set that ships
 * showcase/borderless variant printings (e.g. Lorwyn Eclipsed) had its catalog default to a
 * variant art instead of the standard frame.
 *
 * The canonical printing of a card is *synthesised* from its `CardDefinition` metadata, while
 * the variants are explicit `Printing` rows carrying their set's release date. `GameBeansConfig`
 * must stamp the same release date onto the canonical printing so the two tie on date and the
 * `isAlternateFrame` tiebreaker can pick the plain one — otherwise the canonical printing dates
 * to `null`, sorts last, and a showcase/borderless variant wins the default slot.
 */
class GameBeansConfigPrintingTest : FunSpec({

    val config = GameBeansConfig(GameProperties())
    val cardRegistry = config.cardRegistry()
    val printingRegistry = config.printingRegistry(cardRegistry)

    test("supplementary decks contain only the playable variant cards and stay out of regular decks") {
        val validator = DeckValidator(cardRegistry)
        for ((variant, size) in mapOf(
            CommanderVariant.MARCH_OF_THE_MACHINE to 50,
            CommanderVariant.DOCTOR_WHO to 40,
            CommanderVariant.ARCHENEMY to 40,
        )) {
            val names = variant.deck(cardRegistry)
            names.distinct().size shouldBe size
            for (name in names) {
                val definition = cardRegistry.requireCard(name)
                definition.isLandscapePrint shouldBe variant.isPlanar
                val script = definition.script
                (script.triggeredAbilities.isNotEmpty() || script.staticAbilities.isNotEmpty() ||
                    script.replacementEffects.isNotEmpty()) shouldBe true
            }
            val result = validator.validate(mapOf(names.first() to 60))
            result.errors.map { it.code } shouldContain "SUPPLEMENTARY_CARD"
        }
    }

    test("ECL canonical printing is stamped with the set release date") {
        // Dawnhand Dissident ships a plain printing (#98) plus a showcase/borderless variant.
        // The synthesised canonical printing must inherit ECL's release date from the stamp.
        val plain = printingRegistry.getPrinting("ECL", "98").shouldNotBeNull()
        plain.releaseDate shouldBe "2026-01-23"
        plain.isAlternateFrame shouldBe false
    }

    test("ECL deckbuilder default is the plain frame, not the showcase/borderless variant") {
        val default = printingRegistry.defaultPrinting("Dawnhand Dissident").shouldNotBeNull()
        default.collectorNumber shouldBe "98"
        default.isAlternateFrame shouldBe false
    }

    test("catalog printings (FDN's Massacre Wurm reprint) are pinnable but never the default") {
        val fdn = printingRegistry.getPrinting("FDN", "754").shouldNotBeNull()
        fdn.name shouldBe "Massacre Wurm"
        printingRegistry.pickablePrintingsOf("Massacre Wurm").map { it.ref } shouldContain fdn.ref
        // The newest printing of all, yet the catalog default stays an authored one.
        printingRegistry.printingsOf("Massacre Wurm").map { it.ref } shouldNotContain fdn.ref
        printingRegistry.defaultPrinting("Massacre Wurm").shouldNotBeNull().ref shouldNotBe fdn.ref
    }
})
