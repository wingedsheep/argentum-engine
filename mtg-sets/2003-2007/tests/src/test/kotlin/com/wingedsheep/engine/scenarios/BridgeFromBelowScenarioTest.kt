package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Bridge from Below — both abilities work only from your graveyard:
 * "Whenever a nontoken creature is put into your graveyard from the battlefield, if this card is in
 * your graveyard, create a 2/2 black Zombie creature token.
 * When a creature is put into an opponent's graveyard from the battlefield, if this card is in your
 * graveyard, exile this card."
 */
class BridgeFromBelowScenarioTest : ScenarioTestBase() {
    init {
        fun shockBoard(bearsOwner: Int, bearsIsToken: Boolean = false, bridgeInGraveyard: Boolean = true) =
            scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(bearsOwner, "Grizzly Bears", isToken = bearsIsToken)
                .let {
                    if (bridgeInGraveyard) it.withCardInGraveyard(1, "Bridge from Below")
                    else it.withCardOnBattlefield(1, "Bridge from Below")
                }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

        context("Bridge from Below") {
            test("creates a Zombie when a nontoken creature you own dies") {
                val game = shockBoard(bearsOwner = 1)

                val cast = game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!)
                withClue("Shock should cast: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.findPermanents("Zombie Token") shouldHaveSize 1
                game.findCardsInGraveyard(1, "Bridge from Below") shouldHaveSize 1
            }

            test("does not trigger when a creature token you own dies") {
                val game = shockBoard(bearsOwner = 1, bearsIsToken = true)

                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()

                game.state.stack.size shouldBe 0
                game.findPermanents("Zombie Token") shouldHaveSize 0
                game.findCardsInGraveyard(1, "Bridge from Below") shouldHaveSize 1
            }

            test("exiles itself when a creature goes to an opponent's graveyard") {
                val game = shockBoard(bearsOwner = 2)

                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()

                game.findPermanents("Zombie Token") shouldHaveSize 0
                game.findCardsInGraveyard(1, "Bridge from Below") shouldHaveSize 0
                game.isInExile(1, "Bridge from Below") shouldBe true
            }

            test("an opponent's dying token also exiles it") {
                val game = shockBoard(bearsOwner = 2, bearsIsToken = true)

                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()

                game.isInExile(1, "Bridge from Below") shouldBe true
            }

            test("does nothing while on the battlefield") {
                val game = shockBoard(bearsOwner = 1, bridgeInGraveyard = false)

                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()

                game.state.stack.size shouldBe 0
                game.findPermanents("Zombie Token") shouldHaveSize 0
                game.findPermanent("Bridge from Below") shouldNotBe null
            }

            fun wrathBoard() = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInGraveyard(1, "Bridge from Below")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
                .also { it.state = it.state.withManualTriggerOrdering(it.player1Id, true) }

            test("simultaneous deaths: resolving the token trigger first makes a Zombie, then exiles") {
                val game = wrathBoard()

                game.castSpell(1, "Wrath of God").error shouldBe null
                game.resolveStack()

                val order = game.getPendingDecision().shouldBeInstanceOf<OrderTriggersDecision>()
                val tokenFirst = order.triggers.indices.sortedBy { if ("Zombie" in order.triggers[it].text) 0 else 1 }
                game.submitDecision(TriggerOrderResponse(order.id, tokenFirst)).error shouldBe null
                game.resolveStack()

                game.findPermanents("Zombie Token") shouldHaveSize 1
                game.isInExile(1, "Bridge from Below") shouldBe true
            }

            test("simultaneous deaths: resolving the exile trigger first leaves no Zombie (intervening if)") {
                val game = wrathBoard()

                game.castSpell(1, "Wrath of God").error shouldBe null
                game.resolveStack()

                val order = game.getPendingDecision().shouldBeInstanceOf<OrderTriggersDecision>()
                val exileFirst = order.triggers.indices.sortedBy { if ("Zombie" in order.triggers[it].text) 1 else 0 }
                game.submitDecision(TriggerOrderResponse(order.id, exileFirst)).error shouldBe null
                game.resolveStack()

                withClue("Bridge was no longer in the graveyard when the token trigger resolved") {
                    game.findPermanents("Zombie Token") shouldHaveSize 0
                }
                game.isInExile(1, "Bridge from Below") shouldBe true
            }
        }
    }
}
