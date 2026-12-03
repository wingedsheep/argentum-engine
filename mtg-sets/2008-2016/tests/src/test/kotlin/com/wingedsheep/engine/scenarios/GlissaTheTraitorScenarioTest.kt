package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Glissa, the Traitor (MBS #96) — {B}{G}{G} Legendary Creature — Phyrexian Zombie Elf, 3/3.
 *
 * "First strike, deathtouch
 *  Whenever a creature an opponent controls dies, you may return target artifact card from your
 *  graveyard to your hand."
 */
class GlissaTheTraitorScenarioTest : ScenarioTestBase() {

    private fun board(victimOwner: Int) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Glissa, the Traitor")
        .withCardOnBattlefield(victimOwner, "Grizzly Bears")
        .withCardInGraveyard(1, "Memnite")
        .withCardInGraveyard(1, "Ornithopter")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Glissa, the Traitor") {
            test("an opponent's creature dying returns the chosen artifact card to hand") {
                val game = board(victimOwner = 2)
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
                game.resolveStack()

                val memnite = game.findCardsInGraveyard(1, "Memnite").single()
                game.selectTargets(listOf(memnite)).error shouldBe null
                game.resolveStack()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                withClue("the targeted artifact card came back; the other stayed") {
                    game.isInHand(1, "Memnite") shouldBe true
                    game.isInGraveyard(1, "Ornithopter") shouldBe true
                }
            }

            test("a creature you control dying does not trigger") {
                val game = board(victimOwner = 1)
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
                game.resolveStack()

                withClue("no trigger, no decision; both artifacts stay in the graveyard") {
                    game.hasPendingDecision() shouldBe false
                    game.isInGraveyard(1, "Memnite") shouldBe true
                    game.isInGraveyard(1, "Ornithopter") shouldBe true
                }
            }
        }
    }
}
