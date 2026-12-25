package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class OracleEnVecScenarioTest : ScenarioTestBase() {
    init {
        test("only the chosen creature may attack on the next turn and it must attack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oracle en-Vec")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Oracle en-Vec")!!,
                cardRegistry.getCard("Oracle en-Vec")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1, "Hill Giant" to 1)).error shouldNotBe null
            game.declareAttackers(emptyMap()).error shouldNotBe null
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
        }
    }
}
