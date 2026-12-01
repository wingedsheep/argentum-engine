package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Etched Monstrosity (NPH #135) — {5} Artifact Creature — Phyrexian Golem, 10/10.
 *
 *   This creature enters with five -1/-1 counters on it.
 *   {W}{U}{B}{R}{G}, Remove five -1/-1 counters from this creature: Target player draws three cards.
 */
class EtchedMonstrosityScenarioTest : ScenarioTestBase() {

    private fun minusOnes(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    init {
        context("Etched Monstrosity") {
            test("enters as a 5/5 with five -1/-1 counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Etched Monstrosity")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Etched Monstrosity")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val monstrosity = game.findPermanent("Etched Monstrosity")!!
                minusOnes(game, monstrosity) shouldBe 5
                game.state.projectedState.getPower(monstrosity) shouldBe 5
                game.state.projectedState.getToughness(monstrosity) shouldBe 5
            }

            test("WUBRG and removing the counters makes the target player draw three") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Etched Monstrosity")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                // Placed directly, so seed the five counters its entry replacement would have added.
                val monstrosity = game.findPermanent("Etched Monstrosity")!!
                game.state = game.state.updateEntity(monstrosity) { c ->
                    c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.MINUS_ONE_MINUS_ONE, 5))
                }
                minusOnes(game, monstrosity) shouldBe 5

                val handBefore = game.handSize(1)
                val abilityId = cardRegistry.getCard("Etched Monstrosity")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(game.player1Id, monstrosity, abilityId, targets = listOf(ChosenTarget.Player(game.player1Id)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                withClue("the counters are removed, leaving a 10/10") {
                    minusOnes(game, monstrosity) shouldBe 0
                    game.state.projectedState.getPower(monstrosity) shouldBe 10
                }
                game.handSize(1) shouldBe handBefore + 3
            }
        }
    }
}
