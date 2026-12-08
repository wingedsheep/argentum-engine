package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Knotvine Mystic (CON) — "{1}, {T}: Add {R}{G}{W}." */
class KnotvineMysticScenarioTest : ScenarioTestBase() {
    init {
        test("{1}, tap: adds red, green and white") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Knotvine Mystic", summoningSickness = false)
                .withLandsOnBattlefield(1, "Wastes", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val mystic = game.findPermanent("Knotvine Mystic")!!
            val abilityId = cardRegistry.requireCard("Knotvine Mystic").script.activatedAbilities[0].id
            game.execute(ActivateAbility(game.player1Id, mystic, abilityId)).error shouldBe null

            val pool = game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()
            pool?.getAmount(Color.RED) shouldBe 1
            pool?.getAmount(Color.GREEN) shouldBe 1
            pool?.getAmount(Color.WHITE) shouldBe 1
            pool?.getAmount(Color.BLUE) shouldBe 0
        }
    }
}
