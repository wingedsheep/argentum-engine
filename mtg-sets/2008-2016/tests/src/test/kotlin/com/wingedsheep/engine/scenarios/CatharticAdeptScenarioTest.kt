package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.CatharticAdept
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Cathartic Adept (Shards of Alara) — {U} Creature — Human Wizard 1/1.
 *
 * "{T}: Target player mills a card."
 */
class CatharticAdeptScenarioTest : FunSpec({

    test("tapping it mills the top card of the target player's library") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + CatharticAdept)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val adept = driver.putCreatureOnBattlefield(me, "Cathartic Adept")
        driver.removeSummoningSickness(adept)
        val topCard = driver.putCardOnTopOfLibrary(opponent, "Grizzly Bears")
        val librarySize = driver.state.getLibrary(opponent).size

        val abilityId = CatharticAdept.activatedAbilities.first().id
        driver.submit(
            ActivateAbility(me, adept, abilityId, targets = listOf(ChosenTarget.Player(opponent)))
        ).outcome shouldBe Outcome.Done
        driver.isTapped(adept) shouldBe true
        driver.bothPass()

        driver.getGraveyard(opponent) shouldContain topCard
        driver.state.getLibrary(opponent).size shouldBe librarySize - 1
        driver.getGraveyard(me).size shouldBe 0
    }
})
