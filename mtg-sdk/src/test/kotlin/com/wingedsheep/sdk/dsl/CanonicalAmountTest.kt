package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

class CanonicalAmountTest : FunSpec({
    test("all count facades produce one tree per zone and keep the player and filter") {
        val player = Player.EachOpponent
        val filter = GameObjectFilter.Creature
        for (zone in Zone.entries) {
            val expected = if (zone == Zone.BATTLEFIELD) DynamicAmounts.battlefield(player, filter).count()
                else DynamicAmount.AggregateZone(player, zone, filter)
            val amount = DynamicAmounts.count(player, zone, filter)
            amount shouldBe expected
            DynamicAmounts.zone(player, zone, filter).count() shouldBe expected
            Json.decodeFromString<DynamicAmount>(Json.encodeToString<DynamicAmount>(amount)) shouldBe expected
        }
        shouldThrow<IllegalArgumentException> { DynamicAmount.AggregateZone(player, Zone.BATTLEFIELD) }
    }

    test("life costs accept payer counts and reject other aggregates") {
        CostAtom.PayLife(DynamicAmounts.cardsInYourHand()).description shouldBe "pay 1 life for each card in your hand"
        CostAtom.PayLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count())
        shouldThrow<IllegalArgumentException> { CostAtom.PayLife(DynamicAmounts.zone(Player.You, Zone.HAND).maxManaValue()) }
        shouldThrow<IllegalArgumentException> { CostAtom.PayLife(DynamicAmounts.battlefield(Player.You).sumPower()) }
    }

    test("a clamped life total uses the same tree as the explicit maximum") {
        val amount = DynamicAmounts.nonNegative(DynamicAmounts.lifeTotal(Player.You))
        val expected = DynamicAmount.Max(DynamicAmount.Fixed(0), DynamicAmount.LifeTotal(Player.You))
        amount shouldBe expected
        amount.description shouldBe "your life total (if positive)"
        Json.decodeFromString<DynamicAmount>(Json.encodeToString<DynamicAmount>(amount)) shouldBe expected
    }
})
