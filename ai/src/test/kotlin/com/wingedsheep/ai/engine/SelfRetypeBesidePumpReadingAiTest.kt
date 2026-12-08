package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * Paragon of the Amesha's "until end of turn, this creature becomes an Angel, gets +3/+3, and gains
 * flying and lifelink": the type change is gone at cleanup with the pump and grants it rides on, so
 * the whole activation is one end-of-turn payoff the hold policy times as a fight is.
 */
class SelfRetypeBesidePumpReadingAiTest : ScenarioTestBase() {
    init {
        test("a self type change beside a self pump is timed with the pump") {
            val paragon = cardRegistry.requireCard("Paragon of the Amesha")
            val ability = paragon.script.activatedAbilities.single()
            ExpiringGrantWindow.hasExpiringReading(ability.effect, creatureGrants = true, source = paragon) shouldBe true
            AiReadingAudit.read(paragon).readFully shouldBe true
        }
    }
}
