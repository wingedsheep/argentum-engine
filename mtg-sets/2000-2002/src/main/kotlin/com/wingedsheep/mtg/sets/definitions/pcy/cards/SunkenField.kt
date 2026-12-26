package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SunkenField = card("Sunken Field") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Counter target spell unless its controller pays {1}.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(TargetFilter.SpellOnStack)
            effect = Effects.CounterUnlessPays("{1}")
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Donato Giancola"
        flavorText = "The land is heavy with promise, the harvest ripe with betrayal."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9211ee02-e854-4414-92b1-65a7af29f0b9.jpg?1783945788"
        ruling("2004-10-04", "The spell’s controller gets the option to pay when the ability resolves.")
    }
}
