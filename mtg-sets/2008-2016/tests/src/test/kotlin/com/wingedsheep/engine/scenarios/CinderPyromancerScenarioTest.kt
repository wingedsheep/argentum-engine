package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.CinderPyromancer
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Cinder Pyromancer (EVE #50) — {2}{R} Creature — Elemental Shaman 0/1.
 *
 *   {T}: This creature deals 1 damage to target player or planeswalker.
 *   Whenever you cast a red spell, you may untap this creature.
 */
class CinderPyromancerScenarioTest : ScenarioTestBase() {

    private val pingAbilityId = CinderPyromancer.activatedAbilities.first().id

    init {
        test("pings a player, and casting a red spell lets it untap to ping again") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Cinder Pyromancer")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Shock")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val pyromancer = game.findPermanent("Cinder Pyromancer")!!
            fun ping() = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = pyromancer,
                    abilityId = pingAbilityId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                )
            )

            ping().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.state.getEntity(pyromancer)?.has<TappedComponent>() shouldBe true

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            withClue("the red spell's trigger untapped it; Shock dealt 2") {
                game.state.getEntity(pyromancer)?.has<TappedComponent>() shouldBe false
                game.getLifeTotal(2) shouldBe 17
            }

            ping().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
