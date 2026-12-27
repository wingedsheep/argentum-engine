package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats

val RavenClanWarAxe = card("Raven Clan War-Axe") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, you may search your library and/or graveyard for a card named Eivor, Battle-Ready, reveal it, and put it into your hand. If you search your library this way, shuffle.\n" +
        "Equipped creature gets +2/+0 and has trample.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.searchLibraryAndOrGraveyard(
            filter = GameObjectFilter.Any.named("Eivor, Battle-Ready"),
            reveal = true,
            optional = true
        )
    }

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, Filters.EquippedCreature)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "297"
        artist = "Kim Sokol"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01de51d1-bbea-407c-b19e-dfef7fce1510.jpg?1783910892"
    }
}
