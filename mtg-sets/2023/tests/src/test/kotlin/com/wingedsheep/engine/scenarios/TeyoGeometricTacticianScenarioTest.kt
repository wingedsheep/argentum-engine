package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.cmm.cards.TeyoGeometricTactician
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TeyoGeometricTacticianScenarioTest : FunSpec({
    test("the chosen direction restricts attackers to the nearest opposing seat") {
        val game = GameTestDriver().apply { registerCards(TestCards.all + TeyoGeometricTactician) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bear = game.putCreatureOnBattlefield(you, "Grizzly Bears")
        game.removeSummoningSickness(bear)
        val teyo = game.putCardInHand(you, "Teyo, Geometric Tactician")
        game.giveMana(you, Color.WHITE, 3)
        game.castSpell(you, teyo).error shouldBe null
        fun resolve() {
            var guard = 0
            while (game.stackSize > 0 && !game.isPaused && guard++ < 30) {
                game.passPriority(game.state.priorityPlayerId!!)
            }
        }
        resolve()
        game.findPermanent(you, "Wall Token") shouldNotBe null
        val ability = TeyoGeometricTactician.script.activatedAbilities.last()
        game.submit(ActivateAbility(you, teyo, ability.id)).error shouldBe null
        resolve()
        val choice = game.state.pendingDecision as ChooseOptionDecision
        game.submitDecision(you, OptionChosenResponse(choice.id, choice.options.indexOf("Right"))).error shouldBe null
        resolve()
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        game.declareAttackers(you, listOf(bear), left).error shouldNotBe null
        game.declareAttackers(you, listOf(bear), right).error shouldBe null
    }
})
