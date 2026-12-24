package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.matchers.shouldBe

class StormCauldronScenarioTest : ScenarioTestBase() {

    init {
        test("the second land drop works and a mana tap returns the land via the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Storm Cauldron")
                .withCardsInHand(1, "Forest", 2).build()
            repeat(2) {
                val land = game.findCardsInHand(1, "Forest").first()
                game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            }
            val forest = game.findPermanents("Forest").first()
            game.execute(ActivateAbility(game.player1Id, forest, AbilityId.intrinsicMana(Color.GREEN.symbol))).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.findPermanents("Forest").size shouldBe 1
            game.isInHand(1, "Forest") shouldBe true
        }

        test("a land that sacrificed itself for mana stays in the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Storm Cauldron")
                .withCardOnBattlefield(1, "Crystal Vein")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Crystal Vein")!!,
                cardRegistry.getCard("Crystal Vein")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Crystal Vein") shouldBe true
        }
    }
}
