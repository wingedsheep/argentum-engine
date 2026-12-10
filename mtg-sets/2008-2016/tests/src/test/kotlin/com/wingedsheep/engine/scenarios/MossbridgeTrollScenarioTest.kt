package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Mossbridge Troll (SHM #123) — the first activated ability paying a "tap creatures with total
 * power N or greater" cost (crew/teamwork's measure, from an ability rather than a spell).
 *
 *   Tap any number of untapped creatures you control other than this creature with total power
 *   10 or greater: This creature gets +20/+20 until end of turn.
 */
class MossbridgeTrollScenarioTest : ScenarioTestBase() {

    init {
        val pumpAbilityId = cardRegistry.getCard("Mossbridge Troll")!!.script.activatedAbilities[0].id

        test("tapping other creatures with total power 10 or more gives +20/+20") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Mossbridge Troll")
                .withCardOnBattlefield(1, "Craw Wurm") // 6/4
                .withCardOnBattlefield(1, "Hill Giant") // 3/3
                .withCardOnBattlefield(1, "Grizzly Bears") // 2/2
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val troll = game.findPermanent("Mossbridge Troll")!!
            val picks = listOf(
                game.findPermanent("Craw Wurm")!!,
                game.findPermanent("Hill Giant")!!,
                game.findPermanent("Grizzly Bears")!!,
            )
            game.getLegalActions(1).any {
                (it.action as? ActivateAbility)?.abilityId == pumpAbilityId && it.isAffordable
            } shouldBe true
            val result = game.execute(
                ActivateAbility(
                    game.player1Id, troll, pumpAbilityId,
                    costPayment = AdditionalCostPayment(variableCostPermanents = picks)
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            picks.forEach { game.state.getEntity(it)?.has<TappedComponent>() shouldBe true }
            game.state.getEntity(troll)?.has<TappedComponent>() shouldBe false
            game.resolveStack()

            game.state.projectedState.getPower(troll) shouldBe 25
            game.state.projectedState.getToughness(troll) shouldBe 25
        }

        test("creatures with total power under 10 can't pay the cost") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Mossbridge Troll")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val troll = game.findPermanent("Mossbridge Troll")!!
            val picks = listOf(game.findPermanent("Craw Wurm")!!, game.findPermanent("Hill Giant")!!)
            // Total power 9 can't reach the floor, so the pump isn't offered as an affordable action.
            game.getLegalActions(1).any {
                (it.action as? ActivateAbility)?.abilityId == pumpAbilityId && it.isAffordable
            } shouldBe false
            game.execute(
                ActivateAbility(
                    game.player1Id, troll, pumpAbilityId,
                    costPayment = AdditionalCostPayment(variableCostPermanents = picks)
                )
            ).error shouldNotBe null
            picks.forEach { game.state.getEntity(it)?.has<TappedComponent>() shouldBe false }
            game.state.projectedState.getPower(troll) shouldBe 5
        }

        test("the Troll can't tap itself toward the total") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Mossbridge Troll")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val troll = game.findPermanent("Mossbridge Troll")!!
            game.execute(
                ActivateAbility(
                    game.player1Id, troll, pumpAbilityId,
                    costPayment = AdditionalCostPayment(
                        variableCostPermanents = listOf(troll, game.findPermanent("Craw Wurm")!!)
                    )
                )
            ).error shouldNotBe null
            game.state.getEntity(troll)?.has<TappedComponent>() shouldBe false
        }
    }
}
