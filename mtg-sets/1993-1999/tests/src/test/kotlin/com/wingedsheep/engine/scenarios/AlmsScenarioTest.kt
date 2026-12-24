package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class AlmsScenarioTest : ScenarioTestBase() {
    init {
        test("only the uppermost card is legal payment, and automatic payment prevents one damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Alms")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Forest")
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val alms = cardRegistry.getCard("Alms")!!
            alms.readsGraveyardOrder shouldBe true
            val shield = ActivateAbility(
                game.player1Id, game.findPermanent("Alms")!!, alms.script.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(giant))
            )
            val buried = game.findCardsInGraveyard(1, "Island")
            game.execute(shield.copy(costPayment = AdditionalCostPayment(exiledCards = buried))).error shouldNotBe null
            game.execute(shield).error shouldBe null
            game.isInExile(1, "Forest") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
