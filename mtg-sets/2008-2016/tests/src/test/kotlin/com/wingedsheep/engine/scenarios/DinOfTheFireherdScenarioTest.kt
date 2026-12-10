package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Din of the Fireherd (SHM #184) — {5}{B/R}{B/R}{B/R} Sorcery.
 *
 *   Create a 5/5 black and red Elemental creature token. Target opponent sacrifices a creature of
 *   their choice for each black creature you control, then sacrifices a land of their choice for
 *   each red creature you control.
 *
 * Both counts are read at resolution, after the token exists, so the black-and-red Elemental counts
 * toward each (ruling 2008-05-01). The counts read projected colours: a creature turned blue for the
 * turn no longer counts as black.
 */
class DinOfTheFireherdScenarioTest : ScenarioTestBase() {

    init {
        test("with no other creatures, the token alone makes the opponent sacrifice one creature and one land") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Din of the Fireherd")
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Din of the Fireherd", 2).error shouldBe null
            game.resolveStack()

            withClue("the token is created first") {
                game.findPermanents("Elemental Token") shouldHaveSize 1
            }
            val creatureChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("the opponent chooses one creature — the token is the only black creature") {
                creatureChoice.playerId shouldBe game.player2Id
                creatureChoice.maxSelections shouldBe 1
            }
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null

            val landChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("then one land — the token is the only red creature") {
                landChoice.playerId shouldBe game.player2Id
                landChoice.maxSelections shouldBe 1
            }
            game.selectCards(listOf(game.findPermanents("Forest").first())).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.findPermanents("Forest") shouldHaveSize 2
        }

        test("black and red creatures you control each add to their own count") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Din of the Fireherd")
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardOnBattlefield(1, "Black Knight")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Drudge Skeletons")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Din of the Fireherd", 2).error shouldBe null
            game.resolveStack()

            val creatureChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("Black Knight + token: two creatures") { creatureChoice.maxSelections shouldBe 2 }
            game.selectCards(
                listOf(game.findPermanent("Hill Giant")!!, game.findPermanent("Drudge Skeletons")!!)
            ).error shouldBe null

            val landChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("Raging Goblin + token: two lands") { landChoice.maxSelections shouldBe 2 }
            game.selectCards(game.findPermanents("Forest").take(2)).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Drudge Skeletons") shouldBe true
            game.findPermanents("Forest") shouldHaveSize 1
            withClue("the caster's own creatures are untouched") {
                game.isOnBattlefield("Black Knight") shouldBe true
                game.isOnBattlefield("Raging Goblin") shouldBe true
            }
        }

        test("a black creature turned blue for the turn no longer counts as black") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Cerulean Wisps")
                .withCardInHand(1, "Din of the Fireherd")
                .withCardInLibrary(1, "Swamp")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardOnBattlefield(1, "Black Knight")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Cerulean Wisps", game.findPermanent("Black Knight")!!).error shouldBe null
            game.resolveStack()

            game.castSpellTargetingPlayer(1, "Din of the Fireherd", 2).error shouldBe null
            game.resolveStack()

            val creatureChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only the token is black now, so one creature, not two") {
                creatureChoice.maxSelections shouldBe 1
            }
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null

            val landChoice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            landChoice.maxSelections shouldBe 1
            game.selectCards(listOf(game.findPermanents("Forest").first())).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanents("Forest") shouldHaveSize 1
        }
    }
}
