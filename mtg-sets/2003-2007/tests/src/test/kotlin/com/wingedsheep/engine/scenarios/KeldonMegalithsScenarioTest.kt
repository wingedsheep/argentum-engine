package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.KeldonMegaliths
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Keldon Megaliths (FUT #170) — Land.
 *   This land enters tapped.
 *   {T}: Add {R}.
 *   Hellbent — {1}{R}, {T}: This land deals 1 damage to any target. Activate only if you have no
 *   cards in hand.
 *
 * Pins the hellbent activation gate: refused while holding a card, allowed with an empty hand.
 */
class KeldonMegalithsScenarioTest : ScenarioTestBase() {

    private val ping = KeldonMegaliths.activatedAbilities.single { !it.isManaAbility }.id

    init {
        fun board(cardInHand: Boolean) = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Keldon Megaliths")
            .withLandsOnBattlefield(1, "Mountain", 2)
            .apply { if (cardInHand) withCardInHand(1, "Mountain") }
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.activatePing() = execute(
            ActivateAbility(
                player1Id,
                findPermanent("Keldon Megaliths")!!,
                ping,
                targets = listOf(ChosenTarget.Player(player2Id))
            )
        )

        test("can't activate the hellbent ability with a card in hand") {
            val game = board(cardInHand = true)
            game.activatePing().error shouldNotBe null
            game.getLifeTotal(2) shouldBe 20
        }

        test("with an empty hand, deals 1 damage to any target") {
            val game = board(cardInHand = false)
            game.handSize(1) shouldBe 0
            game.activatePing().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
