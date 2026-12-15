package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe

/**
 * Hunting Wilds (PLC #130): search for up to two Forest cards and put them onto the battlefield
 * tapped. Kicked, those Forests untap and permanently become 3/3 green creatures with haste that
 * are still lands (2007-02-01 ruling).
 */
class HuntingWildsScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Hunting Wilds")
        .withLandsOnBattlefield(1, "Forest", 8)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Plains")
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Casts Hunting Wilds, picks both library Forests, and returns their ids. */
    private fun TestGame.castAndFetch(kicked: Boolean): List<EntityId> {
        val cardId = findCardsInHand(1, "Hunting Wilds").single()
        val actions = getLegalActions(1).filter { (it.action as? CastSpell)?.cardId == cardId }
        val chosen = actions.single { it.actionType == if (kicked) "CastWithKicker" else "CastSpell" }
        execute(chosen.action).error shouldBe null
        resolveStack()

        val forests = findCardsInLibrary(1, "Forest")
        forests.size shouldBe 2
        val decision = getPendingDecision() as SelectCardsDecision
        withClue("only Forest cards are searchable") {
            decision.options.contains(findCardsInLibrary(1, "Plains").single()) shouldBe false
        }
        selectCards(forests).error shouldBe null
        resolveStack()
        state.getBattlefield() shouldContainAll forests
        return forests
    }

    private fun TestGame.isTapped(id: EntityId): Boolean =
        state.getEntity(id)?.has<TappedComponent>() ?: false

    init {
        test("unkicked, the Forests enter tapped and stay plain lands") {
            val game = board()
            val forests = game.castAndFetch(kicked = false)
            forests.forEach { forest ->
                game.isTapped(forest) shouldBe true
                game.state.projectedState.isCreature(forest) shouldBe false
            }
        }

        test("kicked, the Forests untap and become 3/3 green haste creatures that are still lands, permanently") {
            val game = board()
            val forests = game.castAndFetch(kicked = true)
            forests.forEach { forest ->
                val projected = game.state.projectedState
                game.isTapped(forest) shouldBe false
                projected.isCreature(forest) shouldBe true
                projected.hasType(forest, "LAND") shouldBe true
                projected.hasSubtype(forest, "Forest") shouldBe true
                projected.getPower(forest) shouldBe 3
                projected.getToughness(forest) shouldBe 3
                projected.hasColor(forest, Color.GREEN) shouldBe true
                projected.hasKeyword(forest, Keyword.HASTE) shouldBe true
            }

            withClue("haste lets a fetched Forest attack the turn it arrived") {
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.execute(
                    DeclareAttackers(game.player1Id, mapOf(forests.first() to game.player2Id))
                ).error shouldBe null
            }

            withClue("the animation has no duration: still 3/3 creatures on the next turn") {
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                forests.forEach { forest ->
                    val projected = game.state.projectedState
                    projected.isCreature(forest) shouldBe true
                    projected.hasType(forest, "LAND") shouldBe true
                    projected.getPower(forest) shouldBe 3
                    projected.getToughness(forest) shouldBe 3
                }
            }
        }
    }
}
