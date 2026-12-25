package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val MeatsqueakHoardLord = card("Meatsqueak, Hoard Lord") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Squirrel"
    power = 2
    toughness = 3
    oracleText = "Whenever another creature dies, create a Food token. This ability triggers only once each turn. " +
        "(It's an artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "For every seven Foods you control, Squirrels you control get +3/+3."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        oncePerTurn = true
        effect = Effects.CreateFood()
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Squirrel")),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Food")).count() / 7 * 3,
            toughnessBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Food")).count() / 7 * 3
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Filipe Pagliuso"
        flavorText = "One squirrel in Krosa never goes hungry."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9121582e-5a24-45c6-8c81-c296e379b3fb.jpg?1792740008"
    }
}
