package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OpalineBracers = card("Opaline Bracers") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Sunburst (This artifact enters with a charge counter on it for each color of mana spent to cast " +
        "it.)\n" +
        "Equipped creature gets +X/+X, where X is the number of charge counters on this Equipment.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    keywords(Keyword.SUNBURST)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.countersOnSelf(CounterType.CHARGE),
            toughnessBonus = DynamicAmounts.countersOnSelf(CounterType.CHARGE)
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Anthony S. Waters & Cara Mitten"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3ae84edd-1294-4722-89d1-84d9f336871c.jpg?1783944376"
    }
}
