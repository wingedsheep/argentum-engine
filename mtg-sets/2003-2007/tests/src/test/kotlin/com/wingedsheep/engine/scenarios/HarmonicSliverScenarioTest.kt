package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Harmonic Sliver (TSP #240).
 *
 * "All Slivers have "When this permanent enters, destroy target artifact or enchantment.""
 *
 * Under test: Harmonic Sliver triggers for itself and the destruction is mandatory, the entering
 * Sliver's controller chooses the target, two Harmonic Slivers are cumulative, and a Sliver entering
 * at the same time as Harmonic Sliver triggers too.
 */
class HarmonicSliverScenarioTest : ScenarioTestBase() {

    private fun board(caster: Int) = scenario()
        .withPlayers("Player1", "Player2")
        .withLandsOnBattlefield(caster, "Forest", 1)
        .withLandsOnBattlefield(caster, "Plains", 2)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(caster)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** The pending target choice must belong to [chooser] and offer exactly [legal]; pick [target]. */
    private fun TestGame.destroy(chooser: EntityId, legal: List<EntityId>, target: EntityId) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.playerId shouldBe chooser
        decision.targetRequirements.single().minTargets shouldBe 1
        decision.legalTargets[0]!! shouldContainExactlyInAnyOrder legal
        selectTargets(listOf(target)).error shouldBe null
    }

    init {
        test("Harmonic Sliver triggers for itself and must destroy its controller's own artifact if that's the only target") {
            val game = board(caster = 1)
                .withCardInHand(1, "Harmonic Sliver")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val ring = game.findPermanent("Sol Ring")!!

            game.castSpell(1, "Harmonic Sliver").error shouldBe null
            game.resolveStack()
            game.destroy(game.player1Id, legal = listOf(ring), target = ring)
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Sol Ring") shouldBe true
            game.isOnBattlefield("Harmonic Sliver") shouldBe true
        }

        test("an opponent's entering Sliver has the trigger, and that opponent chooses what to destroy") {
            val game = board(caster = 2)
                .withCardInHand(2, "Sinew Sliver")
                .withCardOnBattlefield(1, "Harmonic Sliver")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .withCardOnBattlefield(2, "Sol Ring")
                .build()
            val anthem = game.findPermanent("Glorious Anthem")!!
            val ring = game.findPermanent("Sol Ring")!!

            game.castSpell(2, "Sinew Sliver").error shouldBe null
            game.resolveStack()
            game.destroy(game.player2Id, legal = listOf(anthem, ring), target = anthem)
            game.resolveStack()

            game.isInGraveyard(1, "Glorious Anthem") shouldBe true
            game.isOnBattlefield("Sol Ring") shouldBe true
        }

        test("a second Harmonic Sliver enters with two instances of the trigger") {
            val game = board(caster = 1)
                .withCardInHand(1, "Harmonic Sliver")
                .withCardOnBattlefield(1, "Harmonic Sliver")
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withCardOnBattlefield(2, "Sol Ring")
                .build()
            val anthem = game.findPermanent("Glorious Anthem")!!
            val ring = game.findPermanent("Sol Ring")!!

            game.castSpell(1, "Harmonic Sliver").error shouldBe null
            game.resolveStack()
            game.destroy(game.player1Id, legal = listOf(anthem, ring), target = anthem)
            game.destroy(game.player1Id, legal = listOf(anthem, ring), target = ring)
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
        }

        test("a Sliver entering at the same time as Harmonic Sliver triggers, a non-Sliver doesn't") {
            val game = board(caster = 1)
                .withLandsOnBattlefield(1, "Swamp", 9)
                .withCardInHand(1, "Rise of the Dark Realms")
                .withCardInGraveyard(1, "Sinew Sliver")
                .withCardInGraveyard(1, "Harmonic Sliver")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withCardOnBattlefield(2, "Sol Ring")
                .build()
            val anthem = game.findPermanent("Glorious Anthem")!!
            val ring = game.findPermanent("Sol Ring")!!

            game.castSpell(1, "Rise of the Dark Realms").error shouldBe null
            game.resolveStack()
            game.destroy(game.player1Id, legal = listOf(anthem, ring), target = anthem)
            game.destroy(game.player1Id, legal = listOf(anthem, ring), target = ring)
            game.resolveStack()

            withClue("exactly two triggers: one per Sliver, none for the Bears") {
                game.hasPendingDecision() shouldBe false
            }
            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
        }
    }
}
