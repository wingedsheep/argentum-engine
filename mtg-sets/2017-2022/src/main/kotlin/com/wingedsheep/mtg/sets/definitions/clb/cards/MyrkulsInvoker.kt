package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MyrkulsInvoker = card("Myrkul's Invoker") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Cat Rogue"
    power = 2
    toughness = 3
    oracleText = "Psychic Blades — {8}: Creatures you control get +2/+0 and gain menace until end of turn. (A " +
        "creature with menace can't be blocked except by two or more creatures.)"

    activatedAbility {
        cost = Costs.Mana("{8}")
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter.AllCreaturesYouControl) then Patterns.Group.grantKeywordToAll(Keyword.MENACE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Aaron J. Riley"
        flavorText = "\"Your death will make a fine tribute for the Lord of Bones.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca67faa9-2c23-4cc5-b77f-ff75cf0349f3.jpg?1783922758"
    }
}
