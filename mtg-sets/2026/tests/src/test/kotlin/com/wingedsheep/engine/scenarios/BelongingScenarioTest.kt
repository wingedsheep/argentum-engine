package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BelongingScenarioTest : ScenarioTestBase() {

    init {
        test("creates three changelings") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Belonging")
                .withLandsOnBattlefield(1, "Plains", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Belonging").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val tokens = game.findPermanents("Shapeshifter Token")
            tokens.size shouldBe 3
            tokens.all { game.state.projectedState.hasKeyword(it, Keyword.CHANGELING) } shouldBe true
        }

        test("encore copies the graveyard card and its entry trigger") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Belonging")
                .withLandsOnBattlefield(1, "Plains", 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findCardsInGraveyard(1, "Belonging").single()
            val ability = cardRegistry.getCard("Belonging")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id).contains(source) shouldBe true
            game.findPermanents("Shapeshifter Token").size shouldBe 3
            val copy = game.state.getBattlefield().single { game.state.projectedState.getPower(it) == 6 }
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
        }
    }
}
