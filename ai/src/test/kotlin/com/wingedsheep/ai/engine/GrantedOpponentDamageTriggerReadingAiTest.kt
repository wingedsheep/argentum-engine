package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Until end of turn, creatures you control gain 'whenever this creature deals damage to an
 * opponent, you may return target creature that player controls to its owner's hand'" (Arm with
 * Aether): any damage, not only combat's, but a creature hitting a player is this turn's attack
 * connecting — the same [IntentTag.COMBAT_ENHANCEMENT] a combat-damage trigger grant reads as
 * (GrantedCombatDamageTriggerReadingAiTest). The bounce waits on the hit, so it is not read as
 * removal the cast delivers by itself.
 */
class GrantedOpponentDamageTriggerReadingAiTest : ScenarioTestBase() {

    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!).tags

    init {
        test("an until-end-of-turn damage-to-an-opponent trigger grant reads as a combat enhancement") {
            tags("Arm with Aether") shouldContain IntentTag.COMBAT_ENHANCEMENT
            withClue("the bounce needs a creature to connect; the cast removes nothing by itself") {
                tags("Arm with Aether") shouldNotContain IntentTag.REMOVAL
            }
        }

        test("Arm with Aether reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Arm with Aether")!!)
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }
    }
}
