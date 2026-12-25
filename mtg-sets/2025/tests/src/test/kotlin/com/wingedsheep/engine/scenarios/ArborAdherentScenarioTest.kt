package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ArborAdherent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ArborAdherentScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ArborAdherent)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("mana production excludes the source and opposing creatures") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val druid = d.putCreatureOnBattlefield(me, ArborAdherent.name)
        d.removeSummoningSickness(druid)
        d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putCreatureOnBattlefield(opp, "Craw Wurm")
        d.submit(ActivateAbility(me, druid, ArborAdherent.activatedAbilities[1].id)).error shouldBe null
        val decision = d.pendingDecision as ChooseColorDecision
        d.submitDecision(me, ColorChosenResponse(decision.id, Color.GREEN)).error shouldBe null
        d.state.getEntity(me)?.get<ManaPoolComponent>()?.green shouldBe 2
    }
})
