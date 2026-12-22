package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpittingDrake = card("Spitting Drake") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{R}: This creature gets +1/+0 until end of turn. Activate only once each turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{R}: This creature gets +1/+0 until end of turn. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Geofrey Darrow & I. Rabarot"
        flavorText = "It prefers its meals cooked."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9f6ef97-587f-4f7b-98a2-e3cc8b39df8b.jpg?1783946985"
    }
}
