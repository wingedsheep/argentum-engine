package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Warren Weirding (MOR #82) — "Target player sacrifices a creature of their choice. If a Goblin is
 * sacrificed this way, that player creates two 1/1 black Goblin Rogue creature tokens, and those
 * tokens gain haste until end of turn."
 *
 * Pins the parts the snapshot can't see: the Goblin check reads the edict's last-known snapshot
 * (the creature is already in the graveyard by then), it follows the *victim's* choice when that
 * player has several creatures, and the tokens go to the targeted player with haste.
 */
class WarrenWeirdingScenarioTest : ScenarioTestBase() {

    init {
        context("Warren Weirding") {

            test("sacrificing a Goblin gives that player two hasty 1/1 black Goblin Rogue tokens") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Warren Weirding")
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withCardOnBattlefield(2, "Goblin Piker")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(1, "Warren Weirding", 2).error shouldBe null
                game.resolveStack()

                withClue("the target player sacrificed their only creature, a Goblin") {
                    game.isOnBattlefield("Goblin Piker") shouldBe false
                    game.isInGraveyard(2, "Goblin Piker") shouldBe true
                }

                val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
                withClue("two tokens were created") { tokens.size shouldBe 2 }
                val projected = game.state.projectedState
                tokens.forEach { token ->
                    val card = game.state.getEntity(token)!!.get<CardComponent>()!!
                    withClue("each token is a hasty 1/1 Goblin Rogue controlled by the sacrificing player") {
                        projected.getController(token) shouldBe game.player2Id
                        projected.getPower(token) shouldBe 1
                        projected.getToughness(token) shouldBe 1
                        card.typeLine.subtypes.map { it.value }.toSet() shouldBe setOf("Goblin", "Rogue")
                        projected.hasKeyword(token, Keyword.HASTE) shouldBe true
                    }
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                withClue("the haste lasted only until end of turn") {
                    tokens.forEach { game.state.projectedState.hasKeyword(it, Keyword.HASTE) shouldBe false }
                }
            }

            test("sacrificing a non-Goblin creates no tokens, even with a Goblin still on the board") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Warren Weirding")
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withCardOnBattlefield(2, "Goblin Piker")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(1, "Warren Weirding", 2).error shouldBe null
                game.resolveStack()

                withClue("the target player chooses which creature to sacrifice") {
                    game.hasPendingDecision() shouldBe true
                }
                game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
                game.resolveStack()

                withClue("the Bears were sacrificed and the Goblin stayed") {
                    game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                    game.isOnBattlefield("Goblin Piker") shouldBe true
                }
                withClue("no Goblin was sacrificed this way, so no tokens") {
                    game.state.getBattlefield().count { game.state.getEntity(it)?.has<TokenComponent>() == true } shouldBe 0
                }
            }

            test("choosing the Goblin among several creatures still creates the tokens") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Warren Weirding")
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withCardOnBattlefield(2, "Goblin Piker")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(1, "Warren Weirding", 2).error shouldBe null
                game.resolveStack()
                game.selectCards(listOf(game.findPermanent("Goblin Piker")!!)).error shouldBe null
                game.resolveStack()

                withClue("the snapshot survives the sacrifice decision's pause") {
                    game.isInGraveyard(2, "Goblin Piker") shouldBe true
                    val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
                    tokens.size shouldBe 2
                    tokens.forEach { game.state.projectedState.getController(it) shouldBe game.player2Id }
                }
            }
        }
    }
}
