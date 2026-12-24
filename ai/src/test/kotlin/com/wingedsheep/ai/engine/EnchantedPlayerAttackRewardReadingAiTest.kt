package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class EnchantedPlayerAttackRewardReadingAiTest : ScenarioTestBase() {
    init {
        test("rewarding the attacker hurts the defender while the attacker can tap or untap either side") {
            val card = cardRegistry.requireCard("Curse of Inertia")
            val trigger = card.script.triggeredAbilities.single()
            val intents = IntentCatalog.of(cardRegistry)
            withClue("the enchant target is the player we want attacked") {
                intents.spellTargetPolarities(card.name) shouldBe listOf(TargetPolarity.HARMFUL)
            }
            withClue("the attacker can tap a blocker or untap an attacker") {
                intents.effectTargetPolarities(
                    trigger.effect, listOfNotNull(trigger.targetRequirement), card.name,
                ) shouldBe listOf(TargetPolarity.FLEXIBLE)
            }
        }
    }
}
