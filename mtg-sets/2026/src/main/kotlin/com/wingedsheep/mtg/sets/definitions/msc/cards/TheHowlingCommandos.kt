package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheHowlingCommandos = card("The Howling Commandos") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 3
    toughness = 1
    oracleText = "{5}: Creatures you control get +1/+1 until end of turn. Soldiers you control gain vigilance until " +
        "end of turn."

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Soldier")))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "598"
        artist = "Ivan Shavrin"
        flavorText = "\"We've been fightin' this or that war our whole lives. And yeah, war is hell, but spend enough time in hell and you can fight like the devil.\"\n—Dum Dum Dugan"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1982da2-4ed5-4fa7-aa88-26362b7b4dc5.jpg?1783903082"
    }
}
