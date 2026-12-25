package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Watchdog = card("Watchdog") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Dog"
    power = 1
    toughness = 2
    oracleText = "This creature blocks each combat if able.\n" +
        "As long as this creature is untapped, all creatures attacking you get -1/-0."

    staticAbility {
        ability = MustBlock()
    }

    staticAbility {
        condition = Conditions.SourceIsUntapped
        ability = ModifyStats(-1, 0, GroupFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "314"
        artist = "Richard Kane Ferguson"
        flavorText = "Its growl is a long, rumbling grind of gears and clockwork, its bark a blast of hissing steam."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c2ffc07-9993-40de-b36e-33c7afd4cfc2.jpg?1783946598"
        ruling("2008-04-01", "The second ability is no longer triggered. It continuously checks the tapped/untapped status of the Watchdog, and gives them -1/-0 as appropriate.")
    }
}
