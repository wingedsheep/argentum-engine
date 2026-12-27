package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

val VectisGloves = card("Vectis Gloves") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+0 and has artifact landwalk. (It can't be blocked as long as defending player controls an artifact land.)\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EquippedCreature)
    }

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(
            permanentFilter = GameObjectFilter.Artifact and GameObjectFilter.Land,
            filter = Filters.EquippedCreature,
            landwalk = true
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "241"
        artist = "Joe Slucher"
        flavorText = "Thieves love technological innovations almost as much as artificers do."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cc098a4-24fa-492f-91f0-2e8b482c823b.jpg?1783926800"
    }
}
