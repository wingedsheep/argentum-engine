package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CountNefariaScenarioTest : ScenarioTestBase() {

    init {
        test("a permanent sacrificed for an ability unlocks the three-mana discount") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Count Nefaria")
                .withCardOnBattlefield(1, "Mogg Fanatic")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            (game.castSpell(1, "Count Nefaria").error != null) shouldBe true
            val fanatic = game.findPermanent("Mogg Fanatic")!!
            val ability = cardRegistry.getCard("Mogg Fanatic")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, fanatic, ability.id, targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Count Nefaria").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Count Nefaria") shouldBe true
        }
    }
}
