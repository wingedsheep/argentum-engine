package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class DenseFoliageScenarioTest : ScenarioTestBase() {
    init {
        test("neither player can aim a spell at a creature but abilities remain legal") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dense Foliage")
                .withCardOnBattlefield(1, "Prodigal Sorcerer")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Prodigal Sorcerer")!!,
                cardRegistry.getCard("Prodigal Sorcerer")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
