package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GenestealerLocus = card("Genestealer Locus") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Tyranid Human"
    power = 3
    toughness = 3
    oracleText = "Neurotraumal Rod — Whenever a creature attacks you, it gets -1/-0 until end of turn.\n" +
        "Whenever a creature attacks one of your opponents, it gets +0/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)).attacks()
        effect = Effects.ModifyStats(-1, 0, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingAnOpponent()).attacks()
        effect = Effects.ModifyStats(0, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Diego Gisbert"
        flavorText = "Harrowing visions, paralyzing pain, and terrifying brain spasms await those who challenge the cult."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cdc3172-6df0-48a8-85d6-c4b727202f83.jpg?1783920939"
    }
}
