package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AminatouTheFateshifterScenarioTest : FunSpec({
    test("the ultimate passes every other nonland permanent around the table at once") {
        val game = GameTestDriver().apply { registerCards(TestCards.all) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Island" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val aminatou = game.putPermanentOnBattlefield(you, "Aminatou, the Fateshifter")
        game.replaceState(game.state.updateEntity(aminatou) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 6)) })
        val mine = game.putCreatureOnBattlefield(you, "Grizzly Bears")
        val theirs = game.putCreatureOnBattlefield(left, "Hill Giant")
        val other = game.putCreatureOnBattlefield(right, "Serra Angel")
        val land = game.putLandOnBattlefield(left, "Swamp")
        val ultimate = game.cardRegistry.getCard("Aminatou, the Fateshifter")!!.activatedAbilities[2].id
        game.submit(ActivateAbility(you, aminatou, ultimate)).error shouldBe null
        game.replaceState(game.state.updateEntity(aminatou) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 1)) })
        var guard = 0
        while (!game.isPaused && guard++ < 20) game.passPriority(game.state.priorityPlayerId!!)
        game.submitDecision(you, OptionChosenResponse(game.pendingDecision!!.id, 0)).error shouldBe null
        // Left: each player takes from the player to their left.
        val board = game.state.projectedState
        board.getController(theirs) shouldBe you
        board.getController(other) shouldBe left
        board.getController(mine) shouldBe right
        board.getController(land) shouldBe left
        board.getController(aminatou) shouldBe you
    }
})
