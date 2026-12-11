package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.`5dn`.cards.BeaconOfDestruction
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Beacon of Destruction (5DN #61): "Beacon of Destruction deals 5 damage to any target. Shuffle
 * Beacon of Destruction into its owner's library."
 */
class BeaconOfDestructionScenarioTest : FunSpec({

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(BeaconOfDestruction)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("deals 5 damage to a player, then shuffles itself into its owner's library") {
        val driver = newDriver()
        val you = driver.player1
        val opponent = driver.getOpponent(you)
        val librarySizeBefore = driver.state.getZone(ZoneKey(you, Zone.LIBRARY)).size

        val beacon = driver.putCardInHand(you, "Beacon of Destruction")
        driver.giveMana(you, Color.RED, 5)
        driver.castSpell(you, beacon, listOf(opponent)).error shouldBe null
        driver.bothPass()

        driver.getLifeTotal(opponent) shouldBe 15
        withClue("the Beacon went back into the library, not the graveyard") {
            driver.state.getZone(ZoneKey(you, Zone.LIBRARY)).contains(beacon) shouldBe true
            driver.state.getZone(ZoneKey(you, Zone.LIBRARY)).size shouldBe librarySizeBefore + 1
            driver.getGraveyardCardNames(you).contains("Beacon of Destruction") shouldBe false
        }
    }

    test("deals 5 damage to a creature") {
        val driver = newDriver()
        val you = driver.player1
        val opponent = driver.getOpponent(you)
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val beacon = driver.putCardInHand(you, "Beacon of Destruction")
        driver.giveMana(you, Color.RED, 5)
        driver.castSpell(you, beacon, listOf(bears)).error shouldBe null
        driver.bothPass()

        driver.getGraveyardCardNames(opponent).contains("Grizzly Bears") shouldBe true
        driver.state.getZone(ZoneKey(you, Zone.LIBRARY)).contains(beacon) shouldBe true
    }
})
