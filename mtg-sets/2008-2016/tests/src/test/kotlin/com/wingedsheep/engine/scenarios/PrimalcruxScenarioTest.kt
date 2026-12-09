package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Primalcrux (EVE #73) — {G}{G}{G}{G}{G}{G} Creature — Elemental, star/star, trample.
 *
 *   Chroma — This creature's power and toughness are each equal to the number of green mana
 *   symbols in the mana costs of permanents you control.
 */
class PrimalcruxScenarioTest : ScenarioTestBase() {

    init {
        test("counts its own pips plus green and hybrid pips of your permanents, not lands or the opponent's") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Primalcrux")        // {G}x6: 6
                .withCardOnBattlefield(1, "Elvish Warrior")    // {G}{G}: 2
                .withCardOnBattlefield(1, "Kitchen Finks")     // {1}{G/W}{G/W}: 2
                .withCardOnBattlefield(1, "Boggart Ram-Gang")  // {R/G}{R/G}{R/G}: 3
                .withLandsOnBattlefield(1, "Forest", 3)        // no mana cost: 0
                .withCardOnBattlefield(2, "Llanowar Elves")    // not yours
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val crux = game.findPermanent("Primalcrux")!!
            game.state.projectedState.getPower(crux) shouldBe 13
            game.state.projectedState.getToughness(crux) shouldBe 13
        }

        test("shrinks when a green permanent leaves") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Primalcrux")
                .withCardOnBattlefield(1, "Elvish Warrior")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val crux = game.findPermanent("Primalcrux")!!
            game.state.projectedState.getPower(crux) shouldBe 8

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Elvish Warrior")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Elvish Warrior") shouldBe true
            game.state.projectedState.getPower(crux) shouldBe 6
            game.state.projectedState.getToughness(crux) shouldBe 6
        }
    }
}
