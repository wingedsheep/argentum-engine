package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.TimingRule
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** What auto-pay spent on a cost, when part of the mana it made paid a filter land's own {1} instead. */
class SpentManaTest : FunSpec({
    val doubleBlack = card("Test Double-Black Land") {
        typeLine = "Land"
        activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.BLACK, 2); manaAbility = true; timing = TimingRule.ManaAbility }
    }
    val filter = card("Test Green-White Filter") {
        typeLine = "Land"
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
            effect = Effects.AddMana(Color.GREEN) then Effects.AddMana(Color.WHITE)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }

    for ((cost, spent) in listOf(
        // The double land is tapped for the {1}; its other black floats, or pays generic.
        "{G}" to SpentMana(green = 1),
        "{G}{W}" to SpentMana(green = 1, white = 1),
        "{G}{W}{1}" to SpentMana(green = 1, white = 1, black = 1),
        // The double land is tapped for {B}; its other black pays the {1}.
        "{B}{G}" to SpentMana(black = 1, green = 1),
        "{B}{G}{W}" to SpentMana(black = 1, green = 1, white = 1),
    )) test("$cost from a double land and a filter land") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(doubleBlack, filter))
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.putPermanentOnBattlefield(d.player1, doubleBlack.name)
        d.putPermanentOnBattlefield(d.player1, filter.name)
        val solution = ManaSolver(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = d.cardRegistry))
            .solve(d.state, d.player1, ManaCost.parse(cost))
        solution shouldNotBe null
        val actual = solution!!.spentMana(d.state)
        actual.copy(provenance = SpentManaProvenance()) shouldBe spent
        actual.provenance.byCardType[CardType.LAND] shouldBe spent.total
        solution.sources.size shouldBe 2
        // All four mana the lands make is spent, floats, or paid the {1}.
        ManaPool().withTapProduction(d.state, solution).total shouldBe 3
    }
})
