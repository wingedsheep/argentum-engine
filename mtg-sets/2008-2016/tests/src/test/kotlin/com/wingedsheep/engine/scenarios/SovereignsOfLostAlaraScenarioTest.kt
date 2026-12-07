package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sovereigns of Lost Alara (ARB #12) — "Exalted. Whenever a creature you control attacks alone, you
 * may search your library for an Aura card that could enchant that creature, put it onto the
 * battlefield attached to that creature, then shuffle."
 *
 * Pins the search pool to Auras that could enchant the *lone attacker* (not the Sovereigns): Holy
 * Strength qualifies, Erosion's "enchant land" doesn't, and the found Aura enters attached to the
 * attacker. Attacking with two creatures doesn't trigger it.
 */
class SovereignsOfLostAlaraScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Sovereigns of Lost Alara")
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withCardOnBattlefield(1, "Hill Giant", summoningSickness = false)
        .withCardInLibrary(1, "Holy Strength")
        .withCardInLibrary(1, "Erosion")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** Resolves the attack triggers, ordering them and accepting the "may" until the search opens. */
    private fun TestGame.resolveUntilSearch(): SelectCardsDecision {
        repeat(10) {
            when (val pending = state.pendingDecision) {
                is SelectCardsDecision -> return pending
                is OrderObjectsDecision ->
                    execute(SubmitDecision(pending.playerId, OrderedResponse(pending.id, pending.objects))).error shouldBe null
                is YesNoDecision -> answerYesNo(true).error shouldBe null
                else -> resolveStack()
            }
        }
        return getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
    }

    init {
        test("a lone attacker fetches an Aura that could enchant it, attached to it") {
            val game = board().build()
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

            val holyStrength = game.findCardsInLibrary(1, "Holy Strength").single()
            val decision = game.resolveUntilSearch()
            withClue("Erosion (enchant land) and the land can't be found") {
                decision.options shouldBe listOf(holyStrength)
            }
            game.selectCards(listOf(holyStrength)).error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            withClue("Holy Strength entered attached to the attacking Bears") {
                val aura = game.findPermanent("Holy Strength")!!
                game.state.getEntity(aura)!!.get<AttachedToComponent>()!!.targetId shouldBe bears
            }
            withClue("2/2 + exalted +1/+1 + Holy Strength +1/+2") {
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 5
            }
            game.librarySize(1) shouldBe 2
        }

        test("attacking with two creatures doesn't trigger it") {
            val game = board().build()
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.resolveStack()

            withClue("no search was offered") {
                (game.state.pendingDecision is SelectCardsDecision) shouldBe false
                (game.state.pendingDecision is YesNoDecision) shouldBe false
            }
            game.isOnBattlefield("Holy Strength") shouldBe false
            game.librarySize(1) shouldBe 3
        }
    }
}
