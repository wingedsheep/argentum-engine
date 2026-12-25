package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.IsAllCreatureTypes
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AmorphousAxe = card("Amorphous Axe") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+0 and is every creature type.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(3, 0, Filters.EquippedCreature)
    }

    staticAbility {
        ability = IsAllCreatureTypes(GroupFilter.attachedCreature())
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "219"
        artist = "Martina Pilcerova"
        flavorText = "A weapon forged for every hand."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d149ede-3201-451a-a640-d0c10b024dbc.jpg?1783933075"
    }
}
