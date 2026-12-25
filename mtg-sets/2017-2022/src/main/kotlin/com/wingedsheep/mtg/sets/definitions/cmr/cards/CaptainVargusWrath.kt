package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CaptainVargusWrath = card("Captain Vargus Wrath") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Orc Pirate"
    power = 1
    toughness = 1
    oracleText = "Whenever Captain Vargus Wrath attacks, Pirates you control get +1/+1 until end of turn for each " +
        "time you've cast a commander from the command zone this game."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(DynamicAmounts.commanderCastCount(), DynamicAmounts.commanderCastCount(), GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Pirate")))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "273"
        artist = "Randy Vargas"
        flavorText = "\"To be a successful cutthroat, you have to truly enjoy the work.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0beafec9-24db-4903-97c1-c5fe740ada83.jpg?1783928775"
    }
}
