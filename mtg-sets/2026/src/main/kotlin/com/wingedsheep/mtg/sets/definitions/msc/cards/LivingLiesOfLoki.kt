package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val LivingLiesOfLoki = card("Living Lies of Loki") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Villain"
    power = 1
    toughness = 3
    oracleText = "This creature gets +1/+0 for each other Illusion you control.\n" +
        "When this creature dies, draw a card."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Illusion"), excludeSelf = true).count(),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "627"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"Haha! My thickheaded brother, will you never learn?\"\n—Loki"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07e81366-e42d-4a94-9ea2-598c4b4b63ca.jpg?1783903071"
    }
}
