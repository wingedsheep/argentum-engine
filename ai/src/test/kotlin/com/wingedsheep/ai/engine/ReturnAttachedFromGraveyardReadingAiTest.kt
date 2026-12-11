package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import io.kotest.matchers.shouldBe

/**
 * "Return target Aura or Equipment card from your graveyard to the battlefield attached to a
 * creature you control" (One Last Job's third mode, `PutOntoBattlefieldAttachedToChosenEffect`):
 * the named card is the one we get back, so the slot is a gift — the best card is the one to name,
 * like any graveyard-to-battlefield recursion. Unread, the slot had no polarity at all.
 */
class ReturnAttachedFromGraveyardReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("the attach-on-return mode reads its graveyard slot as beneficial") {
            val spell = cardRegistry.getCard("One Last Job")!!.script.spellEffect as ModalEffect
            val mode = spell.modes[2]
            intents.effectTargetPolarities(mode.effect, mode.targetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }
    }
}
