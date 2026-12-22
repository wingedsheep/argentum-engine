package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.vis.cards.DiamondKaleidoscope
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class DiamondKaleidoscopeScenarioTest : ScenarioTestBase() {

    init {
        test("a freshly created Prism can be sacrificed immediately for mana while the artifact is tapped") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Diamond Kaleidoscope")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()

            val artifact = game.findPermanent("Diamond Kaleidoscope")!!
            val (create, sacrifice) = DiamondKaleidoscope.activatedAbilities
            game.execute(ActivateAbility(game.player1Id, artifact, create.id)).error shouldBe null
            game.resolveStack()

            val prism = game.findPermanent("Prism Token")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = artifact,
                    abilityId = sacrifice.id,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(prism)),
                    manaColorChoice = Color.BLUE
                )
            ).error shouldBe null

            game.state.stack.size shouldBe 0
            game.isOnBattlefield("Prism Token") shouldBe false
            game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.blue shouldBe 1
        }
    }
}
