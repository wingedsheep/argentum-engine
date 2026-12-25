package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.ChaosDragon
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.GameRng
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ChaosDragonScenarioTest : FunSpec({
    test("each player rolls once and a tie for highest protects the opponent") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(ChaosDragon))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        val dragon = game.putCreatureOnBattlefield(player, ChaosDragon.name)
        val seed = (1L..1000L).first {
            val (first, next) = GameRng.seeded(it).nextInt(20)
            first == next.nextInt(20).first
        }
        game.passPriorityUntil(Step.BEGIN_COMBAT)
        game.replaceState(game.state.copy(rng = GameRng.seeded(seed)))
        val rolls = game.bothPass().events.filterIsInstance<DieRolledEvent>()
        rolls.map { it.playerId }.toSet() shouldBe setOf(player, opponent)
        rolls.first().result shouldBe rolls.last().result
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        (game.declareAttackers(player, listOf(dragon), opponent).error != null) shouldBe true
    }
})
