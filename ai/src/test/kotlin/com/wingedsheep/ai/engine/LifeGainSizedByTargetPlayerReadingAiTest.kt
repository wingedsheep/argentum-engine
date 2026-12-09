package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * "You gain 1 life for each black and/or red permanent target opponent controls" — Kithkin Zealot's
 * enters trigger. The controller gains; the targeted player only sizes the gain through a
 * battlefield count. Unread, no leaf aimed at the slot and it read [TargetPolarity.UNKNOWN]
 * ("can't tell if this helps or hurts").
 */
class LifeGainSizedByTargetPlayerReadingAiTest : ScenarioTestBase() {

    init {
        test("a life gain sized by what the targeted opponent controls keeps the slot open instead of unread") {
            val trigger = cardRegistry.getCard("Kithkin Zealot")!!.script.triggeredAbilities.single()

            TargetPolarityAnalyzer.forRequirements(
                trigger.effect,
                listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements,
            ) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }
    }
}
