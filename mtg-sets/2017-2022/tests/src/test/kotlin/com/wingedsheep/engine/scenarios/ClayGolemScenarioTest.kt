package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.ClayGolem
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ClayGolemScenarioTest : FunSpec({
    test("the die is rolled when paying the cost and its value is retained through resolution") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(ClayGolem))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val golem = game.putCreatureOnBattlefield(player, ClayGolem.name)
        game.giveColorlessMana(player, 6)
        val paid = game.submit(ActivateAbility(player, golem, ClayGolem.script.activatedAbilities.single().id))
        val roll = paid.events.filterIsInstance<DieRolledEvent>().single()
        roll.sides shouldBe 8
        game.state.projectedState.getPower(golem) shouldBe 4
        game.bothPass().events.filterIsInstance<DieRolledEvent>() shouldBe emptyList()
        game.state.projectedState.getPower(golem) shouldBe 4 + roll.result
    }
})
