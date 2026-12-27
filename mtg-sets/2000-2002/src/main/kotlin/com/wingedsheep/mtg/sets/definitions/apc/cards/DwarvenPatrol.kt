package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenPatrol = card("Dwarven Patrol") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 4
    toughness = 2
    oracleText = "This creature doesn't untap during your untap step.\n" +
        "Whenever you cast a nonred spell, untap this creature."

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.notColor(Color.RED))
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Greg Hildebrandt"
        flavorText = "Dwarves never worry about who watches their backs."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03c08df5-f5e7-4498-ac80-25ccbe304b26.jpg?1783945345"
        ruling("2004-10-04", "Remember that lands are not spells.")
    }
}
