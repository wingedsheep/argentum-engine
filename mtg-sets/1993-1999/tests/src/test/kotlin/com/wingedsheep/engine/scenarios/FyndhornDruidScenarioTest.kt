package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FyndhornDruidScenarioTest : ScenarioTestBase() {
    init {
        test("the attacker remembers being blocked when killed after combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fyndhorn Druid")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Wall of Wood")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Fyndhorn Druid" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Wood" to listOf("Fyndhorn Druid"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Fyndhorn Druid")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
        }

        test("dying as a blocker does not count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Fyndhorn Druid")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Fyndhorn Druid" to listOf("Hill Giant"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.findPermanent("Fyndhorn Druid") shouldBe null
            game.getLifeTotal(2) shouldBe 20
        }

        test("becoming blocked by an effect counts, with no blocking creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fyndhorn Druid")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(2, "Dazzling Beauty")
                .withLandsOnBattlefield(2, "Plains", 3)
                .build()
            val druid = game.findPermanent("Fyndhorn Druid")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Fyndhorn Druid" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(emptyMap()).error shouldBe null
            game.passPriority() // the active player passes first (CR 509.2)
            game.castSpell(2, "Dazzling Beauty", druid).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", druid).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
        }
    }
}
