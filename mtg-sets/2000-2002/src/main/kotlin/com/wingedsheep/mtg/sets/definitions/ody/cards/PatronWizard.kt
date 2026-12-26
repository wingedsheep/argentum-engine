package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PatronWizard = card("Patron Wizard") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Tap an untapped Wizard you control: Counter target spell unless its controller pays {1}."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Wizard"))
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{1}")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Donato Giancola"
        flavorText = "\"The best way to teach is by example.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10b863b8-7780-4bbe-a7f8-46bfdcb34a2b.jpg?1783945259"
        ruling("2004-10-04", "Since the cost does not include the {T} symbol, it can tap itself even on the turn it enters.")
    }
}
