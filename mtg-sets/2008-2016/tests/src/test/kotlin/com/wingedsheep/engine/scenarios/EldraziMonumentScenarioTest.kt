package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.matchers.shouldBe

/**
 * Eldrazi Monument (ZEN #199): "At the beginning of your upkeep, sacrifice a creature. If you can't,
 * sacrifice this artifact."
 */
class EldraziMonumentScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Monument Test Lock") {
            manaCost = "{3}"
            typeLine = "Enchantment"
            oracleText = "Creatures you control can't be sacrificed."
            staticAbility { ability = CantBeSacrificed(GroupFilter.AllCreaturesYouControl) }
        })

        /** [cards] on player 1's side, parked at the opponent's end step. */
        fun board(vararg cards: String): TestGame {
            var builder = scenario().withPlayers("Player", "Opponent")
            cards.forEach { builder = builder.withCardOnBattlefield(1, it) }
            return builder.withActivePlayer(2).withPriorityPlayer(2).inPhase(Phase.ENDING, Step.END).build()
        }

        fun TestGame.resolveUpkeep() {
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            resolveStack()
        }

        test("an indestructible creature is sacrificed and the Monument stays") {
            val game = board("Eldrazi Monument", "Grizzly Bears")
            game.resolveUpkeep()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Eldrazi Monument") shouldBe true
        }

        test("with no creature the Monument is sacrificed") {
            val game = board("Eldrazi Monument")
            game.resolveUpkeep()
            game.isInGraveyard(1, "Eldrazi Monument") shouldBe true
        }

        test("with only creatures that can't be sacrificed the Monument is sacrificed") {
            val game = board("Eldrazi Monument", "Grizzly Bears", "Monument Test Lock")
            game.resolveUpkeep()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Eldrazi Monument") shouldBe true
        }
    }
}
