package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class HeatWaveScenarioTest : ScenarioTestBase() {
    init {
        test("blue blockers are prohibited and each other blocker costs one life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Heat Wave")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Air Elemental")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val attacker = listOf("Hill Giant")
            game.declareBlockers(mapOf("Air Elemental" to attacker)).error shouldNotBe null
            game.getLifeTotal(2) shouldBe 20
            game.declareBlockers(mapOf("Grizzly Bears" to attacker, "Llanowar Elves" to attacker)).error shouldBe null
            val decision = game.state.pendingDecision as SelectManaSourcesDecision
            decision.prompt shouldBe "Pay 2 life to block with the declared creatures"
            game.getLifeTotal(2) shouldBe 20
            game.submitDecision(ManaSourcesSelectedResponse(decision.id, autoPay = true)).error shouldBe null
            game.getLifeTotal(2) shouldBe 18
        }
        test("a player may decline to pay life even for a mandatory block") {
            val game = scenario().withPlayers().withLifeTotal(2, 1)
                .withCardOnBattlefield(1, "Heat Wave")
                .withCardOnBattlefield(1, "Talruum Piper")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardOnBattlefield(2, "Sengir Vampire")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Talruum Piper" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Serra Angel" to listOf("Talruum Piper"))).error shouldBe null
            val decision = game.state.pendingDecision as SelectManaSourcesDecision
            game.submitDecision(ManaSourcesSelectedResponse(decision.id, declined = true)).error shouldBe null
            game.declareBlockers(emptyMap()).error shouldBe null
            game.getLifeTotal(2) shouldBe 1
        }
    }
}
