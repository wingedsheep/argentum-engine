package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Punishing Fire — "Punishing Fire deals 2 damage to any target. Whenever an opponent gains life,
 * you may pay {R}. If you do, return this card from your graveyard to your hand."
 *
 * The opponent gains life through Swords to Plowshares exiling their own Grizzly Bears.
 */
class PunishingFireScenarioTest : ScenarioTestBase() {
    init {
        context("Punishing Fire") {
            test("deals 2 damage to any target") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Punishing Fire")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpellTargetingPlayer(1, "Punishing Fire", 2)
                withClue("Punishing Fire should cast: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 18
                game.findCardsInGraveyard(1, "Punishing Fire").size shouldBe 1
            }

            test("returns to hand from the graveyard when an opponent gains life and you pay {R}") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Swords to Plowshares")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInGraveyard(1, "Punishing Fire")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Swords to Plowshares", game.findPermanent("Grizzly Bears")!!)
                withClue("Swords to Plowshares should cast: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 22
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
                game.submitManaSourcesAutoPay().error shouldBe null
                game.resolveStack()

                withClue("Punishing Fire should be back in hand") {
                    game.findCardsInHand(1, "Punishing Fire").size shouldBe 1
                    game.findCardsInGraveyard(1, "Punishing Fire").size shouldBe 0
                }
            }

            test("stays in the graveyard when you decline to pay") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Swords to Plowshares")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInGraveyard(1, "Punishing Fire")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Swords to Plowshares", game.findPermanent("Grizzly Bears")!!)
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.findCardsInHand(1, "Punishing Fire").size shouldBe 0
                game.findCardsInGraveyard(1, "Punishing Fire").size shouldBe 1
            }

            test("does not trigger when you gain life") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Swords to Plowshares")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInGraveyard(1, "Punishing Fire")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Swords to Plowshares", game.findPermanent("Grizzly Bears")!!)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 22
                game.hasPendingDecision() shouldBe false
                game.state.stack.size shouldBe 0
                game.findCardsInGraveyard(1, "Punishing Fire").size shouldBe 1
            }
        }
    }
}
