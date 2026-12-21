package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * "Target player takes an extra turn after this one" (Time Warp, Walk the Aeons) is a gift to the
 * player it names, so its slot reads [TargetPolarity.BENEFICIAL]. Unread, the slot was an unknown in
 * the reading audit and the AI had no prior against handing the turn to its opponent.
 *
 * Emrakul, the Promised End hands the extra turn to the opponent whose next turn it hijacks: the
 * turn only gives back the one the hijack took, so that slot stays [TargetPolarity.HARMFUL].
 */
class ExtraTurnTargetReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("a target player who takes an extra turn reads beneficial to that player") {
            intents.spellTargetPolarities("Walk the Aeons") shouldBe listOf(TargetPolarity.BENEFICIAL)
            intents.spellTargetPolarities("Time Warp") shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("an extra turn given back after a hijacked turn reads harmful to that player") {
            val trigger = cardRegistry.getCard("Emrakul, the Promised End")!!.triggeredAbilities.single()
            intents.effectTargetPolarities(trigger.effect, trigger.allTargetRequirements) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }
    }
}
