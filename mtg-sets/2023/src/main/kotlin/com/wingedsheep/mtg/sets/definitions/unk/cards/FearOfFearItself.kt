package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FearOfFearItself = card("Fear of Fear Itself") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment Creature — Nightmare"
    power = 4
    toughness = 4
    oracleText = "{2}: Target creature gains fear until end of turn. (It can't be blocked except by artifact creatures and/or black creatures.)"

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FEAR, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20250908"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d180b660-21e5-4a92-9d1e-2e3f490fe557.jpg?1783905257"
    }
}
