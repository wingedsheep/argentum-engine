package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Thunderblade Charge (FUT #124) — "Whenever one or more creatures you control deal combat damage
 * to a player, if this card is in your graveyard, you may pay {2}{R}{R}{R}. If you do, you may cast
 * it without paying its mana cost."
 *
 * The graveyard trigger fires once per combat-damage event however many creatures connect; paying
 * is one choice and casting is a second one; the cast happens from the graveyard mid-combat, for free.
 */
class ThunderbladeChargeScenarioTest : ScenarioTestBase() {

    /** Two attackers (2 + 3 power) and exactly five Mountains — enough for {2}{R}{R}{R}, nothing more. */
    private fun setup(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInGraveyard(1, "Thunderblade Charge")
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withCardOnBattlefield(1, "Hill Giant", summoningSickness = false)
        .withLandsOnBattlefield(1, "Mountain", 5)
        .withActivePlayer(1)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()

    /** Attack with both creatures and advance until the graveyard trigger asks its first question. */
    private fun TestGame.attackAndReachTrigger() {
        declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        var iterations = 0
        while (state.pendingDecision == null && state.step != Step.POSTCOMBAT_MAIN && iterations++ < 20) {
            passPriority()
        }
    }

    /** Answer "yes" to the payment and auto-pay {2}{R}{R}{R} with the five Mountains. */
    private fun TestGame.payForTrigger() {
        withClue("the trigger first asks whether to pay {2}{R}{R}{R}") {
            getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        }
        answerYesNo(true).error shouldBe null
        getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
        submitManaSourcesAutoPay().error shouldBe null
    }

    init {
        context("Thunderblade Charge") {
            test("two creatures connecting trigger it only once") {
                val game = setup()
                game.attackAndReachTrigger()

                withClue("one trigger asks whether to pay") {
                    game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                }
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                withClue("no second trigger asks again — one firing for the whole combat-damage event") {
                    game.getPendingDecision() shouldBe null
                }
                withClue("declining the payment leaves the card in the graveyard") {
                    game.isInGraveyard(1, "Thunderblade Charge") shouldBe true
                }
                withClue("the opponent took only the combat damage") {
                    game.getLifeTotal(2) shouldBe 15
                }
            }

            test("paying lets you cast it from the graveyard without paying its mana cost") {
                val game = setup()
                game.attackAndReachTrigger()
                game.payForTrigger()

                withClue("having paid, you then choose whether to cast it") {
                    game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                }
                game.answerYesNo(true).error shouldBe null
                game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                withClue("the free cast resolved with every Mountain already spent on the trigger") {
                    game.getLifeTotal(2) shouldBe 12
                }
                withClue("the resolved sorcery goes back to the graveyard") {
                    game.isInGraveyard(1, "Thunderblade Charge") shouldBe true
                }
            }

            test("paying and then declining the cast leaves it in the graveyard") {
                val game = setup()
                game.attackAndReachTrigger()
                game.payForTrigger()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 15
                game.isInGraveyard(1, "Thunderblade Charge") shouldBe true
            }
        }
    }
}
