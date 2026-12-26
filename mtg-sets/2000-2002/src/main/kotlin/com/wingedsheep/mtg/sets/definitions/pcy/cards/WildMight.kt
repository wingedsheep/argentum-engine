package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WildMight = card("Wild Might") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 until end of turn. That creature gets an additional +4/+4 until end of " +
        "turn unless any player pays {2}."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, t) then
            Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{2}"), Effects.ModifyStats(4, 4, t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Carl Critchlow"
        flavorText = "The hunted can become the fiercest hunters."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a8c0be2-ba90-4e7a-b1a6-c68be550e33d.jpg?1783945769"
        ruling("2004-10-04", "Each player gets the option to pay when the spell resolves.")
    }
}
