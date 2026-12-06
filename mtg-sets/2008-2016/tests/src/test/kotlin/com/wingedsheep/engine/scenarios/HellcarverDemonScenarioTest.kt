package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hellcarver Demon (ROE #113) — "Whenever this creature deals combat damage to a player, sacrifice
 * all other permanents you control and discard your hand. Exile the top six cards of your library.
 * You may cast any number of spells from among cards exiled this way without paying their mana costs."
 *
 * Proves the "other" spares the Demon itself (and nothing else — lands go too), the hand is
 * discarded, and the free casts happen one at a time during resolution, offering only the nonland
 * exiled cards; declined and land cards stay in exile.
 */
class HellcarverDemonScenarioTest : ScenarioTestBase() {

    private fun TestGame.names(ids: List<EntityId>): List<String> =
        ids.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }

    init {
        test("combat damage sacrifices everything else, discards the hand, and casts exiled spells for free") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Hellcarver Demon", summoningSickness = false)
                .withCardOnBattlefield(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInHand(1, "Mountain")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Hellcarver Demon" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            if (game.state.pendingDecision != null) game.submitDefaultCombatDamage()
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20 - 6
            withClue("the Demon survives its own sacrifice") { game.isOnBattlefield("Hellcarver Demon") shouldBe true }
            withClue("every other permanent, land included, was sacrificed; the hand was discarded") {
                game.names(game.state.getGraveyard(game.player1Id)).sorted() shouldBe
                    listOf("Mountain", "Ornithopter", "Swamp")
                game.state.getHand(game.player1Id) shouldBe emptyList()
            }
            withClue("the top six cards of the library are exiled") {
                game.names(game.state.getExile(game.player1Id)).size shouldBe 6
            }

            val first = game.getPendingDecision()
            withClue("the free casts are offered during resolution") { (first is SelectCardsDecision) shouldBe true }
            first as SelectCardsDecision
            withClue("only the nonland exiled cards are castable") {
                game.names(first.options).toSet() shouldBe setOf("Grizzly Bears", "Hill Giant")
            }
            val giant = first.options.single { game.names(listOf(it)) == listOf("Hill Giant") }
            game.selectCards(listOf(giant)).error shouldBe null

            val second = game.getPendingDecision()
            withClue("the loop offers the remaining spell after the first cast") {
                (second is SelectCardsDecision) shouldBe true
                game.names((second as SelectCardsDecision).options) shouldBe listOf("Grizzly Bears")
            }
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()

            withClue("the cast spell resolves") { game.isOnBattlefield("Hill Giant") shouldBe true }
            withClue("the declined spell and the lands stay exiled") {
                game.names(game.state.getExile(game.player1Id)).sorted() shouldBe
                    listOf("Grizzly Bears", "Swamp", "Swamp", "Swamp", "Swamp")
            }
        }
    }
}
