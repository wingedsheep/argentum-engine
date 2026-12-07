package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Magosi, the Waterveil — "{U}, {T}: Put an eon counter on this land. Skip your next turn." banks an
 * eon counter; "{T}, Remove an eon counter from this land and return it to its owner's hand: Take an
 * extra turn after this one." spends it.
 */
class MagosiTheWaterveilScenarioTest : ScenarioTestBase() {

    private fun eon(game: TestGame): Int =
        game.state.getEntity(game.findPermanent("Magosi, the Waterveil")!!)
            ?.get<CountersComponent>()?.getCount(CounterType.EON) ?: 0

    private fun activate(game: TestGame, index: Int) = game.execute(
        ActivateAbility(
            playerId = game.player1Id,
            sourceId = game.findPermanent("Magosi, the Waterveil")!!,
            abilityId = cardRegistry.getCard("Magosi, the Waterveil")!!.script.activatedAbilities[index].id,
        )
    )

    private fun build() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Magosi, the Waterveil")
        .withLandsOnBattlefield(1, "Island", 1)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("banking an eon counter skips your next turn") {
            val game = build()
            activate(game, 1).error shouldBe null
            game.resolveStack()
            withClue("one eon counter on Magosi") { eon(game) shouldBe 1 }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("the player's next turn was skipped, so the opponent goes again") {
                game.state.activePlayerId shouldBe game.player2Id
            }
        }

        test("spending the eon counter returns Magosi to hand and takes an extra turn") {
            val game = build()
            val magosi = game.findPermanent("Magosi, the Waterveil")!!
            game.state = game.state.updateEntity(magosi) { c ->
                c.with(CountersComponent().withAdded(CounterType.EON, 1))
            }

            activate(game, 2).error shouldBe null
            withClue("returning Magosi is part of the cost") {
                game.findPermanent("Magosi, the Waterveil") shouldBe null
                game.isInHand(1, "Magosi, the Waterveil") shouldBe true
            }
            game.resolveStack()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("the player takes the extra turn") { game.state.activePlayerId shouldBe game.player1Id }
            withClue("turn 2 is the extra turn — the opponent got no turn in between") { game.state.turnNumber shouldBe 2 }
        }

        test("the extra-turn ability can't be activated without an eon counter") {
            val game = build()
            withClue("no eon counter to remove") { activate(game, 2).error shouldNotBe null }
        }
    }
}
