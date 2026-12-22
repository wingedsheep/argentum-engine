package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.matchers.shouldBe

/**
 * Lord of the Pit (LEA #114): "At the beginning of your upkeep, sacrifice a creature other than this
 * creature. If you can't, this creature deals 7 damage to you."
 */
class LordOfThePitScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Lord Test Lock") {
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

        test("another creature is sacrificed and no damage is dealt") {
            val game = board("Lord of the Pit", "Grizzly Bears")
            game.resolveUpkeep()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Lord of the Pit") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("alone it deals 7 damage to you and isn't its own fodder") {
            val game = board("Lord of the Pit")
            game.resolveUpkeep()
            game.isOnBattlefield("Lord of the Pit") shouldBe true
            game.getLifeTotal(1) shouldBe 13
        }

        test("another creature that can't be sacrificed doesn't spare you the damage") {
            val game = board("Lord of the Pit", "Grizzly Bears", "Lord Test Lock")
            game.resolveUpkeep()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 13
        }
    }
}
