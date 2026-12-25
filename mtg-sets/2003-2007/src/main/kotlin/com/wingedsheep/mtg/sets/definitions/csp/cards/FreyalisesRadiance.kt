package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FreyalisesRadiance = card("Freyalise's Radiance") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Snow permanents don't untap during their controllers' untap steps."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter(GameObjectFilter.Permanent.snow()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bafb0b4-9f01-4c67-add4-a0ffe0a3a691.jpg?1783943331"
    }
}
