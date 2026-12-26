package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RakaDisciple = card("Raka Disciple") {
    manaCost = "{R}"
    colorIdentity = "WUR"
    typeLine = "Creature — Minotaur Wizard"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}: Prevent the next 1 damage that would be dealt to any target this turn.\n" +
        "{U}, {T}: Target creature gains flying until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Arnie Swekel"
        flavorText = "\"The strong can also be subtle.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41462d43-4f9f-46ba-b79d-434597e74b6b.jpg?1783945343"
    }
}
