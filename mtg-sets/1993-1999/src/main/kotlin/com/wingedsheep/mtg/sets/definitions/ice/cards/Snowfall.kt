package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val Snowfall = card("Snowfall") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Whenever an Island is tapped for mana, its controller may add an additional {U}. If that Island " +
        "is snow, its controller may add an additional {U}{U} instead. Spend this mana only to pay " +
        "cumulative upkeep costs."

    cumulativeUpkeep(ManaCost.parse("{U}"))

    val island = GameObjectFilter.Land.withSubtype(Subtype.ISLAND)
    for ((filter, maximum) in listOf(island.nonsnow() to 1, island.snow() to 2)) {
        staticAbility {
            ability = AdditionalManaOnSourceTap(
                sourceFilter = filter,
                color = Color.BLUE,
                amount = DynamicAmounts.fixed(maximum),
                optional = true,
                restriction = ManaRestriction.CumulativeUpkeepOnly,
                recipient = BonusManaRecipient.PERMANENT_CONTROLLER,
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Phil Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/788ed793-3993-4a63-b9f9-9ac3947c3108.jpg?1783947509"
        ruling("2008-08-01", "This mana is in addition to any mana the Island itself produces, and is blue regardless of what type of mana the Island produces.")
    }
}
