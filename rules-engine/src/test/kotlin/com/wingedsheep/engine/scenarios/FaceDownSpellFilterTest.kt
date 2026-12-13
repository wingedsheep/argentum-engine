package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A spell cast face down is a nameless, colorless 2/2 creature spell with mana value 0 (CR 708.2,
 * 708.4) to every filter that reads the stack: cast triggers and "target … spell" alike. The entity
 * keeps its real card, so nothing about that card may leak through.
 */
class FaceDownSpellFilterTest : FunSpec({

    val morph = card("Test Morph Relic") {
        manaCost = "{4}{R}"
        typeLine = "Artifact — Equipment"
        oracleText = "Morph {3}"
        morph = "{3}"
    }
    fun watcher(name: String, filter: GameObjectFilter) = card(name) {
        manaCost = "{2}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.casts(filter)
            effect = Effects.GainLife(1)
        }
    }
    val creatureWatcher = watcher("Test Creature Watcher", GameObjectFilter.Creature)
    val artifactWatcher = watcher("Test Artifact Watcher", GameObjectFilter.Artifact)

    fun driver(vararg permanents: String): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(morph, creatureWatcher, artifactWatcher))
        it.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        permanents.forEach { name -> it.putPermanentOnBattlefield(it.player1, name) }
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val card = it.putCardInHand(it.player1, "Test Morph Relic")
        it.giveColorlessMana(it.player1, 3)
        it.submitSuccess(CastSpell(it.player1, card, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool))
    }

    test("it triggers 'whenever you cast a creature spell'") {
        driver("Test Creature Watcher").state.stack.size shouldBe 2
    }

    test("it doesn't trigger off the hidden card's own type") {
        driver("Test Artifact Watcher").state.stack.size shouldBe 1
    }

    test("a filter over spells on the stack sees only the 2/2") {
        val d = driver()
        val spell = d.state.stack.single()
        fun matches(filter: GameObjectFilter) = PredicateEvaluator(null).matches(
            d.state, d.state.projectedState, spell, filter, PredicateContext(controllerId = d.player2)
        )
        matches(GameObjectFilter.Creature) shouldBe true
        matches(GameObjectFilter.Creature.manaValueAtMost(0)) shouldBe true
        matches(GameObjectFilter.Artifact) shouldBe false
        matches(GameObjectFilter.Any.withColor(Color.RED)) shouldBe false
        matches(GameObjectFilter.Any.withSubtype(Subtype("Equipment"))) shouldBe false
        matches(GameObjectFilter.Any.manaValueAtLeast(4)) shouldBe false
    }
})
