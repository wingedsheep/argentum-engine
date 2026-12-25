package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KorHaven = card("Kor Haven") {
    colorIdentity = "W"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{W}, {T}: Prevent all combat damage that would be dealt by target attacking creature this turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.PreventDamage(target = t, direction = PreventionDirection.FromTarget, combatOnly = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d5529ca-5c20-4dfd-8595-96d6dfa6debe.jpg?1783945806"
    }
}
