package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EmporiumThopterist = card("Emporium Thopterist") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Artificer"
    power = 1
    toughness = 1
    oracleText = "Thopters you control get +2/+0.\n" +
        "At the beginning of your upkeep, conjure a card named Ornithopter into your hand."

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Thopter")))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Conjure("Ornithopter")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Ryan Alexander Lee"
        flavorText = "\"All my machines come with a lifetime warranty! With exceptions, of course, for intentional crash, user error, and ghosts.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f1cde8b-e73e-4cca-973c-93f3936e70e0.jpg?1793873627"
    }
}
