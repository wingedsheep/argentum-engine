package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Utopia Mycon — Three spore counters grow a Saproling, which can be sacrificed for mana without the stack. */
class UtopiaMyconScenarioTest : ScenarioTestBase() {

    private val abilities get() = cardRegistry.getCard("Utopia Mycon")!!.activatedAbilities

    private fun TestGame.spores() =
        state.getEntity(findPermanent("Utopia Mycon")!!)?.get<CountersComponent>()?.getCount(CounterType.SPORE) ?: 0

    private fun TestGame.growSaproling() =
        execute(ActivateAbility(player1Id, findPermanent("Utopia Mycon")!!, abilities[0].id))

    init {
        test("it gains a spore counter in your upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Utopia Mycon")
                .apply { repeat(6) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") } }
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            game.spores() shouldBe 1
        }

        test("three counters make a Saproling, and sacrificing it adds one mana of the chosen color") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Utopia Mycon")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val mycon = game.findPermanent("Utopia Mycon")!!
            game.state = game.state.updateEntity(mycon) { it.with(CountersComponent().withAdded(CounterType.SPORE, 2)) }
            game.growSaproling().error shouldNotBe null
            game.state = game.state.updateEntity(mycon) { it.with(CountersComponent().withAdded(CounterType.SPORE, 3)) }
            game.growSaproling().error shouldBe null
            game.resolveStack()
            game.spores() shouldBe 0

            val saproling = game.findPermanents("Saproling Token").single()
            game.execute(
                ActivateAbility(
                    game.player1Id, mycon, abilities[1].id,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(saproling)),
                    manaColorChoice = Color.BLUE
                )
            ).error shouldBe null
            game.state.stack.size shouldBe 0
            game.findPermanents("Saproling Token").size shouldBe 0
            game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.blue shouldBe 1
        }
    }
}
