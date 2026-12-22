package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Rite of Belzenlok (DOM #102). Chapter III's Demon has "At the beginning of your upkeep, sacrifice
 * another creature. If you can't, this creature deals 6 damage to you."
 */
class RiteOfBelzenlokScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Belzenlok Test Lock") {
            manaCost = "{3}"
            typeLine = "Enchantment"
            oracleText = "Creatures you control can't be sacrificed."
            staticAbility { ability = CantBeSacrificed(GroupFilter.AllCreaturesYouControl) }
        })

        fun TestGame.toNextOwnUpkeep() = repeat(2) {
            passUntilPhase(Phase.ENDING, Step.END)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        }

        /** Cast the Rite and play on to the upkeep after chapter III made the Demon. */
        fun demonUpkeep(vararg others: String): TestGame {
            var builder = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Rite of Belzenlok")
                .withLandsOnBattlefield(1, "Swamp", 4)
            others.forEach { builder = builder.withCardOnBattlefield(1, it) }
            repeat(6) { builder = builder.withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp") }
            val game = builder.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.castSpell(1, "Rite of Belzenlok").error shouldBe null
            game.resolveStack()
            repeat(3) { game.toNextOwnUpkeep() }
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            return game
        }

        test("another creature must be sacrificed, never the Demon and never declined") {
            val game = demonUpkeep()
            val demon = game.findPermanent("Demon Token")!!
            val clerics = game.findPermanents("Cleric Token")
            val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.options.toSet() shouldBe clerics.toSet()
            withClue("the sacrifice is mandatory") { decision.minSelections shouldBe 1 }
            game.selectCards(listOf(clerics.first())).error shouldBe null
            game.resolveStack()
            game.findPermanents("Cleric Token").size shouldBe 3
            game.findPermanent("Demon Token") shouldBe demon
            game.getLifeTotal(1) shouldBe 20
        }

        test("with only creatures that can't be sacrificed the Demon deals 6 damage to you") {
            val game = demonUpkeep("Belzenlok Test Lock")
            game.findPermanents("Cleric Token").size shouldBe 4
            game.getLifeTotal(1) shouldBe 14
        }
    }
}
