package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.sth.cards.WalkingDream
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WalkingDreamScenarioTest : FunSpec({

    /** Whether a tapped Walking Dream is still tapped after its untap step in a three-player game. */
    fun staysTapped(firstOpponentCreatures: Int, secondOpponentCreatures: Int): Boolean {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + WalkingDream)
        val (you, first, second) = d.initMultiplayer(List(3) { Deck.of("Island" to 40) }, startingPlayer = 2)
        val dream = d.putCreatureOnBattlefield(you, "Walking Dream")
        d.tapPermanent(dream)
        repeat(firstOpponentCreatures) { d.putCreatureOnBattlefield(first, "Grizzly Bears") }
        repeat(secondOpponentCreatures) { d.putCreatureOnBattlefield(second, "Grizzly Bears") }
        d.passPriorityUntil(Step.UPKEEP, activePlayer = you)
        return d.isTapped(dream)
    }

    test("two opponents with one creature each don't hold it down") {
        staysTapped(1, 1) shouldBe false
    }

    test("a single opponent with two creatures does") {
        staysTapped(0, 2) shouldBe true
    }
})
