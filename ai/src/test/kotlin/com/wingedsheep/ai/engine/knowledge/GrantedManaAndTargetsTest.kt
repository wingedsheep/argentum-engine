package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GrantedManaAndTargetsTest : ScenarioTestBase() {
    init {
        for (name in listOf(
            "Fire Nation Turret", "Iroh, Dragon of the West", "Katara's Reversal",
            "Chong and Lily, Nomads", "Nyla, Shirshu Sleuth",
        )) {
            test("the AI reads every target and ability of $name") {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(name)) { cardRegistry.getCard(it) }
                reading.readFully shouldBe true
            }
        }
    }
}
