package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ironclaw Buzzardiers (TSP #165) — "This creature can't block creatures with power 2 or greater.
 * {R}: This creature gains flying until end of turn."
 *
 * Pins the power cutoff, the 2006-09-25 ruling (a pump after blocks doesn't undo the block), and
 * that the bought flying lets it block a small flier without lifting the power restriction.
 */
class IronclawBuzzardiersScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("Attacker", "Buzzardiers")
            .withCardOnBattlefield(2, "Ironclaw Buzzardiers", summoningSickness = false)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("it can't block a power-2 attacker but can block a power-1 attacker") {
            val game = board()
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(1, "Llanowar Elves", summoningSickness = false)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Llanowar Elves" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("Grizzly Bears has power 2") {
                game.declareBlockers(mapOf("Ironclaw Buzzardiers" to listOf("Grizzly Bears"))).error shouldNotBe null
            }
            game.declareBlockers(mapOf("Ironclaw Buzzardiers" to listOf("Llanowar Elves"))).error shouldBe null
        }

        test("pumping the blocked attacker past power 1 doesn't make it unblocked") {
            val game = board()
                .withCardOnBattlefield(1, "Llanowar Elves", summoningSickness = false)
                .withLandsOnBattlefield(2, "Forest", 1)
                .withCardInHand(2, "Giant Growth")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Llanowar Elves" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Ironclaw Buzzardiers" to listOf("Llanowar Elves"))).error shouldBe null

            val elves = game.findPermanent("Llanowar Elves")!!
            game.passPriority() // the active player passes first (CR 509.2)
            game.castSpell(2, "Giant Growth", elves).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(elves) shouldBe 4

            val buzzardiers = game.findPermanent("Ironclaw Buzzardiers")!!
            game.state.getEntity(buzzardiers)?.get<BlockingComponent>()?.blockedAttackerIds shouldBe listOf(elves)

            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(2, "Ironclaw Buzzardiers") shouldBe true
        }

        test("{R} gives it flying for the turn, so it can block a power-1 flier") {
            val game = board()
                .withCardOnBattlefield(1, "Storm Crow", summoningSickness = false)
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()
            val buzzardiers = game.findPermanent("Ironclaw Buzzardiers")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Storm Crow" to 2)).error shouldBe null
            game.passPriority() // the attacker passes; the Buzzardiers' controller gets priority

            val gainFlying = cardRegistry.getCard("Ironclaw Buzzardiers")!!.activatedAbilities.single().id
            game.execute(
                ActivateAbility(playerId = game.player2Id, sourceId = buzzardiers, abilityId = gainFlying)
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(buzzardiers, Keyword.FLYING) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Ironclaw Buzzardiers" to listOf("Storm Crow"))).error shouldBe null

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.projectedState.hasKeyword(buzzardiers, Keyword.FLYING) shouldBe false
        }

        test("without flying it can't block a flier") {
            val game = board()
                .withCardOnBattlefield(1, "Storm Crow", summoningSickness = false)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Storm Crow" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Ironclaw Buzzardiers" to listOf("Storm Crow"))).error shouldNotBe null
        }
    }
}
