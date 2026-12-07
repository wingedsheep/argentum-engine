package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DevouredComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dragon Broodmother (ARB #53) — {2}{R}{R}{R}{G} Creature — Dragon 4/4. Flying. At the beginning
 * of each upkeep, create a 1/1 red and green Dragon creature token with flying and devour 2.
 */
class DragonBroodmotherScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Dragon Broodmother")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInLibrary(1, "Mountain").withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain").withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("on the opponent's upkeep it makes a Dragon that can devour for two counters each") {
            val game = game()
            val broodmother = game.findPermanent("Dragon Broodmother")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player1Id
            decision.options shouldContainExactlyInAnyOrder listOf(broodmother, bears)
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            val dragon = game.findPermanent("Dragon Token")!!
            withClue("1/1 + two +1/+1 counters, red and green, flying") {
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.state.getEntity(dragon)!!.get<CountersComponent>()!!
                    .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
                game.state.projectedState.getPower(dragon) shouldBe 3
                game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe true
                game.state.projectedState.getColors(dragon) shouldBe setOf(Color.RED.name, Color.GREEN.name)
            }
            withClue("the token records that it devoured one creature (CR 702.82b)") {
                game.state.getEntity(dragon)!!.get<DevouredComponent>()?.count shouldBe 1
            }
        }

        test("declining to devour leaves a 1/1 flier") {
            val game = game()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()

            val dragon = game.findPermanent("Dragon Token")!!
            game.state.projectedState.getPower(dragon) shouldBe 1
            game.isInGraveyard(1, "Grizzly Bears") shouldBe false
        }
    }
}
