package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NighthawkDarkDefender = card("Nighthawk, Dark Defender") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever Nighthawk or another Hero you control enters, target creature gets +1/+1 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Hero")).enters())
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "604"
        artist = "Jurijus Chitrovas"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee250dd3-72fe-4387-be53-97e3ac5e5945.jpg?1783903081"
    }
}
