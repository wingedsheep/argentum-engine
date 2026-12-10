package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.Effects
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * A gather from our own graveyard moved back to hand with no target naming the card — "Return a
 * card at random from your graveyard to your hand, then reorder your graveyard as you choose"
 * (Fossil Find) — reads as [IntentTag.RECURSION], and the effect heuristic now prices that reading
 * like the targeted return it stands for. Before, the pipeline scored zero and the card rated as a
 * blank spell. The trailing reorder reads fully and adds nothing.
 */
class GraveyardGatherToHandRatingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("Fossil Find reads fully as recursion and its heuristic rating credits the return") {
            val card = cardRegistry.getCard("Fossil Find")!!
            AiReadingAudit.read(card).readFully shouldBe true
            intents.forName("Fossil Find")!!.tags shouldContain IntentTag.RECURSION
            withClue("the regrowth pipeline is worth more than the spell's bare base value") {
                val reorderOnly = card.copy(name = "Fossil Find (reorder only)",
                    script = card.script.copy(spellEffect = Effects.ReorderGraveyard()))
                LimitedCardRater.heuristicRate(card) shouldBeGreaterThan LimitedCardRater.heuristicRate(reorderOnly)
            }
        }

        test("a graveyard shuffled back into the library is not priced as regrowth") {
            val elixir = cardRegistry.getCard("Elixir of Immortality")!!
            elixir.script.activatedAbilities.forEach { ability ->
                CardIntentAnalyzer.regrowsOwnGraveyard(ability.effect) shouldBe false
            }
            CardIntentAnalyzer.regrowsOwnGraveyard(cardRegistry.getCard("Fossil Find")!!.script.spellEffect!!) shouldBe true
        }
    }
}
