package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val ConsumeStrength = card("Consume Strength") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+2 until end of turn. Another target creature gets -2/-2 until end of turn."

    spell {
        val growing = target(TargetFilter.Creature)
        val shrinking = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.ModifyStats(2, 2, growing) then Effects.ModifyStats(-2, -2, shrinking)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Adam Rex"
        flavorText = "As Multani's troops invaded Urborg, the decay of the swamp became a feast for the living."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f005fc90-7e81-4bd4-a479-438337110979.jpg?1783945337"
    }
}
