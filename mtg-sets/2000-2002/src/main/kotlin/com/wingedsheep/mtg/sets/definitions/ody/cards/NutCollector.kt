package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NutCollector = card("Nut Collector") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, you may create a 1/1 green Squirrel creature token.\n" +
        "Threshold — All Squirrels get +2/+2 as long as there are seven or more cards in your graveyard."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.CreateToken(power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel")))
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Permanent.withSubtype("Squirrel"))),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "259"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4eec210-5df0-4fb8-8eb1-e616d9995acc.jpg?1783945213"
        ruling("2022-12-08", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to Squirrels may become lethal if the number of cards in your graveyard falls below seven.")
    }
}
