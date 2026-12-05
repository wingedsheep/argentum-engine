package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Induce Despair — Rise of the Eldrazi #114 (canonical printing)
 * {2}{B} · Instant
 *
 * As an additional cost to cast this spell, reveal a creature card from your hand.
 * Target creature gets -X/-X until end of turn, where X is the revealed card's mana value.
 *
 * The revealed card stays in hand (revealing moves nothing); `EffectTarget.RevealedAsCost` reads
 * its mana value as captured when the cost was paid, which is also its last-known value if it has
 * left the hand by resolution (Titan's Presence / Charge of the Forever-Beast shape).
 */
val InduceDespair = card("Induce Despair") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, reveal a creature card from your hand.\n" +
        "Target creature gets -X/-X until end of turn, where X is the revealed card's mana value."

    additionalCost(Costs.additional.RevealFromHand(filter = GameObjectFilter.Creature))

    spell {
        val creature = target(TargetFilter.Creature)
        val x = -DynamicAmounts.manaValueOf(EffectTarget.RevealedAsCost())
        effect = Effects.ModifyStats(power = x, toughness = x, target = creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Igor Kieryluk"
        flavorText = "All the angel saw was her doom."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b0c6980-a371-4cb5-b684-3ebddd4890f8.jpg?1783941984"
    }
}
