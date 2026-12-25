package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LiberatedLivestockScenarioTest : ScenarioTestBase() {

    init {
        test("one slain creature makes three different tokens and the Cat can take an Aura from the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Liberated Livestock")
                .withCardInGraveyard(1, "Holy Strength")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Murder", game.findPermanent("Liberated Livestock")!!).error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInGraveyard(1, "Holy Strength")).error shouldBe null
            game.resolveStack()
            val tokens = game.state.getBattlefield().filter { game.state.projectedState.isCreature(it) }
            tokens.size shouldBe 3
            tokens.count { game.state.projectedState.hasSubtype(it, "Ox") } shouldBe 1
            tokens.count { game.state.projectedState.hasKeyword(it, Keyword.FLYING) } shouldBe 1
            val cat = tokens.single { game.state.projectedState.hasKeyword(it, Keyword.LIFELINK) }
            game.state.projectedState.getPower(cat) shouldBe 2
        }
    }
}
