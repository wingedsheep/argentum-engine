package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RadiantEssence = card("Radiant Essence") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 3
    oracleText = "This creature gets +1/+2 as long as an opponent controls a black permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 1, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.OpponentControls(GameObjectFilter.Permanent.withColor(Color.BLACK))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "276"
        artist = "Jennifer Law"
        flavorText = "\"Her beauty was the beauty of the Sun at midday, deadly to those who underestimated her strength.\"\n—Azeworai, \"Kenechi's Dream\""
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9b1853c-d5b9-4361-8a2f-36946a62847b.jpg?1783947050"
        ruling("2004-10-04", "In a multiplayer game, it gets the bonus if at least one opponent controls a black permanent.")
    }
}
