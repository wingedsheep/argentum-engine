package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val BaruWurmspeaker = card("Baru, Wurmspeaker") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Druid"
    power = 3
    toughness = 3
    oracleText = "Wurms you control get +2/+2 and have trample.\n" +
        "{7}{G}, {T}: Create a 4/4 green Wurm creature token. This ability costs {X} less to activate, " +
        "where X is the greatest power among Wurms you control."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Wurm")))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Wurm")))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{7}{G}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Wurm"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/e/d/edcfb468-6389-4e72-80af-d0d4442e6988.jpg?1783921126"
        )
        genericCostReduction = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withSubtype("Wurm")).maxPower()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cae4149-d8ef-4772-9db4-cb576bef61b5.jpg?1783921468"
        ruling("2022-09-09", "The cost reduction of Baru’s last ability can’t reduce the cost to activate it to less than {G}, even if you control a Wurm with power greater than 7.")
    }
}
