package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class EyeOfOjerTaqScenarioTest : ScenarioTestBase() {

    init {
        test("unrelated materials cannot be used and the shared card type is recorded") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Eye of Ojer Taq")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Eye of Ojer Taq")!!
            val craft = cardRegistry.getCard("Eye of Ojer Taq")!!.script.activatedAbilities.last()
            fun craftWith(other: String) = game.execute(ActivateAbility(
                game.player1Id, source, craft.id,
                costPayment = AdditionalCostPayment(exiledCards = listOf("Grizzly Bears", other).map {
                    game.findCardsInGraveyard(1, it).single()
                })
            ))

            (craftWith("Forest").error != null) shouldBe true
            craftWith("Hill Giant").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val observatory = game.state.getEntity(source)!!
            observatory.has<TappedComponent>() shouldBe true
            observatory.get<CastChoicesComponent>()!!.chosen[ChoiceSlot."Eye of Ojer Taq"_TYPE] shouldBe ChoiceValue.TextChoice("Creature")
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
        }
    }
}
