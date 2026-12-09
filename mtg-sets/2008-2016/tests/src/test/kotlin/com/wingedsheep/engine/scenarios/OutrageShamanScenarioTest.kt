package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Outrage Shaman (EVE #59) — {3}{R}{R} Creature — Goblin Shaman, 2/2.
 *
 *   Chroma — When this creature enters, it deals damage to target creature equal to the number of
 *   red mana symbols in the mana costs of permanents you control.
 *
 * Ruling: the effect counts the Shaman's own {R}{R} too.
 */
class OutrageShamanScenarioTest : ScenarioTestBase() {

    init {
        test("deals damage equal to the red pips among your permanents, its own and hybrid included") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Outrage Shaman")           // {3}{R}{R}: 2
                .withCardOnBattlefield(1, "Boggart Ram-Gang")  // {R/G}{R/G}{R/G}: 3
                .withCardOnBattlefield(1, "Elvish Warrior")    // {G}{G}: 0
                .withLandsOnBattlefield(1, "Mountain", 5)      // no mana cost: 0
                .withCardOnBattlefield(2, "Indomitable Ancients")  // 2/10 target
                .withCardOnBattlefield(2, "Boggart Ram-Gang")      // not yours
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ancients = game.findPermanent("Indomitable Ancients")!!
            val cast = game.castSpell(1, "Outrage Shaman")
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            withClue("the enters trigger asks for a target") { game.hasPendingDecision() shouldBe true }
            game.selectTargets(listOf(ancients))
            game.resolveStack()

            game.state.getEntity(ancients)?.get<DamageComponent>()?.amount shouldBe 5
        }
    }
}
