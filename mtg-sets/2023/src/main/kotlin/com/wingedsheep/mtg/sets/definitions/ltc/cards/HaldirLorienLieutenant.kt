package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HaldirLorienLieutenant = card("Haldir, Lórien Lieutenant") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elf Soldier"
    power = 0
    toughness = 0
    oracleText = "Haldir enters with X +1/+1 counters on it.\n" +
        "Vigilance\n" +
        "{5}{G}: Until end of turn, other Elves you control gain vigilance and get +1/+1 for each +1/+1 " +
        "counter on Haldir."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    keywords(Keyword.VIGILANCE)

    val others = GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Elf"), excludeSelf = true)

    activatedAbility {
        cost = Costs.Mana("{5}{G}")
        effect = Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, others) then
            Patterns.Group.modifyStatsForAll(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), others)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Syd Mills"
        flavorText = "\"Now you must be brought before the Lord and the Lady.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/4/440e5796-9264-4649-bf2f-58826dd0352c.jpg?1783916026"
    }
}
