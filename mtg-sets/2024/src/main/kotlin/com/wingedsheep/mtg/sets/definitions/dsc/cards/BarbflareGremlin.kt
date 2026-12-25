package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarbflareGremlin = card("Barbflare Gremlin") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Gremlin"
    power = 3
    toughness = 2
    oracleText = "First strike, haste\n" +
        "Whenever a player taps a land for mana, if this creature is tapped, that player adds one mana of " +
        "any type that land produced. Then that land deals 1 damage to that player."

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land,
            amount = DynamicAmounts.conditional(Conditions.SourceMatches(GameObjectFilter.Any.tapped()), 1, 0),
            rider = Effects.If(
                Conditions.SourceMatches(GameObjectFilter.Any.tapped()),
                Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.TriggeringEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Matt Stewart"
        flavorText = "\"You think burning the pie to a crisp was bad? You should see what it did to the chef!\"\n—Meg, supply runner"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/825f509c-272e-4c91-a139-da3c67bd6b33.jpg?1783909657"
        ruling("2024-09-20", "Barbflare Gremlin's last ability is a mana ability. It doesn't use the stack and can't be responded to.")
    }
}
