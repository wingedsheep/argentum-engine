package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kiln Walker
 * {3}
 * Artifact Creature — Phyrexian Construct
 * 0/3
 * Whenever this creature attacks, it gets +3/+0 until end of turn.
 */
val KilnWalker = card("Kiln Walker") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 0
    toughness = 3
    oracleText = "Whenever this creature attacks, it gets +3/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91678632-ebe6-41b6-9250-cd3ffd63663b.jpg?1783941293"
    }
}
