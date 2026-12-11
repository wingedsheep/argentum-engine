package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

/**
 * Countryside Crusher (MOR #89) — {1}{R}{R} Creature — Giant Warrior 3/3.
 *
 *   At the beginning of your upkeep, reveal the top card of your library. If it's a land card,
 *   put it into your graveyard and repeat this process.
 *   Whenever a land card is put into your graveyard from anywhere, put a +1/+1 counter on this
 *   creature.
 *
 * Pins that the upkeep loop keeps milling lands until it reveals a nonland card (which stays on
 * top), that each land milled this way grows the Crusher, and that it doesn't fire on the
 * opponent's upkeep.
 */
class CountrysideCrusherScenarioTest : ScenarioTestBase() {
    init {
        fun TestGame.plusCounters(): Int {
            val id = findPermanent("Countryside Crusher")!!
            return state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
        }

        fun TestGame.topOfLibraryName(playerId: com.wingedsheep.sdk.model.EntityId): String? =
            state.getZone(playerId, Zone.LIBRARY).firstOrNull()
                ?.let { state.getEntity(it)?.get<CardComponent>()?.name }

        test("your upkeep mills lands until a nonland card, which stays on top; each land adds a counter") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Countryside Crusher")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.graveyardSize(1) shouldBe 3
            game.librarySize(1) shouldBe 2
            game.topOfLibraryName(game.player1Id) shouldBe "Grizzly Bears"
            game.plusCounters() shouldBe 3
            val crusher = game.findPermanent("Countryside Crusher")!!
            game.state.projectedState.getPower(crusher) shouldBe 6
            game.state.projectedState.getToughness(crusher) shouldBe 6
        }

        test("a nonland card on top ends the process at once") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Countryside Crusher")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.graveyardSize(1) shouldBe 0
            game.topOfLibraryName(game.player1Id) shouldBe "Grizzly Bears"
            game.plusCounters() shouldBe 0
        }

        test("it doesn't trigger on the opponent's upkeep") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Countryside Crusher")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.graveyardSize(1) shouldBe 0
            game.graveyardSize(2) shouldBe 0
            game.plusCounters() shouldBe 0
        }
    }
}
