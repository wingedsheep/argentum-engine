package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Leering Emblem
 * {2}
 * Artifact — Equipment
 * Whenever you cast a spell, equipped creature gets +2/+2 until end of turn.
 * Equip {2}
 *
 * [EffectTarget.EnchantedCreature] reads the Emblem's attachment at resolution, so the bonus lands on
 * whatever creature it equips then (and does nothing if it's unattached).
 */
val LeeringEmblem = card("Leering Emblem") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever you cast a spell, equipped creature gets +2/+2 until end of turn.\nEquip {2}"

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.ModifyStats(2, 2, EffectTarget.EnchantedCreature)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "Ron Brown"
        flavorText = "The banner was not a symbol of victory, but a herald of the carnage to come."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d81bcabd-7bbe-463c-a35a-992c12c4e4bf.jpg"
    }
}
