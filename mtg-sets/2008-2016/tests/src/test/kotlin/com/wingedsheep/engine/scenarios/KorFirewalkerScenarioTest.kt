package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Kor Firewalker (WWK #11) — {W}{W} Creature — Kor Soldier, 2/2.
 *
 *   Protection from red
 *   Whenever a player casts a red spell, you may gain 1 life.
 *
 * Proves: a red spell triggers the optional life gain, a non-red spell doesn't, and protection from
 * red keeps a red spell from targeting it.
 */
class KorFirewalkerScenarioTest : ScenarioTestBase() {

    private fun base() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Kor Firewalker")
        .withCardOnBattlefield(2, "Hill Giant")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withLandsOnBattlefield(1, "Forest", 2)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("casting a red spell lets you gain 1 life") {
            val game = base().withCardInHand(1, "Lightning Bolt").build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 21
        }

        test("declining the may gains nothing") {
            val game = base().withCardInHand(1, "Lightning Bolt").build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
        }

        test("a non-red spell does not trigger") {
            val game = base().withCardInHand(1, "Grizzly Bears").build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.getLifeTotal(1) shouldBe 20
        }

        test("protection from red: a red spell can't target it") {
            val game = base().withCardInHand(1, "Lightning Bolt").build()
            withClue("Lightning Bolt can't target Kor Firewalker") {
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Kor Firewalker")!!).error shouldNotBe null
            }
        }
    }
}
