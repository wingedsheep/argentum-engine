package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PucasCovenantScenarioTest : ScenarioTestBase() {

    init {
        test("only another affordable permanent can be returned") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Puca's Covenant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 2)))
            }
            game.castSpell(1, "Lightning Bolt", subject).error shouldBe null
            game.resolveStack()
            val options = (game.state.pendingDecision as ChooseTargetsDecision).legalTargets.getValue(0)
            val elves = game.findCardsInGraveyard(1, "Llanowar Elves").single()
            val land = game.findCardsInGraveyard(1, "Forest").single()
            options.toSet() shouldBe setOf(elves, land)
            game.selectTargets(listOf(elves)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Llanowar Elves") shouldBe true
        }
    }
}
