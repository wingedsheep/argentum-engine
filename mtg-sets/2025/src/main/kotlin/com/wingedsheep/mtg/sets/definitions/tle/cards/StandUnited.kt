package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StandUnited = card("Stand United") {
    manaCost = "{1}{G/W}"
    colorIdentity = "WG"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+2 until end of turn. If it's an Ally, scry 2. (Look at the top two cards " +
        "of your library, then put any number of them on the bottom and the rest on top in any order.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t) then
            Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Creature.withSubtype("Ally"), t), Effects.Scry(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Robin Har"
        flavorText = "\"It's not about strength. Our technique is about using your opponent's force against them.\"\n—Suki"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def589e7-f84a-4a13-a65a-130a687bc124.jpg?1783904810"
    }
}
