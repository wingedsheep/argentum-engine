package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class MovePatternTest : FunSpec({
    test("tracking changes only the output key and consumes a single step") {
        val destination = CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking)
        val choice = EnteringAttackDefender.CONTROLLER_CHOOSES
        val stats = EntersWithCharacteristics(power = 3, toughness = 2)
        val pipeline = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            moveTracked(hand, destination, filter = GameObjectFilter.Creature, attackDefender = choice, entersWith = stats)
            val next = gather(Zone.HAND)
            move(next, destination, filter = GameObjectFilter.Creature, attackDefender = choice, entersWith = stats)
        }.shouldBeInstanceOf<CompositeEffect>()
        val (tracked, ordinary) = pipeline.effects.filterIsInstance<MoveCollectionEffect>()
        tracked.storeMovedAs shouldBe "moved1"
        tracked.attackDefender shouldBe choice
        tracked.entersWith shouldBe stats
        ordinary.from shouldBe "gathered2"
        ordinary.storeMovedAs shouldBe null
        tracked.copy(from = ordinary.from, storeMovedAs = null) shouldBe ordinary
    }

    test("writing back to the source is explicit and fresh outputs reject name collisions") {
        val exile = CardDestination.ToZone(Zone.EXILE)
        val pipeline = Effects.Pipeline {
            val cards = gather(Zone.HAND)
            move(cards, exile, storeMovedAs = cards)
        }.shouldBeInstanceOf<CompositeEffect>()
        val move = pipeline.effects.last().shouldBeInstanceOf<MoveCollectionEffect>()
        move.storeMovedAs shouldBe move.from

        shouldThrow<IllegalArgumentException> {
            Effects.Pipeline {
                val cards = gather(Zone.HAND, name = "cards")
                moveTracked(cards, exile, name = "cards")
            }
        }
    }

    test("every permanent airbend grants the owner a fixed cost on the actual exile result") {
        val cost = ManaCost.parse("{3}")
        val variants = listOf(
            Effects.Airbend(cost),
            Effects.AirbendTriggeringPermanent(cost),
            Effects.AirbendAll(GameObjectFilter.Creature, cost = cost)
        )
        val tails = variants.map { variant ->
            val steps = variant.shouldBeInstanceOf<CompositeEffect>().effects
            steps.takeLast(3)
        }
        tails.distinct().size shouldBe 1
        val move = tails.first()[0].shouldBeInstanceOf<MoveCollectionEffect>()
        val permission = tails.first()[1].shouldBeInstanceOf<GrantMayPlayFromExileEffect>()
        move.storeMovedAs shouldBe "airbendExiled"
        permission.from shouldBe move.storeMovedAs
        permission.ownerControls shouldBe true
        permission.expiry shouldBe MayPlayExpiry.Permanent
        permission.fixedAlternativeManaCost shouldBe cost
    }
})
