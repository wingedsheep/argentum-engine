package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SliverGravemotherScenarioTest : ScenarioTestBase() {

    init {
        test("a green Sliver can encore with only Islands at its mana value") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sliver Gravemother")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInGraveyard(1, "Muscle Sliver")
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val sliver = game.findCardsInGraveyard(1, "Muscle Sliver").single()
            val abilities = game.getLegalActions(1).mapNotNull { it.action as? ActivateAbility }
                .filter { it.sourceId in game.state.getGraveyard(game.player1Id) }
            abilities.single().sourceId shouldBe sliver
            game.execute(abilities.single()).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Muscle Sliver") shouldBe true
            val copy = game.findPermanent("Muscle Sliver")!!
            game.state.getEntity(copy)!!.has<TokenComponent>() shouldBe true
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
        }
    }
}
