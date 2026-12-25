package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.SetEnchantedLandType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LingeringMirage = card("Lingering Mirage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is an Island.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = SetEnchantedLandType("Island")
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Jerry Tiritilli"
        flavorText = "Birds frozen in flight. Sea turned to glass. Tolaria hidden in a mirror."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/050b4a82-a1d5-4dcc-9264-96005fdf53f5.jpg?1783946358"
        ruling("2008-10-01", "Cycling is an activated ability. Effects that interact with activated abilities (such as Stifle or Rings of Brighthearth) will interact with cycling. Effects that interact with spells (such as Remove Soul or Faerie Tauntings) will not.")
    }
}
