package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Saltcrusted Steppe (TSP) — "{1}, Remove X storage counters from this land: Add X mana in any combination of
 * {G} and/or {W}."
 *
 * Unlike the Fallen Empires storage lands, the cash-out costs {1} rather than {T}, so a land left
 * tapped to charge it can still spend its counters. The X chosen for the counter-removal cost is the
 * mana produced, split between the two colors by the player.
 */
class SaltcrustedSteppeScenarioTest : ScenarioTestBase() {

    private val cashOutAbilityId =
        cardRegistry.getCard("Saltcrusted Steppe")!!.activatedAbilities[2].id

    private fun storageCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.STORAGE) ?: 0

    private fun charged(tapped: Boolean, withBasic: Boolean): Pair<TestGame, EntityId> {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Saltcrusted Steppe", tapped = tapped)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (withBasic) builder.withCardOnBattlefield(1, "Forest")
        val game = builder.build()
        val land = game.findPermanent("Saltcrusted Steppe")!!
        game.state = game.state.updateEntity(land) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent())
                .withAdded(CounterType.STORAGE, 3))
        }
        return game to land
    }

    private fun pool(game: TestGame): ManaPoolComponent =
        game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    init {
        context("Saltcrusted Steppe") {

            test("a tapped storage land still cashes out: {1} plus X counters makes X mana split between {G} and {W}") {
                val (game, land) = charged(tapped = true, withBasic = true)

                val activation = game.execute(
                    ActivateAbility(game.player1Id, land, cashOutAbilityId, xValue = 3)
                )
                withClue("Activating for X=3 should succeed: ${activation.error}") {
                    activation.error shouldBe null
                }
                withClue("the player is asked how to split the three mana") {
                    game.getPendingDecision().shouldBeInstanceOf<ChooseNumberDecision>()
                }
                game.chooseNumber(2)

                withClue("two {W} and one {G} (the split is asked in WUBRG order), with the {1} paid by the Forest") {
                    pool(game).white shouldBe 2
                    pool(game).green shouldBe 1
                    pool(game).colorless shouldBe 0
                }
                storageCounters(game, land) shouldBe 0
                withClue("the {1} came from the Forest") {
                    (game.state.getEntity(game.findPermanent("Forest")!!)?.get<TappedComponent>() != null)
                        .shouldBeTrue()
                }
            }

            test("X is a choice: removing fewer counters leaves the rest on the land") {
                val (game, land) = charged(tapped = true, withBasic = true)

                game.execute(
                    ActivateAbility(game.player1Id, land, cashOutAbilityId, xValue = 1)
                ).error shouldBe null
                game.chooseNumber(0)

                pool(game).white shouldBe 0
                pool(game).green shouldBe 1
                storageCounters(game, land) shouldBe 2
            }

            test("the legal action offers an X picker capped by the storage counters") {
                val (game, land) = charged(tapped = true, withBasic = true)

                val action = game.getLegalActions(1).single {
                    (it.action as? ActivateAbility)?.let { a ->
                        a.sourceId == land && a.abilityId == cashOutAbilityId
                    } == true
                }
                action.hasXCost.shouldBeTrue()
                action.maxAffordableX shouldBe 3
            }

            test("without mana for the {1} the counters cannot be spent") {
                val (game, land) = charged(tapped = true, withBasic = false)

                val activation = game.execute(
                    ActivateAbility(game.player1Id, land, cashOutAbilityId, xValue = 2)
                )
                withClue("the engine must refuse: nothing can pay {1}") {
                    (activation.error != null).shouldBeTrue()
                }
                storageCounters(game, land) shouldBe 3
            }
        }
    }
}
