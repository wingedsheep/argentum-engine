package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Songstitcher = card("Songstitcher") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{1}{W}: Prevent all combat damage that would be dealt this turn by target attacking creature with " +
        "flying."

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val t = target(TargetFilter.Creature.attacking().withKeyword(Keyword.FLYING))
        effect = Effects.PreventDamage(
            target = t, direction = PreventionDirection.FromTarget, combatOnly = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Berry"
        flavorText = "The true names of birds are songs woven into their souls."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa8d306f-3f4e-4c21-9461-caa3daf4fc50.jpg?1783946365"
    }
}
