package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.BallynockTrapper
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ballynock Trapper (EVE #2) — {3}{W} Creature — Kithkin Soldier 2/2.
 *
 *   {T}: Tap target creature.
 *   Whenever you cast a white spell, you may untap this creature.
 */
class BallynockTrapperScenarioTest : ScenarioTestBase() {

    private val tapAbilityId = BallynockTrapper.activatedAbilities.first().id

    private fun boardAfterTapping(): Pair<TestGame, Pair<EntityId, EntityId>> {
        val game = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Ballynock Trapper")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Plains", 1)
            .withCardInHand(1, "Holy Day")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val trapper = game.findPermanent("Ballynock Trapper")!!
        val bears = game.findPermanent("Grizzly Bears")!!
        game.execute(
            ActivateAbility(
                playerId = game.player1Id,
                sourceId = trapper,
                abilityId = tapAbilityId,
                targets = listOf(ChosenTarget.Permanent(bears)),
            )
        ).error shouldBe null
        game.resolveStack()
        return game to (trapper to bears)
    }

    init {
        test("taps the target creature, then a white spell lets it untap") {
            val (game, ids) = boardAfterTapping()
            val (trapper, bears) = ids

            withClue("{T}: tap target creature") {
                game.state.getEntity(bears)?.has<TappedComponent>() shouldBe true
                game.state.getEntity(trapper)?.has<TappedComponent>() shouldBe true
            }

            game.castSpell(1, "Holy Day").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.state.getEntity(trapper)?.has<TappedComponent>() shouldBe false
        }

        test("declining the untap leaves it tapped") {
            val (game, ids) = boardAfterTapping()
            val trapper = ids.first

            game.castSpell(1, "Holy Day").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.state.getEntity(trapper)?.has<TappedComponent>() shouldBe true
        }
    }
}
