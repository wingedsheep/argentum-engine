package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.definitions.roe.cards.EmrakulTheAeonsTorn
import com.wingedsheep.mtg.sets.definitions.roe.cards.UlamogTheInfiniteGyre
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "When this is put into a graveyard from anywhere, its owner shuffles their graveyard into their
 * library" (the Eldrazi titans) and "shuffle your graveyard into your library" (Feldon's Cane):
 * our own spent cards back where we can draw them, a deck-out staved off — recursion. Another
 * player's graveyard shuffled away is graveyard hate, never a refill of ours. The titans' trigger
 * only watches the card arrive in the graveyard, so it does not make them graveyard payoffs.
 */
class GraveyardRefillReadingTest : FunSpec({

    fun refillTrigger(card: com.wingedsheep.sdk.model.CardDefinition) =
        card.script.triggeredAbilities.single { (it.trigger as? EventPattern.ZoneChangeEvent)?.to == Zone.GRAVEYARD }

    test("the Eldrazi titans' graveyard shuffle reads as recursion") {
        for (card in listOf(EmrakulTheAeonsTorn, UlamogTheInfiniteGyre)) {
            withClue(card.name) {
                CardIntentAnalyzer.analyzeEffect(refillTrigger(card).effect).tags shouldContain IntentTag.RECURSION
            }
        }
    }

    test("shuffling our own graveyard into our library reads as recursion, an opponent's does not") {
        val ours = Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.Controller)
        CardIntentAnalyzer.analyzeEffect(ours).tags shouldContain IntentTag.RECURSION

        val theirs = Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.PlayerRef(Player.TargetOpponent))
        CardIntentAnalyzer.analyzeEffect(theirs).tags shouldNotContain IntentTag.RECURSION
    }

    test("a put-into-a-graveyard trigger that refills the library is no graveyard payoff") {
        GraveyardSynergy.isPayoff(EmrakulTheAeonsTorn) shouldBe false
        GraveyardSynergy.isPayoff(UlamogTheInfiniteGyre) shouldBe false
    }
})
