package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class GhoulsNightOutScenarioTest : ScenarioTestBase() {
    init {
        test("the caster chooses from every graveyard and controls all returned Zombies") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ghouls' Night Out")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .build()
            val giant = game.findCardsInGraveyard(2, "Hill Giant").single()
            game.castSpell(1, "Ghouls' Night Out").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.playerId shouldBe game.player1Id
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            for (id in listOf(giant, game.findPermanent("Grizzly Bears")!!)) {
                projected.getController(id) shouldBe game.player1Id
                projected.hasSubtype(id, "Zombie") shouldBe true
                projected.hasKeyword(id, Keyword.DECAYED) shouldBe true
            }
            projected.getColors(giant) shouldBe setOf("BLACK", "RED")
            projected.hasSubtype(giant, "Giant") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
        }
    }
}
