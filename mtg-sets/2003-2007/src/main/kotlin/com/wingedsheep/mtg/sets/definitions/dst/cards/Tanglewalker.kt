package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Tanglewalker = card("Tanglewalker") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 2
    toughness = 2
    oracleText = "Each creature you control can't be blocked as long as defending player controls an artifact land."

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(
            permanentFilter = GameObjectFilter.Artifact and GameObjectFilter.Land,
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "86"
        artist = "Pete Venters"
        flavorText = "In bringing life to Mirrodin, Memnarch was more successful than he knew—for Mirrodin began to take on a life of its own."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23266fca-7bda-47ca-a72e-140ed51e94c0.jpg?1783944434"
    }
}
