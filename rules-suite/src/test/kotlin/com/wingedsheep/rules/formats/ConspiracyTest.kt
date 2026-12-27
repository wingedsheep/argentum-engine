package com.wingedsheep.rules.formats

import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.rules.support.RulesTest
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftSetup
import io.kotest.matchers.shouldBe

class ConspiracyTest : RulesTest({
    rule("905.4", "conspiracies begin in the command zone separately from the deck and affect game setup") {
        val setup = card("Opening Instructions") {
            typeLine = "Conspiracy"
            conspiracy = Conspiracy(
                startsGame = true, chooseManaValue = true, excludesBasics = true, startingHand = 5,
                prohibitInstantsAndSorceries = true, needsEntirePool = true
            )
        }
        val hidden = card("Secret Instructions") {
            typeLine = "Conspiracy"
            conspiracy = Conspiracy(hiddenNames = 1, spendAnyColorForName = true)
        }
        register(setup)
        register(hidden)
        val library = card("Filler") { typeLine = "Artifact" }
        register(library)
        val deck = Deck(List(40) { library.name })
        val draft = DraftSetup(listOf(
            ConspiracyChoice(setup.name, manaValue = 1),
            ConspiracyChoice(hidden.name, names = listOf(library.name)),
        ), entirePool = true)
        driver.initGame(deck, deck, startingPlayer = 1, draftSetup = draft)
        driver.activePlayer shouldBe driver.player1
        driver.getHandSize(driver.player1) shouldBe 5
        val command = state.getZone(driver.player1, Zone.COMMAND)
        command.size shouldBe 2
        state.getEntity(command.first())?.has<FaceDownComponent>() shouldBe false
        state.getEntity(command.last())?.has<FaceDownComponent>() shouldBe true
        driver.submitSuccess(TurnFaceUp(driver.player1, command.last()))
        state.getEntity(command.last())?.has<FaceDownComponent>() shouldBe false
        state.stack.size shouldBe 0
    }
})
