package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Reveillark (MOR #22) — {4}{W} Creature — Elemental 4/3
 *
 *   Flying
 *   When this creature leaves the battlefield, return up to two target creature cards with power 2
 *   or less from your graveyard to the battlefield.
 *   Evoke {5}{W}
 *
 * Proves the evoke line end to end: evoking sacrifices it on entry, the leaves-the-battlefield
 * trigger offers only creature cards with power 2 or less from its controller's own graveyard, and
 * both chosen cards come back.
 */
class ReveillarkScenarioTest : ScenarioTestBase() {

    init {
        context("Reveillark") {

            test("evoked, it is sacrificed and returns up to two small creature cards from your graveyard") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Reveillark")
                    // Exactly the evoke cost; the {4}{W} mana cost would leave one land unused.
                    .withLandsOnBattlefield(1, "Plains", 6)
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInGraveyard(1, "Hill Giant")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val myBears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
                val myLions = game.findCardsInGraveyard(1, "Savannah Lions").single()

                game.castSpellWithAlternativeCost(1, "Reveillark").error shouldBe null
                game.resolveStack()

                withClue("the leaves-the-battlefield trigger asks for targets") {
                    game.hasPendingDecision() shouldBe true
                }
                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("only your own creature cards with power 2 or less are legal — not Hill Giant, not the opponent's Bears") {
                    decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(myBears, myLions)
                }
                withClue("Reveillark was sacrificed by evoke") {
                    game.isOnBattlefield("Reveillark") shouldBe false
                    game.isInGraveyard(1, "Reveillark") shouldBe true
                }

                game.selectTargets(listOf(myBears, myLions)).error shouldBe null
                game.resolveStack()

                withClue("both chosen cards returned to the battlefield") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                    game.isOnBattlefield("Savannah Lions") shouldBe true
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe false
                    game.isInGraveyard(1, "Savannah Lions") shouldBe false
                }
                withClue("the 3-power card and the opponent's card stayed put") {
                    game.isInGraveyard(1, "Hill Giant") shouldBe true
                    game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                }
            }

            test("choosing no targets is allowed — up to two") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Reveillark")
                    .withLandsOnBattlefield(1, "Plains", 6)
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellWithAlternativeCost(1, "Reveillark").error shouldBe null
                game.resolveStack()

                withClue("the leaves trigger asks for targets") {
                    game.hasPendingDecision() shouldBe true
                }
                game.skipTargets().error shouldBe null
                game.resolveStack()

                withClue("nothing came back") {
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                    game.isInGraveyard(1, "Reveillark") shouldBe true
                }
            }
        }
    }
}
