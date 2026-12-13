package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.CircleOfAffliction
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Circle of Affliction for the AI: its "you may pay {1}. If you do, …" drain counts towards its draft
 * rating, and the color it names is the one the opponent's sources have.
 */
class CircleOfAfflictionAiTest : FunSpec({

    val blank = card("Blank Circle") {
        manaCost = "{1}{B}"; typeLine = "Enchantment"
        metadata { rarity = CircleOfAffliction.metadata.rarity }
    }
    val freeDrain = card("Free Circle") {
        manaCost = "{1}{B}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.isDealtDamage()
            val player = target(Targets.Player)
            effect = Effects.LoseLife(1, player) then Effects.GainLife(1)
        }
        metadata { rarity = CircleOfAffliction.metadata.rarity }
    }

    test("a payoff behind a payment is worth something, but less than the same payoff for free") {
        val rating = LimitedCardRater.heuristicRate(CircleOfAffliction)
        rating shouldBeGreaterThan LimitedCardRater.heuristicRate(blank)
        rating shouldBeLessThan LimitedCardRater.heuristicRate(freeDrain)
    }

    test("the AI names the opponent's color, not its own") {
        val cards = TestCards.all + CircleOfAffliction
        val d = GameTestDriver().apply {
            registerCards(cards)
            initGame(Deck.of("Swamp" to 40), Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player2, "Raging Goblin")
        val id = d.putCardInHand(d.player1, CircleOfAffliction.name)
        d.giveMana(d.player1, Color.BLACK, 2)
        d.castSpell(d.player1, id).error shouldBe null
        d.bothPass()
        val decision = d.state.pendingDecision.shouldBeInstanceOf<ChooseColorDecision>()
        val registry = CardRegistry().apply { register(cards) }
        AIPlayer.create(registry, d.player1, AiProfile.PRODUCTION_CHOICES).respondToDecision(d.state, decision)
            .shouldBeInstanceOf<ColorChosenResponse>().color shouldBe Color.RED
    }
})
