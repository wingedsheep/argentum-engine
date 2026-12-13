package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.seatId
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Absorb comes off every blocker's damage separately, so a gang of small creatures that kills a
 * plain 5/4 does nothing to a 5/4 with absorb 2: the AI must not throw them at it.
 */
class AbsorbGangBlockAiTest : ScenarioTestBase() {

    private fun gangOn(attacker: String): Int {
        var b = scenario().withRngSeed(20261109L).withPlayers().withCardOnBattlefield(1, attacker)
        listOf("Savannah Lions", "Goblin Piker", "Giant Spider", "Pensive Minotaur").forEach { b = b.withCardOnBattlefield(2, it) }
        repeat(10) { b = b.withCardInLibrary(1, "Craw Wurm").withCardInLibrary(2, "Craw Wurm") }
        val game = b.build().advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
        val id = game.findPermanent(attacker)!!
        game.execute(DeclareAttackers(game.seatId(1), mapOf(id to game.seatId(2))))
        game.advanceToDeclaration(2, Step.DECLARE_BLOCKERS)
        // Without simulation, so the combat sums decide and not the engine playing the block out.
        val simulator = GameSimulator(cardRegistry)
        val offer = simulator.getLegalActions(game.state, game.seatId(2)).single { it.actionType == "DeclareBlockers" }
        val blocks = CombatAdvisor(simulator, AIPlayer.defaultEvaluator(), cardRegistry)
            .chooseBlockers(game.state, offer, game.seatId(2), useSimulation = false) as DeclareBlockers
        return blocks.blockers.count { id in it.value }
    }

    init {
        cardRegistry.register(card("Absorbing Test Wurm") {
            manaCost = "{4}{G}"
            typeLine = "Creature — Wurm"
            power = 5
            toughness = 4
            keywordAbility(KeywordAbility.absorb(2))
        })

        test("a plain Spined Wurm is worth ganging up on, one with absorb 2 is not blocked") {
            withClue("control") { (gangOn("Spined Wurm") >= 2) shouldBe true }
            gangOn("Absorbing Test Wurm") shouldBe 0
        }
    }
}
