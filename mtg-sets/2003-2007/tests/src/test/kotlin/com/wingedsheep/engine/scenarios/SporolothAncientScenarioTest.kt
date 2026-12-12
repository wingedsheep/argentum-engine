package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Sporoloth Ancient — Any creature you control can spend its own spore counters, not the Ancient's. */
class SporolothAncientScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withCardsInLibraries(n: Int): ScenarioBuilder {
        repeat(n) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    private fun TestGame.makeSaproling(creature: String) = execute(
        ActivateAbility(
            player1Id, findPermanent(creature)!!,
            cardRegistry.getCard("Sporoloth Ancient")!!.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability.id
        )
    )

    private fun TestGame.putSpores(creature: String, n: Int) {
        state = state.updateEntity(findPermanent(creature)!!) {
            it.with(CountersComponent().withAdded(CounterType.SPORE, n))
        }
    }

    init {
        test("it gains a spore counter in your upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sporoloth Ancient")
                .withCardsInLibraries(6)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Sporoloth Ancient")!!)
                ?.get<CountersComponent>()?.getCount(CounterType.SPORE) shouldBe 1
        }

        test("another creature turns two of its own spore counters into a Saproling") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sporoloth Ancient")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.putSpores("Sporoloth Ancient", 2)
            withClue("the Ancient's counters don't pay for the Bears") {
                game.makeSaproling("Grizzly Bears").error shouldNotBe null
            }
            game.putSpores("Grizzly Bears", 2)
            game.makeSaproling("Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findPermanents("Saproling Token").size shouldBe 1
        }
    }
}
