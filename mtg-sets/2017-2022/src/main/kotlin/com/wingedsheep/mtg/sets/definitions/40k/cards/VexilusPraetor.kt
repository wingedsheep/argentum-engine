package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VexilusPraetor = card("Vexilus Praetor") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Custodes Warrior"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "Vigilance\n" +
        "Aegis of the Emperor — Commanders you control have protection from everything."

    keywords(Keyword.FLASH, Keyword.VIGILANCE)

    staticAbility {
        ability = GrantProtectionFromToGroup(ProtectionScope.Everything, GroupFilter(GameObjectFilter.Permanent.commander().youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19★"
        artist = "Zezhou Chen"
        flavorText = "There is no greater bulwark than the Praetors of the Adeptus Custodes, the bodyguards of the Emperor of Mankind."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58713dfe-c04c-4038-9c8d-37d5ba9fc24d.jpg?1783920939"
        ruling("2022-10-07", "Protection from everything means that commanders you control can't be the target of any spells or abilities, they can't be blocked, nothing can be attached to them, and all damage that would be dealt to them is prevented. They can still be affected in other ways (such as by Their Name is Death, for example).")
    }
}
