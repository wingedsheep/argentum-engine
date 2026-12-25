package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Brand = card("Brand") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Gain control of all permanents you own. (This effect lasts indefinitely.)\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}"))

    spell {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.ownedByYou()), Effects.GainControl(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Donato Giancola"
        flavorText = "\"By this glyph I affirm your role.\"\n—Urza, to Karn"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/bafbd034-c8a0-4798-a680-555c13bdd251.jpg?1783946334"
        ruling("2009-10-01", "A token's owner is the player who created it.")
    }
}
