package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.SoldeviAdnate
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SoldeviAdnateScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(SoldeviAdnate)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("sacrificing a colorless artifact creature produces its mana value in black") {
        val d = driver()
        val me = d.player1
        val priest = d.putCreatureOnBattlefield(me, "Soldevi Adnate")
        d.removeSummoningSickness(priest)
        val artifact = d.putCreatureOnBattlefield(me, "Frogmite")
        d.submit(ActivateAbility(
            playerId = me,
            sourceId = priest,
            abilityId = SoldeviAdnate.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(artifact))
        )).error shouldBe null
        d.getGraveyard(me).contains(artifact) shouldBe true
        d.state.getEntity(me)!!.get<ManaPoolComponent>()!!.black shouldBe 4
    }
})
