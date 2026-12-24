package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val InvasionPlans = card("Invasion Plans") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "All creatures block each combat if able.\n" +
        "The attacking player chooses how each creature blocks each combat."

    flags(AbilityFlag.ATTACKER_CHOOSES_BLOCKERS)

    staticAbility {
        ability = MustBlock(GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Pete Venters"
        flavorText = "Gerrard studied the globe as Mirri kept watch. Suddenly, his eyes widened. \"This is Dominaria!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f52c2f83-9535-4ee5-9964-5cc01e617981.jpg?1783946555"
    }
}
