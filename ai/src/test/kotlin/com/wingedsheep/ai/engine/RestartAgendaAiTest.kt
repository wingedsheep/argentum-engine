package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.GameRestartRequest
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftSetup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** A restarted game asks for new hidden agenda names (CR 728.1); the AI names what its deck is built on. */
class RestartAgendaAiTest : FunSpec({
    test("names the creature its deck has the most of") {
        val agenda = card("Restart Test Agenda") {
            typeLine = "Conspiracy"
            conspiracy = Conspiracy(hiddenNames = 1)
        }
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + agenda)
        driver.initGame(
            Deck.of("Mountain" to 20, "Grizzly Bears" to 12, "Lightning Bolt" to 8), Deck.of("Mountain" to 40),
            draftSetup = DraftSetup(listOf(ConspiracyChoice(agenda.name, listOf("Lightning Bolt")))),
        )
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.replaceState(driver.state.copy(pendingRestart = GameRestartRequest(driver.player1)))
        driver.submit(PassPriority(driver.state.priorityPlayerId!!))

        val asked = driver.pendingDecision as ChooseOptionDecision
        val answer = AIPlayer.create(driver.cardRegistry, driver.player1).respondToDecision(driver.state, asked)

        asked.options[(answer as OptionChosenResponse).optionIndex] shouldBe "Grizzly Bears"
    }
})
