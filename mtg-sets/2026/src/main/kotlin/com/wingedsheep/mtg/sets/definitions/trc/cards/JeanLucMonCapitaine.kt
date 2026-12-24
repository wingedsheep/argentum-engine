package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JeanLucMonCapitaine = card("Jean-Luc, Mon Capitaine") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Officer"
    power = 5
    toughness = 3
    oracleText = "Flying\n" +
        "Federation — Faeries you control enter with an additional +1/+1 counter on them for each creature " +
        "type among non-Borg creatures you already control."

    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.creatureTypesAmong(GameObjectFilter.Creature.notSubtype(Subtype("Borg"))),
            otherOnly = true,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Permanent.youControl().withSubtype("Faerie"),
                to = Zone.BATTLEFIELD
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "190"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8ce0f9a-a6d9-497d-bdca-2cf57f08a84c.jpg?1793187685"
        ruling("2026-10-07", "If a Faerie you control enters at the same time as other non-Borg creatures you control, those non-Borg creatures are not considered when counting how many creature types you control among non-Borg creatures you control.")
        ruling("2026-10-07", "Don't consider Borg creatures at all when counting creature types for federation abilities, even if they have additional creature types. However, a Borg having another creature type doesn't mean that type can't be counted, as long as a non-Borg also has it. For example, if you control a Borg Noble and a Human Noble, the number of creature types among non-Borg creatures you control is two (Human and Noble).")
        ruling("2026-10-07", "If Jean-Luc will be a Faerie on the battlefield (Q, you scamp), his last ability won't apply to himself.")
    }
}
