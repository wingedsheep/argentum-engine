package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DivineSacrament = card("Divine Sacrament") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "White creatures get +1/+1.\n" +
        "Threshold — White creatures get an additional +1/+1 as long as there are seven or more cards in " +
        "your graveyard."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE)))
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE))),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Ray Lago"
        flavorText = "Their whispered prayers rally the nomads better than any war cry could."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f69ecef5-4f1a-4463-8908-7c0ef955b02d.jpg?1783945279"
        ruling("2022-12-08", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to white creatures you control may become lethal if the number of cards in your graveyard falls below seven or if Divine Sacrament leaves the battlefield.")
    }
}
