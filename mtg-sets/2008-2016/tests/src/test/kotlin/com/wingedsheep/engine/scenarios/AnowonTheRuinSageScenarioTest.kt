package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Anowon, the Ruin Sage (WWK #49) — {3}{B}{B} Legendary Creature — Vampire Shaman, 4/3.
 *
 *   At the beginning of your upkeep, each player sacrifices a non-Vampire creature of their choice.
 *
 * Proves: on your upkeep every player loses one non-Vampire creature while Vampires (Anowon
 * included) are never eligible, and a player with several non-Vampires picks which one goes.
 */
class AnowonTheRuinSageScenarioTest : ScenarioTestBase() {

    private fun base() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Anowon, the Ruin Sage")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardOnBattlefield(2, "Kalastria Highborn")
        .withActivePlayer(1)
        .inPhase(Phase.BEGINNING, Step.UNTAP)

    init {
        test("each player sacrifices a non-Vampire creature; Vampires survive") {
            val game = base().withCardOnBattlefield(1, "Grizzly Bears").build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            withClue("each player had exactly one non-Vampire creature, so nobody is asked") {
                game.hasPendingDecision() shouldBe false
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
            withClue("Vampires are never eligible") {
                game.isOnBattlefield("Anowon, the Ruin Sage") shouldBe true
                game.isOnBattlefield("Kalastria Highborn") shouldBe true
            }
        }

        test("a player with several non-Vampire creatures chooses which to sacrifice") {
            val game = base()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Centaur Courser")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            val courser = game.findPermanent("Centaur Courser")!!
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player1Id
            withClue("Anowon itself is a Vampire and is not offered") {
                decision.options shouldContainExactlyInAnyOrder listOf(bears, courser)
            }
            game.selectCards(listOf(courser)).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Centaur Courser") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.isOnBattlefield("Kalastria Highborn") shouldBe true
        }
    }
}
