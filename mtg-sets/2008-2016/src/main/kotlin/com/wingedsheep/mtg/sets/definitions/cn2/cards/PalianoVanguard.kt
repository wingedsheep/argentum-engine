package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PalianoVanguard = card("Paliano Vanguard") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "Draft this card face up.\n" +
        "As you draft a creature card, you may reveal it, note its creature types, then turn this card face down.\n" +
        "Other creatures you control of a type you noted for cards named Paliano Vanguard get +1/+1."

    draftAbility = DraftAbility.PALIANO_VANGUARD

    staticAbility {
        val noted = GameObjectFilter.Creature.youControl().inDraftRecord(DraftAbility.PALIANO_VANGUARD, DraftField.SUBTYPE)
        ability = ModifyStats(1, 1, GroupFilter(noted, excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b120f2d-2585-4827-a8c5-d6ecdc8108e5.jpg?1783937364"
    }
}
