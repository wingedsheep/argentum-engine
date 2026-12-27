package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats

val FoulWatcher = card("Foul Watcher") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Bird"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, surveil 1. (Look at the top card of your library. You may put that card into your graveyard.)\n" +
        "Delirium — This creature gets +1/+0 as long as there are four or more card types among cards in your graveyard."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(1)
    }

    staticAbility {
        ability = ModifyStats(1, 0, Filters.Self)
        condition = Conditions.Delirium()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71d00175-5e5e-40dd-a71b-5ba56d763134.jpg?1783926879"
    }
}
