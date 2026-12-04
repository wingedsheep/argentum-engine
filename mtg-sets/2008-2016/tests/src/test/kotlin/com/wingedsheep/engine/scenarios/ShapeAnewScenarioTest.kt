package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.som.cards.ShapeAnew
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Shape Anew (SOM #43) — "The controller of target artifact sacrifices it, then reveals cards
 * from the top of their library until they reveal an artifact card. That player puts that card
 * onto the battlefield, then shuffles all other cards revealed this way into their library."
 *
 * The reveal runs against the *target's controller's* library and the found card enters under
 * that player's control, so the tests aim Shape Anew at an opponent's artifact.
 */
class ShapeAnewScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ShapeAnew)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.fundShapeAnew(player: EntityId) {
        giveMana(player, Color.BLUE, 1)
        giveColorlessMana(player, 3)
    }

    fun GameTestDriver.library(player: EntityId): List<EntityId> =
        state.getZone(ZoneKey(player, Zone.LIBRARY))

    fun GameTestDriver.battlefieldOf(player: EntityId): List<EntityId> =
        state.getZone(ZoneKey(player, Zone.BATTLEFIELD))

    test("the opponent sacrifices their artifact and the first artifact card they reveal enters under their control") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Artifact Creature")
        // Opponent's library top: a Swamp (not an artifact), then another Artifact Creature.
        val found = d.putCardOnTopOfLibrary(d.player2, "Artifact Creature")
        val swamp = d.putCardOnTopOfLibrary(d.player2, "Swamp")
        val librarySizeBefore = d.library(d.player2).size

        val shapeAnew = d.putCardInHand(d.player1, "Shape Anew")
        d.fundShapeAnew(d.player1)
        d.castSpell(d.player1, shapeAnew, listOf(victim)).error shouldBe null
        d.bothPass()

        withClue("the target was sacrificed to its owner's graveyard") {
            d.getGraveyard(d.player2) shouldContain victim
        }
        withClue("the first artifact card revealed enters under the target controller's control") {
            d.getCreatures(d.player2) shouldBe listOf(found)
            d.getCreatures(d.player1) shouldBe emptyList()
        }
        withClue("the skipped Swamp is shuffled back — only the found card left the library") {
            d.library(d.player2) shouldContain swamp
            d.library(d.player2).size shouldBe librarySizeBefore - 1
        }
    }

    test("with no artifact card in the library the whole library is revealed and nothing enters") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Artifact Creature")
        val battlefieldBefore = d.battlefieldOf(d.player2).size
        val librarySizeBefore = d.library(d.player2).size

        val shapeAnew = d.putCardInHand(d.player1, "Shape Anew")
        d.fundShapeAnew(d.player1)
        d.castSpell(d.player1, shapeAnew, listOf(victim)).error shouldBe null
        d.bothPass()

        withClue("the targeted artifact stays sacrificed") {
            d.getGraveyard(d.player2) shouldContain victim
        }
        withClue("nothing entered in its place") {
            d.getCreatures(d.player2) shouldBe emptyList()
            d.battlefieldOf(d.player2).size shouldBe battlefieldBefore - 1
        }
        withClue("the library is untouched apart from the shuffle") {
            d.library(d.player2).size shouldBe librarySizeBefore
        }
    }
})
