package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FieryJusticeScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent receiving life is distinct from the divided damage targets") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fiery Justice")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Fiery Justice").single(),
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(giant), ChosenTarget.Player(game.player2Id)),
                damageDistribution = mapOf(bears to 2, giant to 3)
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 25
        }
    }
}
