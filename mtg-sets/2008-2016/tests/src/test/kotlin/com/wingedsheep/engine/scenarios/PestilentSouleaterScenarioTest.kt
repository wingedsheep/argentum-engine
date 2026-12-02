package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Pestilent Souleater (NPH #149) — {5} Artifact Creature — Phyrexian Insect, 3/3.
 *
 *   {B/P}: This creature gains infect until end of turn.
 */
class PestilentSouleaterScenarioTest : ScenarioTestBase() {

    private fun TestGame.counters(id: EntityId, type: CounterType): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    private fun board(): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Pestilent Souleater")
            .withCardOnBattlefield(2, "Craw Wurm")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(3) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder.build()
    }

    private fun TestGame.gainInfectForLife() {
        val souleater = findPermanent("Pestilent Souleater")!!
        val abilityId = cardRegistry.getCard("Pestilent Souleater")!!.activatedAbilities.single().id
        val result = execute(
            ActivateAbility(
                player1Id, souleater, abilityId,
                paymentStrategy = PaymentStrategy.Explicit(
                    manaAbilitiesToActivate = emptyList(),
                    phyrexianLifePayments = listOf(Color.BLACK)
                )
            )
        )
        withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    private fun TestGame.attack() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Pestilent Souleater" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
    }

    init {
        context("Pestilent Souleater") {
            test("paying 2 life grants infect until end of turn") {
                val game = board()
                val souleater = game.findPermanent("Pestilent Souleater")!!
                game.state.projectedState.hasKeyword(souleater, Keyword.INFECT) shouldBe false

                game.gainInfectForLife()
                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.hasKeyword(souleater, Keyword.INFECT) shouldBe true

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.projectedState.hasKeyword(souleater, Keyword.INFECT) shouldBe false
            }

            test("unblocked, it gives poison counters instead of dealing life loss") {
                val game = board()
                game.gainInfectForLife()
                game.attack()
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                game.counters(game.player2Id, CounterType.POISON) shouldBe 3
                game.getLifeTotal(2) shouldBe 20
            }

            test("blocked, it puts -1/-1 counters on the blocker") {
                val game = board()
                val wurm = game.findPermanent("Craw Wurm")!!
                game.gainInfectForLife()
                game.attack()
                game.declareBlockers(mapOf("Craw Wurm" to listOf("Pestilent Souleater"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                game.counters(wurm, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3
                game.state.projectedState.getToughness(wurm) shouldBe 1
            }

            test("without activating, its combat damage is ordinary damage") {
                val game = board()
                game.attack()
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                game.counters(game.player2Id, CounterType.POISON) shouldBe 0
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
