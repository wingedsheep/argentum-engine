package com.wingedsheep.engine.view

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** [ClientCard.castCost] — the hand's price replaces the printed cost of the same face. */
class HandCastCostTest : FunSpec({

    fun reducer(amount: Int) = card("Test Cost Reducer $amount") {
        manaCost = "{1}"
        typeLine = "Creature — Golem"
        power = 1
        toughness = 1
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
                modification = CostModification.ReduceGeneric(amount),
            )
        }
    }

    fun creature(name: String, cost: String = "{3}{G}", init: com.wingedsheep.sdk.dsl.CardBuilder.() -> Unit = {}) = card(name) {
        manaCost = cost
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        init()
    }

    val adventure = creature("Test Adventurer") {
        adventure("Test Quest") {
            manaCost = "{G}"
            typeLine = "Sorcery — Adventure"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val prepare = creature("Test Preparer") {
        prepare("Test Lesson") {
            manaCost = "{G}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val modal = creature("Test Modal Front") {
        modalBack("Test Modal Back") {
            manaCost = "{G}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
    }

    fun castCost(inHand: CardDefinition, discount: Int): String? {
        val d = GameTestDriver()
        val source = reducer(discount)
        d.registerCards(TestCards.all + listOf(source, inHand))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, source.name)
        val id = d.putCardInHand(p, inHand.name)
        return ClientStateTransformer(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
            .transform(d.state, p).cards[id]!!.castCost
    }

    for (inHand in listOf(adventure, prepare, modal)) {
        test("${inHand.layout} shows its front face's discount") {
            castCost(inHand, 1) shouldBe "{2}{G}"
        }
    }

    test("a cost reduced to nothing shows {0}") {
        castCost(creature("Test Colorless Bear", "{2}"), 2) shouldBe "{0}"
    }

    test("a spell no modifier applies to carries no cost") {
        val instant = card("Test Instant") {
            manaCost = "{3}{G}"
            typeLine = "Instant"
            spell { effect = Effects.GainLife(1) }
        }
        castCost(instant, 1) shouldBe null
    }
})
