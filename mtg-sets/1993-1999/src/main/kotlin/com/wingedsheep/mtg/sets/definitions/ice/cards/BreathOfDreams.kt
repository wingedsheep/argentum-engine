package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.cumulativeUpkeepAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BreathOfDreams = card("Breath of Dreams") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Green creatures have \"Cumulative upkeep {1}.\""

    cumulativeUpkeep(ManaCost.parse("{U}"))

    val green = GroupFilter(GameObjectFilter.Creature.withColor(Color.GREEN))
    staticAbility {
        ability = GrantKeyword(Keyword.CUMULATIVE_UPKEEP, green)
    }

    staticAbility {
        ability = GrantTriggeredAbility(cumulativeUpkeepAbility(ManaCost.parse("{1}")), green)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Phil Foglio"
        flavorText = "\"Get up, blast you! They're attacking! Why are you all so slow?\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e40c9657-fab4-489d-8eb0-960ba2605add.jpg?1783947517"
        ruling("2013-04-15", "If a permanent has multiple instances of cumulative upkeep, each triggers separately. However, the age counters are not connected to any particular ability; each cumulative upkeep ability will count the total number of age counters on the permanent at the time that ability resolves.")
    }
}
