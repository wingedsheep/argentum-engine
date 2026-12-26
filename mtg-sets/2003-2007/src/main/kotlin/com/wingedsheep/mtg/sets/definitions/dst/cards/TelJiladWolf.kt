package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TelJiladWolf = card("Tel-Jilad Wolf") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wolf"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked by an artifact creature, this creature gets +3/+3 until " +
        "end of turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.ArtifactCreature)
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Paolo Parente"
        flavorText = "Thanks to the wolves, Tel-Jilad is the one area of Mirrodin the myr don't see often."
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac40a1c6-88df-4f01-aa59-4ef3c6b57e75.jpg?1783944433"
    }
}
