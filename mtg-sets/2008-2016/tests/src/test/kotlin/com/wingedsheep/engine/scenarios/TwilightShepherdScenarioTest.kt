package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.TwilightShepherd
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Twilight Shepherd — {3}{W}{W}{W} Creature — Angel (Shadowmoor #25)
 *
 * "When this creature enters, return to your hand all cards in your graveyard that were put there
 *  from the battlefield this turn."
 *
 * Pairs your creature that died this turn with a card that reached your graveyard some other way,
 * and an opponent's creature that died this turn; only the first comes back to your hand.
 */
class TwilightShepherdScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + TwilightShepherd)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.bolt(target: EntityId) {
        val bolt = putCardInHand(player1, "Lightning Bolt")
        giveMana(player1, Color.RED, 1)
        castSpell(player1, bolt, targets = listOf(target)).error shouldBe null
        bothPass()
    }

    test("ETB returns to hand only your cards put into your graveyard from the battlefield this turn") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Savannah Lions")
        val neverOnBattlefield = d.putCardInGraveyard(d.player1, "Savannah Lions")

        d.bolt(courser)
        d.bolt(theirs)
        withClue("both creatures died") {
            (courser in d.getGraveyard(d.player1)) shouldBe true
            (theirs in d.getGraveyard(d.player2)) shouldBe true
        }

        val shepherd = d.putCardInHand(d.player1, "Twilight Shepherd")
        d.giveMana(d.player1, Color.WHITE, 6)
        d.castSpell(d.player1, shepherd).error shouldBe null
        while (d.state.stack.isNotEmpty()) d.bothPass()

        withClue("the Shepherd is on the battlefield") {
            (d.findPermanent(d.player1, "Twilight Shepherd") != null) shouldBe true
        }
        withClue("the creature that died this turn is back in your hand") {
            (courser in d.getHand(d.player1)) shouldBe true
            (courser in d.getGraveyard(d.player1)) shouldBe false
        }
        withClue("a card that never left the battlefield for your graveyard stays put") {
            (neverOnBattlefield in d.getGraveyard(d.player1)) shouldBe true
        }
        withClue("an opponent's creature that died this turn stays in their graveyard") {
            (theirs in d.getGraveyard(d.player2)) shouldBe true
        }
    }
})
