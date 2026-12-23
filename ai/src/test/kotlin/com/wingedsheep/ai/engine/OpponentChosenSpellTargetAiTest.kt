package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A spell whose target an opponent picks (Evangelize): the AI casts it although it has no target to
 * send itself, and asked for the target by the other player it gives up its least valuable creature.
 */
class OpponentChosenSpellTargetAiTest : ScenarioTestBase() {

    private fun board(theirs: List<String>): TestGame = scenario()
        .withPlayers()
        .withTurnNumber(8)
        .withCardInHand(1, "Evangelize")
        .withLandsOnBattlefield(1, "Plains", 5)
        .let { theirs.fold(it) { board, name -> board.withCardOnBattlefield(2, name) } }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a steal whose victim they pick is drafted below one we pick") {
            fun steal(chooser: TargetChooser) = card("Test Steal $chooser") {
                manaCost = "{4}{W}"
                typeLine = "Sorcery"
                spell {
                    val creature = target(TargetFilter.CreatureOpponentControls, chooser = chooser)
                    effect = Effects.GainControl(creature, Duration.Permanent)
                }
            }
            LimitedCardRater.rate(steal(TargetChooser.ControllingOpponent)) shouldBeLessThan
                LimitedCardRater.rate(steal(TargetChooser.Controller))
        }

        test("the AI casts Evangelize to take a lone Craw Wurm") {
            val game = board(listOf("Craw Wurm"))
            val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .chooseAction(game.state).shouldBeInstanceOf<CastSpell>()
            game.state.getEntity(action.cardId)?.get<CardComponent>()?.name shouldBe "Evangelize"
            withClue("The engine accepts the cast as sent") { game.execute(action).error shouldBe null }
        }

        test("asked which creature to give up, the AI keeps Craw Wurm") {
            val game = board(listOf("Craw Wurm", "Grizzly Bears"))
            game.execute(CastSpell(game.player1Id, game.findCardsInHand(1, "Evangelize").single())).error shouldBe null

            val question = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            val answer = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE)
                .respondToDecision(game.state, question).shouldBeInstanceOf<TargetsResponse>()
            answer.selectedTargets.values.flatten() shouldBe listOf(game.findPermanent("Grizzly Bears")!!)
        }
    }
}
