package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShieldMate = card("Shield Mate") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target creature gets +0/+4 until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(0, 4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Randy Elliott"
        flavorText = "They bear weightier burdens than the shields they carry."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b49261bb-66b5-4226-9001-02d045fbcbce.jpg?1783946530"
    }
}
