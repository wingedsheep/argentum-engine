package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class AbeyanceScenarioTest : ScenarioTestBase() {
    init {
        test("the affected player can cast a creature but cannot cast a burn spell or use a nonmana ability") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Abeyance")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Prodigal Sorcerer")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpellTargetingPlayer(1, "Abeyance", 1).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldNotBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Prodigal Sorcerer")!!,
                cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldNotBe null
            game.castSpell(1, "Grizzly Bears").error shouldBe null
        }
    }
}
