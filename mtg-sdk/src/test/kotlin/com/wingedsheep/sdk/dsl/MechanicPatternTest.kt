package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ConniveEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class MechanicPatternTest : FunSpec({
    test("connive and recruit check their own discard before applying their payoff") {
        fun payoff(pattern: CompositeEffect, key: String) = pattern.effects.let { steps ->
            val choice = steps.filterIsInstance<SelectFromCollectionEffect>().single()
            val move = steps.filterIsInstance<MoveCollectionEffect>().single()
            val check = steps.last().shouldBeInstanceOf<ConditionalOnCollectionEffect>()
            choice.storeSelected shouldBe key
            move.from shouldBe key
            move.moveType shouldBe MoveType.Discard
            check.collection shouldBe key
            check.filter shouldBe GameObjectFilter.Nonland
            check.ifNotEmpty
        }

        val connive = Patterns.Hand.connive().shouldBeInstanceOf<ConniveEffect>()
        val body = connive.body.shouldBeInstanceOf<CompositeEffect>()
        payoff(body, "connive_discarded").shouldBeInstanceOf<AddCountersEffect>()
        payoff(Patterns.Mechanic.recruit(), "recruit_discarded").shouldBeInstanceOf<CreateTokenEffect>()
    }

    test("each forage payment emits the marker once before the optional payoff") {
        val draw = Effects.DrawCards(1)
        val choices = Patterns.Mechanic.forage(draw).choices
        choices.size shouldBe 2
        for (choice in choices) {
            val steps = choice.effect.shouldBeInstanceOf<CompositeEffect>().effects
            steps.count { it == Effects.Foraged() } shouldBe 1
            steps.takeLast(2) shouldBe listOf(Effects.Foraged(), draw)
        }
    }

    test("the player who blights chooses their own creature") {
        fun chooser(player: Player) = Patterns.Mechanic.blight(2, player).effects
            .filterIsInstance<SelectFromCollectionEffect>().single().chooser

        chooser(Player.You) shouldBe Chooser.Controller
        chooser(Player.TargetOpponent) shouldBe Chooser.TargetPlayer
        chooser(Player.TargetPlayer) shouldBe Chooser.TargetPlayer
    }
})
