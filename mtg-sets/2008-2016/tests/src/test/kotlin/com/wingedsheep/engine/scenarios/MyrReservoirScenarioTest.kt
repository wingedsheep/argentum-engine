package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.MyrReservoir
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Myr Reservoir (SOM #183) — {3} Artifact.
 *
 *   {T}: Add {C}{C}. Spend this mana only to cast Myr spells or activate abilities of Myr.
 *   {3}, {T}: Return target Myr card from your graveyard to your hand.
 */
class MyrReservoirScenarioTest : ScenarioTestBase() {

    private fun TestGame.cardInHand(name: String) = state.getHand(player1Id).first {
        state.getEntity(it)?.get<CardComponent>()?.name == name
    }

    private fun TestGame.tapReservoirForMana() {
        val reservoir = findPermanent("Myr Reservoir")!!
        execute(ActivateAbility(player1Id, reservoir, MyrReservoir.activatedAbilities[0].id)).error shouldBe null
    }

    init {
        context("Myr Reservoir") {
            test("its mana casts a Myr spell") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Myr Reservoir")
                    .withCardInHand(1, "Myr Sire")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.tapReservoirForMana()
                val sire = game.cardInHand("Myr Sire")
                val result = game.execute(
                    CastSpell(game.player1Id, sire, paymentStrategy = PaymentStrategy.FromPool)
                )
                withClue("{C}{C} from the Reservoir pays for Myr Sire: ${result.error}") { result.error shouldBe null }
                game.resolveStack()
                game.isOnBattlefield("Myr Sire") shouldBe true
            }

            test("its mana can't cast a non-Myr spell") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Myr Reservoir")
                    .withCardInHand(1, "Darksteel Axe")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.tapReservoirForMana()
                val axe = game.cardInHand("Darksteel Axe")
                val result = game.execute(
                    CastSpell(game.player1Id, axe, paymentStrategy = PaymentStrategy.FromPool)
                )
                result.error shouldNotBe null
                game.isOnBattlefield("Darksteel Axe") shouldBe false
            }

            test("{3}, {T} returns a Myr card from your graveyard to your hand") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Myr Reservoir")
                    .withCardInGraveyard(1, "Myr Sire")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val reservoir = game.findPermanent("Myr Reservoir")!!
                val sire = game.state.getGraveyard(game.player1Id).single()
                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = reservoir,
                        abilityId = MyrReservoir.activatedAbilities[1].id,
                        targets = listOf(entityIdToChosenTarget(game.state, sire))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.isInHand(1, "Myr Sire") shouldBe true
                game.isInGraveyard(1, "Myr Sire") shouldBe false
            }
        }
    }
}
