package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MountedArchers = card("Mounted Archers") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier Archer"
    power = 2
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "{W}: This creature can block an additional creature this turn."

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantStaticAbility(
            CanBlockAdditionalForCreatureGroup(filter = GroupFilter.source()),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f3abcf2-fe52-4096-8fdb-6917d75a04e3.jpg?1783946664"
        ruling("2008-04-01", "This card now uses the Reach keyword ability to enable the blocking of flying creatures. This works because a creature with flying can only be blocked by creatures with flying or reach.")
        ruling("2004-10-04", "You can use the ability multiple times so it can block more than two creatures.")
    }
}
