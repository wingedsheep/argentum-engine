package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.GolemFoundry
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Golem Foundry (SOM #160, {3}, Artifact).
 *
 *   Whenever you cast an artifact spell, you may put a charge counter on this artifact.
 *   Remove three charge counters from this artifact: Create a 3/3 colorless Golem artifact creature token.
 */
class GolemFoundryScenarioTest : ScenarioTestBase() {

    private fun TestGame.charges(): Int =
        state.getEntity(findPermanent("Golem Foundry")!!)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) ?: 0

    private val golemAbility = GolemFoundry.activatedAbilities.single().id

    init {
        test("casting an artifact spell may add a charge counter") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Golem Foundry")
                .withCardInHand(1, "Memnite")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Memnite").error shouldBe null
            game.resolveStack()
            withClue("the cast trigger asks") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.resolveStack()

            game.charges() shouldBe 1
        }

        test("removing three charge counters creates a 3/3 Golem artifact token") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Golem Foundry")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val foundry = game.findPermanent("Golem Foundry")!!

            game.state = game.state.updateEntity(foundry) { it.with(CountersComponent().withAdded(CounterType.CHARGE, 2)) }
            withClue("two counters aren't enough") {
                game.execute(ActivateAbility(game.player1Id, foundry, golemAbility)).error shouldNotBe null
            }

            game.state = game.state.updateEntity(foundry) { it.with(CountersComponent().withAdded(CounterType.CHARGE, 3)) }
            game.execute(ActivateAbility(game.player1Id, foundry, golemAbility)).error shouldBe null
            game.resolveStack()

            val golem = game.findPermanents("Golem Token").single()
            game.state.projectedState.getPower(golem) shouldBe 3
            game.state.projectedState.getToughness(golem) shouldBe 3
            game.state.projectedState.hasType(golem, "ARTIFACT") shouldBe true
            game.charges() shouldBe 0
        }
    }
}
