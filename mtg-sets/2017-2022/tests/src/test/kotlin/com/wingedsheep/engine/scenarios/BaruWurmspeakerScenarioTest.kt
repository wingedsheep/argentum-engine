package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BaruWurmspeakerScenarioTest : ScenarioTestBase() {

    init {
        test("a boosted Craw Wurm reduces all seven generic mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Baru, Wurmspeaker")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Baru, Wurmspeaker")!!
            val ability = cardRegistry.getCard("Baru, Wurmspeaker")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            val wurms = game.state.getBattlefield().filter { game.state.projectedState.hasSubtype(it, "Wurm") }
            wurms.map { game.state.projectedState.getPower(it) }.sortedBy { it } shouldBe listOf(6, 8)
        }
    }
}
