package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Changing Loyalty (SOC #23) — {1}{B} Enchantment — Aura.
 *
 * "Flash. Replicate {2}. Enchant creature. When enchanted creature dies, return it to the
 * battlefield under your control."
 *
 * First Aura with replicate: pins that each replicate copy picks its own creature and resolves
 * into a token Aura (CR 707.10f), and that a replicated copy's dies trigger steals the creature.
 */
class ChangingLoyaltyScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Changing Loyalty")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.cast(target: EntityId, replicateTimes: Int?) = execute(
        CastSpell(
            player1Id,
            state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Changing Loyalty" },
            targets = listOf(ChosenTarget.Permanent(target)),
            declaredCostSlot = replicateTimes?.let { ChoiceSlot.REPLICATED },
            declaredCostTimes = replicateTimes ?: 1,
        )
    )

    private fun TestGame.drain(copyTargets: MutableList<EntityId>) {
        var guard = 0
        while ((state.stack.isNotEmpty() || getPendingDecision() != null) && guard++ < 20) {
            if (getPendingDecision() is ChooseTargetsDecision) {
                selectTargets(listOf(copyTargets.removeAt(0))).error shouldBe null
            } else {
                resolveStack()
            }
        }
    }

    private fun TestGame.aurasOn(creature: EntityId): List<EntityId> =
        state.getBattlefield().filter {
            state.getEntity(it)?.get<CardComponent>()?.name == "Changing Loyalty" &&
                state.getEntity(it)?.get<AttachedToComponent>()?.targetId == creature
        }

    init {
        context("Changing Loyalty") {

            test("replicated once: the copy enchants a different creature and is a token") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!

                game.cast(bears, replicateTimes = 1).error shouldBe null
                val picks = mutableListOf(giant)
                game.drain(picks)

                picks.isEmpty() shouldBe true
                val onBears = game.aurasOn(bears)
                val onGiant = game.aurasOn(giant)
                onBears.size shouldBe 1
                onGiant.size shouldBe 1
                withClue("the original is a card, the replicate copy a token") {
                    game.state.getEntity(onBears.single())?.has<TokenComponent>() shouldBe false
                    game.state.getEntity(onGiant.single())?.has<TokenComponent>() shouldBe true
                }
            }

            test("the creature an Aura copy enchanted returns under your control when it dies") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!

                game.cast(bears, replicateTimes = 1).error shouldBe null
                game.drain(mutableListOf(giant))

                game.castSpell(1, "Lightning Bolt", giant).error shouldBe null
                game.resolveStack()
                game.checkStateBasedActions()
                game.resolveStack()

                val returned = game.findPermanent("Hill Giant")!!
                game.state.projectedState.getController(returned) shouldBe game.player1Id
                game.isInGraveyard(2, "Hill Giant") shouldBe false
            }

            test("without replicate it is a single Aura") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.cast(bears, replicateTimes = null).error shouldBe null
                game.drain(mutableListOf())
                game.aurasOn(bears).size shouldBe 1
                game.aurasOn(game.findPermanent("Hill Giant")!!).size shouldBe 0
            }
        }
    }
}
