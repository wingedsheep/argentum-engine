package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WanShiTongAllKnowing = card("Wan Shi Tong, All-Knowing") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Bird Spirit"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "When Wan Shi Tong enters, target nonland permanent's owner puts it into their library second from " +
        "the top or on the bottom.\n" +
        "Whenever one or more cards are put into a library from anywhere, create two 1/1 colorless Spirit " +
        "creature tokens with \"This token can't block or be blocked by non-Spirit creatures.\""

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.PutSecondFromTopOrBottomOfLibrary(t)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoLibrary()
        effect = Effects.CreateToken(
            1, 1, emptySet(), setOf("Spirit"), count = 2, name = "Spirit",
            imageUri = "https://cards.scryfall.io/normal/front/f/5/f59eba51-458a-40e0-b754-999f91d5d839.jpg?1764117653",
            staticAbilities = listOf(
                CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Creature.withSubtype("Spirit")),
                CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withSubtype("Spirit"))
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "98"
        artist = "Axel Sauerwald"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/777fcc21-2856-4181-8ecd-c272f9769e36.jpg?1783904828"
        ruling("2025-10-02", "Wan Shi Tong, All-Knowing's last ability triggers only when cards are put into a library from somewhere other than the library. It won't trigger when you scry, surveil, or otherwise reorder cards in your library.")
    }
}
