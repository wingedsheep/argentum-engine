package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MirkwoodElk = card("Mirkwood Elk") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elk"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever this creature enters or attacks, return target Elf card from your graveyard to your " +
        "hand. You gain life equal to that card's power."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou().withSubtype("Elf"), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t) then Effects.GainLife(DynamicAmounts.powerOf(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Christina Kraus"
        flavorText = "\"Whereas the light perceives the very heart of the darkness, its own secret has not been discovered.\"\n—Haldir"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cf84c03-a131-451b-99ee-64330c1f2e26.jpg?1783916025"
        ruling("2023-06-16", "In the rare case that the Elf card you return to your hand doesn't have power, you'll gain 0 life.")
    }
}
