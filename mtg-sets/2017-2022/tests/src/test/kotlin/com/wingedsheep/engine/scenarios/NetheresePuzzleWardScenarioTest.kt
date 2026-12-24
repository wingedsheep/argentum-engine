package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.NetheresePuzzleWard
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.GameRng
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NetheresePuzzleWardScenarioTest : FunSpec({
    test("the maximum face triggers a draw despite a negative modifier") {
        val roller = card("Modified die") {
            typeLine = "Artifact"
            activatedAbility { effect = Effects.RollDice(sides = 6, modifier = DynamicAmounts.fixed(-1)) }
        }
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(NetheresePuzzleWard, roller))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        game.putPermanentOnBattlefield(player, NetheresePuzzleWard.name)
        val source = game.putPermanentOnBattlefield(player, roller.name)
        val seed = (1L..500L).first { GameRng.seeded(it).nextInt(6).first == 5 }
        game.replaceState(game.state.copy(rng = GameRng.seeded(seed)))
        game.submit(ActivateAbility(player, source, roller.script.activatedAbilities.single().id)).error shouldBe null
        val roll = game.bothPass().events.filterIsInstance<DieRolledEvent>().single()
        roll.natural shouldBe 6
        roll.result shouldBe 5
        val before = game.getHandSize(player)
        game.bothPass()
        game.getHandSize(player) shouldBe before + 1
    }
})
