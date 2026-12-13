package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ReturnSelfFromExileTransformedEffect
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class CraftDslTest : FunSpec({
    fun ability(configure: CardBuilder.() -> Unit) = card("Test Workshop") {
        typeLine = "Artifact"
        configure(this)
    }.activatedAbilities.single()

    test("exact counts set both payment bounds and the material label") {
        val one = ability { craft(GameObjectFilter.Artifact, "{3}", count = 1) }
        one.descriptionOverride shouldBe "Craft with artifact — {3}"
        one.cost.description shouldBe "{3}, Exile this permanent, Exile an artifact you control or an artifact card from your graveyard"
        one.cost shouldBe Costs.Composite(Costs.Mana("{3}"), Costs.Craft(GameObjectFilter.Artifact, 1, 1))

        val two = ability { craft(GameObjectFilter.Creature, "{4}", count = 2) }
        two.descriptionOverride shouldBe "Craft with two creatures — {4}"
        two.cost shouldBe Costs.Composite(Costs.Mana("{4}"), Costs.Craft(GameObjectFilter.Creature, 2, 2))
        two.timing shouldBe TimingRule.SorcerySpeed
        two.effect shouldBe ReturnSelfFromExileTransformedEffect
    }

    test("minimum, bounded and custom wording all use the same material cost") {
        fun label(min: Int, max: Int? = null, text: String? = null) =
            ability { craft(GameObjectFilter.Artifact, "{1}", text, min, max) }.descriptionOverride

        label(1) shouldBe "Craft with one or more artifacts — {1}"
        label(2) shouldBe "Craft with two or more artifacts — {1}"
        label(1, 3) shouldBe "Craft with one to three artifacts — {1}"
        label(1, 1, "an artifact") shouldBe "Craft with an artifact — {1}"
    }

    test("distinct materials share their list between the label and the payment") {
        val slots = listOf(GameObjectFilter.Artifact, GameObjectFilter.Creature)
        val mixed = ability { craft(slots, "{2}") }
        mixed.descriptionOverride shouldBe "Craft with an artifact and a creature — {2}"
        val cost = mixed.cost.shouldBeInstanceOf<AbilityCost.Composite>().costs.last()
        cost shouldBe AbilityCost.Craft(GameObjectFilter(anyOf = slots), 2, 2, slots)
        cost.description shouldBe "Exile this permanent, Exile an artifact and a creature from among permanents you control and/or cards in your graveyard"
    }

    test("reject impossible material counts at definition time") {
        shouldThrow<IllegalArgumentException> { ability { craft(GameObjectFilter.Artifact, "{1}", count = 0) } }
        shouldThrow<IllegalArgumentException> {
            ability { craft(GameObjectFilter.Artifact, "{1}", minCount = 2, maxCount = 1) }
        }
        shouldThrow<IllegalArgumentException> { ability { craft(emptyList(), "{1}") } }
    }
})
