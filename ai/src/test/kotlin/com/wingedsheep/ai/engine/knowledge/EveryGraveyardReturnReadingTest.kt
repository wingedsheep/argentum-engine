package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Each player exiles all creature cards from their graveyard, then sacrifices all creatures they
 * control, then puts all cards they exiled this way onto the battlefield" (Living End, Living Death):
 * a sweep that pays off a stocked graveyard. The exile is only a stop on the way, so it is neither
 * graveyard hate nor fuel for a processor.
 */
class EveryGraveyardReturnReadingTest : FunSpec({
    fun named(name: String): CardDefinition = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("Living End and Living Death are sweepers that reward our graveyard, not hate") {
        for (card in listOf(named("Living End"), named("Living Death"))) withClue(card.name) {
            val tags = CardIntentAnalyzer.analyze(card).tags
            tags shouldContain IntentTag.SWEEPER
            tags shouldNotContain IntentTag.GRAVEYARD_HATE
            GraveyardSynergy.isPayoff(card) shouldBe true
            SynergyAxes.of(card).rewards shouldContain SynergyAxis.GRAVEYARD
            SynergyAxes.of(card).feeds shouldNotContain SynergyAxis.OPPONENT_EXILE
        }
    }

    test("a graveyard exiled for good is still hate and no payoff") {
        val crypt = named("Relic of Progenitus")
        CardIntentAnalyzer.analyze(crypt).tags shouldContain IntentTag.GRAVEYARD_HATE
        GraveyardSynergy.isPayoff(crypt) shouldBe false
    }
})
