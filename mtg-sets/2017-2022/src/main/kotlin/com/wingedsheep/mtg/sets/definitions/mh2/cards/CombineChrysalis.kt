package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CombineChrysalis = card("Combine Chrysalis") {
    manaCost = "{G}{U}"
    colorIdentity = "UG"
    typeLine = "Artifact"
    oracleText = "Creature tokens you control have flying.\n" +
        "{2}{G}{U}, {T}, Sacrifice a token: Create a 4/4 green Beast creature token. Activate only as a " +
        "sorcery."

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl().token()))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}{U}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Permanent.token()))
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Beast"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/a/1/a1eff7f8-b645-41cb-bcd9-3dc1ab10200e.jpg?1783926590"
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "191"
        artist = "Hector Ortiz"
        flavorText = "\"What do you want to be, now that you're grown up?\"\n—Yolov, Simic bioengineer"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7d54ec2-a458-4e13-97b8-be99b7338548.jpg?1783926818"
        ruling("2021-06-18", "You can sacrifice any token you control to activate the last ability, not just creature tokens.")
    }
}
