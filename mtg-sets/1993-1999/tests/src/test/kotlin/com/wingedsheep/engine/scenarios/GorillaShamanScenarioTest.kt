package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.GorillaShaman
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class GorillaShamanScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(GorillaShaman)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("one artifact with mana value one costs three mana to destroy") {
        val d = driver()
        val me = d.player1
        val shaman = d.putCreatureOnBattlefield(me, "Gorilla Shaman")
        val artifact = d.putPermanentOnBattlefield(d.player2, "Sol Ring")
        val destroy = ActivateAbility(
            me, shaman, GorillaShaman.activatedAbilities.single().id,
            listOf(ChosenTarget.Permanent(artifact)), xValue = 1
        )
        d.giveColorlessMana(me, 2)
        d.submitExpectFailure(destroy)
        d.giveColorlessMana(me, 1)
        d.submitExpectFailure(destroy.copy(xValue = 0))
        d.submit(destroy).error shouldBe null
        d.bothPass()
        d.getGraveyard(d.player2).contains(artifact) shouldBe true
    }
})
