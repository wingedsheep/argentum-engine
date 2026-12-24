package com.wingedsheep.rules.replacement

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
/**
 * What a permanent asks as it enters doesn't depend on how it gets there: cast, put onto the
 * battlefield from another zone, or created as a token that's a copy.
 */
class EntersAnyWayTest : RulesTest({

    /** Puts [card] onto the battlefield under your control, up to the first question it asks. */
    val ways: Map<String, Game.(CardDefinition) -> Unit> = mapOf(
        "cast" to { card ->
            if (card.typeLine.isAura) you.casts(card, you.creatures.last()) else you.casts(card)
            resolveTop()
        },
        "put onto the battlefield" to { card ->
            you.casts(targeting(TargetFilter.CardInGraveyard) { Effects.Move(it, Zone.BATTLEFIELD) }, you.hasInGraveyard(card))
            resolveTop()
        },
        "a token copy" to { card ->
            val model = if (card.typeLine.isAura) you.resolves(card, opponent.creatures.first()) else opponent.controls(card)
            you.casts(targeting(TargetFilter.Permanent) { Effects.CreateTokenCopyOfTarget(it) }, model)
            resolveTop()
        },
    )

    /** [card] enters each way; [answers] what it asks, and then [outcome] holds for it. */
    fun Section.enters(words: String, card: CardDefinition, answers: Game.() -> Unit, outcome: Game.(Obj) -> Unit) {
        for ((way, puts) in ways) fact("$words, $way") {
            you.controls(creature(1, 1))
            opponent.controls(creature(6, 6))
            val before = you.battlefield.toSet()
            puts(card)
            answers()
            outcome(you.battlefield.last { it !in before })
        }
    }

    section("As it enters") {
        enters("a color is chosen", creature(2, 2, cost = "{0}") {
            replacementEffect(EntersWithChoice(ChoiceType.COLOR))
            staticAbility { ability = GrantChosenColor(Group.source()) }
        }, { chooseColor(Color.RED) }) { it.colors shouldBe setOf("RED") }

        enters("a creature is copied", creature(0, 1) { replacementEffect(EntersAsCopy()) }, {
            choose(opponent.creatures.first { it.power == 6 })
        }) { it.stats shouldBe (6 to 6) }

        enters("life is paid, or it's tapped", artifact { replacementEffect(EntersTapped(payLifeCost = 3)) }, { yes() }) {
            (it.isTapped to you.life) shouldBe (false to 17)
        }

        enters("creatures are devoured", creature(5, 5) {
            keywords(Keyword.DEVOUR)
            keywordAbility(KeywordAbility.devour(2))
            replacementEffect(EntersWithDevour(multiplier = 2))
        }, { choose(you.creatures.first { it.power == 1 }) }) { it.counters() shouldBe 2 }

        enters("riot is a counter, or haste", creature(2, 2) { riot() }, { chooseOption("counter") }) { it.stats shouldBe (3 to 3) }

        enters("an opponent may pay tribute", creature(4, 4) { tribute(3) }, { chooseOption("Pay tribute") }) { it.stats shouldBe (7 to 7) }

        enters("a price is paid", artifact { replacementEffect(EntersOnlyIfPaid(Costs.pay.Sacrifice(Filter.Creature))) }, {
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(you.creatures.first())
        }) { you.creatures.size shouldBe 0 }

        enters("it's tapped", artifact { replacementEffect(EntersTapped()) }, {}) { it.isTapped shouldBe true }

        enters("something happens first", artifact { replacementEffect(OnEnterRun(gainLife())) }, {}) { you.life shouldBe 21 }

    }

    section("Several tokens") {
        fact("each is asked, and none devours what another did") {
            val snacks = List(3) { you.controls(creature(1, 1)) }
            val model = opponent.controls(creature(5, 5) { replacementEffect(EntersWithDevour(multiplier = 1)) })
            you.casts(targeting(TargetFilter.Permanent) { Effects.CreateTokenCopyOfTarget(it, count = 2) }, model)
            resolveTop()
            choose(snacks[0])
            illegal { choose(snacks[0]) }
            choose(snacks[1], snacks[2])
            you.tokens.map { it.counters() } shouldBe listOf(1, 2)
        }
    }

    section("A token copy of a Clone") {
        fun Game.copiesAClone() {
            val model = you.hasInGraveyard(creature(0, 1) { replacementEffect(EntersAsCopy()) })
            you.casts(targeting(TargetFilter.CardInGraveyard) { Effects.CreateTokenCopyOfTarget(it, count = 2) }, model)
            resolveTop()
        }
        fact("is asked what the creature it became asks") {
            val snack = you.controls(creature(1, 1))
            val (hydra, bear) = listOf(creature(5, 5) { replacementEffect(EntersWithDevour(multiplier = 2)) }, creature(2, 2))
                .map { opponent.controls(it) }
            copiesAClone()
            choose(bear)
            choose(hydra)
            choose(snack)
            you.tokens.map { it.stats to it.counters() } shouldBe listOf((2 to 2) to 0, (7 to 7) to 2)
        }
        fact("pays to enter, or isn't created") {
            val golem = opponent.controls(creature(6, 6) { replacementEffect(EntersOnlyIfPaid(Costs.pay.Sacrifice(Filter.Creature))) })
            you.controls(creature(1, 1))
            copiesAClone()
            choose(golem)
            choose(golem)
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(you.creatures.first())
            you.creatures.map { it.stats } shouldBe listOf(6 to 6)
        }
    }

    section("An Aura") {
        enters("is attached to something", aura { staticAbility { ability = ModifyStats(3, 3) } }, {
            if (decision != null) chooseTargets(you.creatures.first())
        }) { you.creatures.first().stats shouldBe (4 to 4) }
    }
})
