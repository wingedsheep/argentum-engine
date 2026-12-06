package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Terastodon (WWK #115) — {6}{G}{G} 9/9 Creature — Elephant.
 *
 *   When this creature enters, you may destroy up to three target noncreature permanents. For each
 *   permanent put into a graveyard this way, its controller creates a 3/3 green Elephant creature token.
 *
 * Pins that each Elephant goes to the destroyed permanent's controller (not Terastodon's), that a
 * target that isn't destroyed — indestructible here — makes no Elephant (2013-07-01 ruling), and
 * that declining the "may" destroys nothing.
 */
class TerastodonScenarioTest : ScenarioTestBase() {

    init {
        fun TestGame.castAndResolve(targets: List<EntityId>, accept: Boolean) {
            castSpell(1, "Terastodon").error shouldBe null
            var safety = 0
            while ((state.stack.isNotEmpty() || state.pendingDecision != null) && safety++ < 30) {
                when (state.pendingDecision) {
                    is ChooseTargetsDecision -> selectTargets(targets).error shouldBe null
                    is YesNoDecision -> answerYesNo(accept).error shouldBe null
                    null -> passPriority()
                    else -> error("unexpected decision ${state.pendingDecision!!::class.simpleName}")
                }
            }
        }

        fun TestGame.elephantsOf(playerId: EntityId) = findPermanents("Elephant Token").count {
            state.getEntity(it)?.get<ControllerComponent>()?.playerId == playerId
        }

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Terastodon")
            .withLandsOnBattlefield(1, "Forest", 8)
            .withCardOnBattlefield(1, "Swamp")
            .withCardOnBattlefield(2, "Island")
            .withCardOnBattlefield(2, "Darksteel Ingot")
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("each destroyed permanent's controller gets an Elephant; an indestructible target gives none") {
            val game = board()
            val ingot = game.findPermanent("Darksteel Ingot")!!
            val targets = listOf(game.findPermanent("Swamp")!!, game.findPermanent("Island")!!, ingot)

            game.castAndResolve(targets, accept = true)

            (game.findPermanent("Terastodon") != null) shouldBe true
            game.isInGraveyard(1, "Swamp") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
            game.findPermanent("Darksteel Ingot") shouldBe ingot

            game.elephantsOf(game.player1Id) shouldBe 1
            game.elephantsOf(game.player2Id) shouldBe 1
            game.findPermanents("Elephant Token").forEach { elephant ->
                game.state.projectedState.getPower(elephant) shouldBe 3
                game.state.projectedState.getToughness(elephant) shouldBe 3
            }
        }

        test("declining the may destroys nothing and creates no Elephants") {
            val game = board()
            val targets = listOf(game.findPermanent("Swamp")!!, game.findPermanent("Island")!!)

            game.castAndResolve(targets, accept = false)

            game.findPermanent("Swamp") shouldBe targets[0]
            game.findPermanent("Island") shouldBe targets[1]
            game.findPermanents("Elephant Token").size shouldBe 0
        }
    }
}
