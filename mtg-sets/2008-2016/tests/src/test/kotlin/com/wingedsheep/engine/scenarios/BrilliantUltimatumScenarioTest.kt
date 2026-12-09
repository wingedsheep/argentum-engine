package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Brilliant Ultimatum (ALA #159) — {W}{W}{U}{U}{U}{B}{B} Sorcery.
 *
 *   Exile the top five cards of your library. An opponent separates those cards into two piles.
 *   You may play lands and cast spells from one of those piles. If you cast a spell this way, you
 *   cast it without paying its mana cost.
 *
 * Pins the composition: the *opponent* splits the exiled cards, the *caster* picks the pile, and
 * the resolution-time play loop only draws from that pile — one land at most (land play rules,
 * 2008-10-01 ruling), spells for free — while everything unplayed, and the other pile, stays exiled.
 */
class BrilliantUltimatumScenarioTest : ScenarioTestBase() {

    private fun TestGame.nameOf(id: EntityId): String? = state.getEntity(id)?.get<CardComponent>()?.name

    private fun TestGame.exileNames(): Set<String> =
        state.getExile(player1Id).mapNotNull { nameOf(it) }.toSet()

    private fun TestGame.idOf(decision: SelectCardsDecision, name: String): EntityId =
        decision.options.single { nameOf(it) == name }

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withLandsOnBattlefield(1, "Plains", 2)
        .withLandsOnBattlefield(1, "Island", 3)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardInHand(1, "Brilliant Ultimatum")
        // Top five of the library, in order, then a card that stays put.
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(1, "Hill Giant")
        .withCardInLibrary(1, "Centaur Courser")
        .withCardInLibrary(1, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Cast and resolve up to the opponent's split; returns the split decision. */
    private fun TestGame.castAndReachSplit(): SelectCardsDecision {
        castSpell(1, "Brilliant Ultimatum").error shouldBe null
        resolveStack()
        withClue("the top five cards are exiled before the split") {
            exileNames() shouldBe setOf("Forest", "Grizzly Bears", "Mountain", "Hill Giant", "Centaur Courser")
            findCardsInLibrary(1, "Swamp").size shouldBe 1
        }
        val split = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        withClue("an opponent separates the cards") { split.playerId shouldBe player2Id }
        return split
    }

    /** The caster picks the pile whose cards are exactly [names]. */
    private fun TestGame.choosePileOf(names: Set<String>) {
        val choose = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        withClue("the caster chooses the pile") { choose.playerId shouldBe player1Id }
        val option = choose.optionCardIds!!.entries.single { entry ->
            entry.value.mapNotNull { nameOf(it) }.toSet() == names
        }.key
        submitDecision(OptionChosenResponse(choose.id, option)).error shouldBe null
    }

    init {
        test("plays one land and casts spells for free from the chosen pile only") {
            val game = board()
            val split = game.castAndReachSplit()
            // Opponent puts Forest, Mountain and Grizzly Bears in Pile 1; Hill Giant and Centaur Courser in Pile 2.
            game.selectCards(
                listOf(game.idOf(split, "Forest"), game.idOf(split, "Mountain"), game.idOf(split, "Grizzly Bears"))
            ).error shouldBe null
            game.choosePileOf(setOf("Forest", "Mountain", "Grizzly Bears"))

            val first = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only the chosen pile is offered; both lands while a land play remains") {
                first.options.mapNotNull { game.nameOf(it) }.toSet() shouldBe setOf("Forest", "Mountain", "Grizzly Bears")
            }
            game.selectCards(listOf(game.idOf(first, "Forest"))).error shouldBe null
            withClue("the Forest is played as the land for the turn") {
                game.isOnBattlefield("Forest") shouldBe true
                game.state.getEntity(game.player1Id)!!.get<LandDropsComponent>()!!.remaining shouldBe 0
            }

            val second = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("with the land play used, the second land is no longer offered") {
                second.options.mapNotNull { game.nameOf(it) }.toSet() shouldBe setOf("Grizzly Bears")
            }
            game.selectCards(listOf(game.idOf(second, "Grizzly Bears"))).error shouldBe null
            game.resolveStack()

            withClue("the free Grizzly Bears resolves; unplayed cards and the other pile stay exiled") {
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.exileNames() shouldBe setOf("Mountain", "Hill Giant", "Centaur Courser")
                game.findCardsInGraveyard(1, "Brilliant Ultimatum").size shouldBe 1
                game.getPendingDecision() shouldBe null
            }
        }

        test("choosing an empty pile plays nothing and leaves all five cards exiled") {
            val game = board()
            game.castAndReachSplit()
            // Opponent puts nothing in Pile 1 — an empty pile is legal (2008-10-01 ruling).
            game.selectCards(emptyList()).error shouldBe null
            game.choosePileOf(emptySet())

            withClue("nothing to play; the spell finishes resolving") {
                game.getPendingDecision() shouldBe null
                game.exileNames() shouldBe setOf("Forest", "Grizzly Bears", "Mountain", "Hill Giant", "Centaur Courser")
                game.findCardsInGraveyard(1, "Brilliant Ultimatum").size shouldBe 1
            }
        }
    }
}
