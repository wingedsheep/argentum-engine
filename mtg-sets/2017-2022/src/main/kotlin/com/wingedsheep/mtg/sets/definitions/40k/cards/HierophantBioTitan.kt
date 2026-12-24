package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val HierophantBioTitan = card("Hierophant Bio-Titan") {
    manaCost = "{10}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 12
    toughness = 12
    oracleText = "Frenzied Metabolism — As an additional cost to cast this spell, you may remove any number of " +
        "+1/+1 counters from among creatures you control. This spell costs {2} less to cast for each " +
        "counter removed this way.\n" +
        "Reach, vigilance, ward {2}\n" +
        "Titanic — This creature can't be blocked by creatures with power 2 or less."

    additionalCost(
        Costs.additional.RemoveXCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            filter = GameObjectFilter.Creature,
            reductionPerCounter = 2
        )
    )

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92★"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7626f4e-aab7-40b9-8f26-e033ba10112f.jpg?1783920875"
        ruling("2022-10-07", "Heirophant Bio-Titan's first ability can't reduce its cost below {G}{G}. You can remove any number of counters, even if they won't reduce its cost any further.")
        ruling("2022-10-07", "Once a creature with power 3 or greater has blocked this creature, changing the power of the blocking creature won't cause this creature to become unblocked.")
    }
}
