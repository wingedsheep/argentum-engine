package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.HorizonSpellbomb
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Horizon Spellbomb (SOM #165, {1}, Artifact).
 *
 *   {2}, {T}, Sacrifice this artifact: Search your library for a basic land card, reveal it, put it
 *   into your hand, then shuffle.
 *   When this artifact is put into a graveyard from the battlefield, you may pay {G}. If you do,
 *   draw a card.
 */
class HorizonSpellbombScenarioTest : ScenarioTestBase() {
    private val abilityId = HorizonSpellbomb.activatedAbilities.single().id

    init {
        test("fetches a basic land to hand; declining the {G} draws nothing") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Horizon Spellbomb")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Horizon Spellbomb")!!, abilityId)
            ).error shouldBe null
            game.resolveStack()

            withClue("the graveyard trigger resolves first and offers the may-pay {G}") {
                game.hasPendingDecision() shouldBe true
            }
            game.answerYesNo(false)
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(game.findCardsInLibrary(1, "Plains")).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Plains") shouldBe true
            withClue("no card drawn: only the searched Plains is in hand") { game.handSize(1) shouldBe 1 }
            game.librarySize(1) shouldBe 1
        }
    }
}
