package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.InkfathomWitch
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Inkfathom Witch — "{2}{U}{B}: Each unblocked creature has base power and toughness 4/1 until end
 * of turn."
 *
 * Pins that "each unblocked creature" covers the opponent's attackers too, skips blocked attackers,
 * blockers and non-combatants, does nothing before blockers are declared, and that the 4/1 outlasts
 * combat for the rest of the turn.
 */
class InkfathomWitchScenarioTest : ScenarioTestBase() {

    private val abilityId = InkfathomWitch.activatedAbilities.single().id

    /** The opponent attacks with Grizzly Bears and Hill Giant; the Witch's controller has four lands. */
    private fun opponentAttacks() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Inkfathom Witch")
        .withCardOnBattlefield(1, "Centaur Courser")
        .withLandsOnBattlefield(1, "Island", 2)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(2)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()
        .also { game -> game.declareAttackers(mapOf("Grizzly Bears" to 1, "Hill Giant" to 1)).error shouldBe null }

    private fun ScenarioTestBase.TestGame.activateWitch() {
        val witch = findPermanent("Inkfathom Witch")!!
        val result = execute(ActivateAbility(playerId = player1Id, sourceId = witch, abilityId = abilityId))
        withClue("${result.error}") { result.error shouldBe null }
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
        resolveStack()
    }

    init {
        test("every unblocked attacker, the opponent's included, becomes 4/1 and stays so after combat") {
            val game = opponentAttacks()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Centaur Courser" to listOf("Hill Giant"))).error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority().error shouldBe null
            game.state.step shouldBe Step.DECLARE_BLOCKERS

            game.activateWitch()

            val p = { game.state.projectedState }
            val bears = game.findPermanent("Grizzly Bears")!!
            withClue("the opponent's unblocked Grizzly Bears is 4/1") {
                p().getPower(bears) shouldBe 4
                p().getToughness(bears) shouldBe 1
            }
            withClue("the blocked attacker, the blocker and the non-combatant Witch are untouched") {
                p().getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
                p().getToughness(game.findPermanent("Centaur Courser")!!) shouldBe 3
                p().getPower(game.findPermanent("Inkfathom Witch")!!) shouldBe 1
            }

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            withClue("the 4/1 Bears dealt 4 combat damage and is still 4/1 after combat") {
                game.getLifeTotal(1) shouldBe 16
                p().getPower(bears) shouldBe 4
                p().getToughness(bears) shouldBe 1
            }
        }

        test("activated before blockers are declared, it affects nothing") {
            val game = opponentAttacks()
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority().error shouldBe null
            game.state.step shouldBe Step.DECLARE_ATTACKERS

            game.activateWitch()

            val p = { game.state.projectedState }
            p().getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
            p().getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
