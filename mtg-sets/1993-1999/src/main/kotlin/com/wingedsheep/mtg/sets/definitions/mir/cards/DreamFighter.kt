package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DreamFighter = card("Dream Fighter") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, this creature and that creature " +
        "phase out. (While they're phased out, they're treated as though they don't exist. Each one phases " +
        "in before its controller untaps during their next untap step.)"

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(oncePerCombat = false)
        effect = Effects.PhaseOut() then Effects.PhaseOut(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Drew Tucker"
        flavorText = "Not only the sleeping should fear dreams."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aec06bc9-553c-4e01-8b43-a4eeaa511b4d.jpg?1783947110"
        ruling("2004-10-04", "Dream Fighter affects all creatures that end up blocking it, including ones that are members of bands.")
        ruling("2004-10-04", "If Dream Fighter is assigned to block a creature with Flanking, the Flanking ability and the Dream Fighter ability both trigger. The active player’s Flanking effect is put on the stack first and resolves after the Dream Fighter’s phasing out effect happen, so the Flanking does nothing.")
    }
}
