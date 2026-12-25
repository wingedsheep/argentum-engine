package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Doorman = card("Doorman") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 2
    toughness = 3
    oracleText = "{T}: Until end of turn, target creature can't be blocked by creatures with power 2 or less and/or " +
        "Walls."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantStaticAbility(
            CantBeBlockedBy(blockerFilter = GameObjectFilter.Creature.powerAtMost(2) or GameObjectFilter.Creature.withSubtype("Wall")),
            t,
            gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "720"
        artist = "Aniekan Udofia"
        flavorText = "\"No door? No problem!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e569b77e-e65b-4187-a971-41e4bfb526de.jpg?1783903040"
    }
}
