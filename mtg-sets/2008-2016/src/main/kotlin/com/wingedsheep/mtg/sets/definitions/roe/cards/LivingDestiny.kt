package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Living Destiny — Rise of the Eldrazi #195 (canonical printing)
 * {3}{G} · Instant
 *
 * As an additional cost to cast this spell, reveal a creature card from your hand.
 * You gain life equal to the revealed card's mana value.
 *
 * Same shape as Induce Despair: `EffectTarget.RevealedAsCost` reads the revealed card's mana value
 * as captured when the cost was paid.
 */
val LivingDestiny = card("Living Destiny") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, reveal a creature card from your hand.\n" +
        "You gain life equal to the revealed card's mana value."

    additionalCost(Costs.additional.RevealFromHand(filter = GameObjectFilter.Creature))

    spell {
        effect = Effects.GainLife(DynamicAmounts.manaValueOf(EffectTarget.RevealedAsCost()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "195"
        artist = "James Ryman"
        flavorText = "\"That our enemies are great only brings us greater hope.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/361399a4-04f3-4eef-8090-2caec7d1bb66.jpg?1783941962"
    }
}
