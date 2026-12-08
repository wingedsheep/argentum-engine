package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Worldheart Phoenix (CON #77) — {3}{R} 2/2 Flying. "You may cast this card from your graveyard by
 * paying {W}{U}{B}{R}{G} rather than paying its mana cost. If you do, it enters with two +1/+1
 * counters on it." — only the card's own priced permission earns the counters.
 */
class WorldheartPhoenixScenarioTest : ScenarioTestBase() {

    private fun game(inGraveyard: Boolean, muldrotha: Boolean = false) = scenario()
        .withPlayers()
        .let { if (inGraveyard) it.withCardInGraveyard(1, "Worldheart Phoenix") else it.withCardInHand(1, "Worldheart Phoenix") }
        .let { if (muldrotha) it.withCardOnBattlefield(1, "Muldrotha, the Gravetide") else it }
        .withLandsOnBattlefield(1, "Plains", 1)
        .withLandsOnBattlefield(1, "Island", 1)
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withLandsOnBattlefield(1, "Forest", 1)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.plusCounters(): Int {
        val phoenix = findPermanent("Worldheart Phoenix")!!
        return state.getEntity(phoenix)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
    }

    init {
        test("cast from the graveyard for {W}{U}{B}{R}{G}, it enters with two +1/+1 counters") {
            val game = game(inGraveyard = true)
            val phoenix = game.findCardsInGraveyard(1, "Worldheart Phoenix").single()
            val offered = game.getLegalActions(1).single { (it.action as? CastSpell)?.cardId == phoenix }
            offered.manaCostString shouldBe "{W}{U}{B}{R}{G}"
            (offered.action as CastSpell).alternativeCostType shouldBe AlternativeCostType.SELF_ZONE

            game.execute(offered.action).error shouldBe null
            game.resolveStack()

            game.plusCounters() shouldBe 2
            val id = game.findPermanent("Worldheart Phoenix")!!
            game.state.projectedState.getPower(id) shouldBe 4
            game.state.projectedState.getToughness(id) shouldBe 4
        }

        test("cast from hand for {3}{R}, it enters with no counters") {
            val game = game(inGraveyard = false)
            game.castSpell(1, "Worldheart Phoenix").error shouldBe null
            game.resolveStack()

            game.plusCounters() shouldBe 0
        }

        test("cast from the graveyard through Muldrotha for {3}{R}, it enters with no counters") {
            val game = game(inGraveyard = true, muldrotha = true)
            game.castSpellFromGraveyard(1, "Worldheart Phoenix").error shouldBe null
            game.resolveStack()

            game.findPermanent("Worldheart Phoenix") shouldNotBe null
            game.plusCounters() shouldBe 0
        }
    }
}
