package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RiteOfAscensionScenarioTest : ScenarioTestBase() {
    init {
        test("two creatures attacking one player produce one attacking Klingon with haste") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rite of Ascension")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Raging Goblin")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Raging Goblin" to 2)).error shouldBe null
            game.resolveStack()
            val token = game.state.getBattlefield().single { game.state.getEntity(it)?.has<TokenComponent>() == true }
            val board = game.state.projectedState
            board.getPower(token) shouldBe 2
            board.getToughness(token) shouldBe 1
            ("Klingon" in board.getSubtypes(token)) shouldBe true
            ("Warrior" in board.getSubtypes(token)) shouldBe true
            board.hasKeyword(token, Keyword.HASTE) shouldBe true
            game.state.getEntity(token)?.has<TappedComponent>() shouldBe true
            game.state.getEntity(token)?.get<AttackingComponent>()?.defenderId shouldBe game.player2Id
        }
    }
}
