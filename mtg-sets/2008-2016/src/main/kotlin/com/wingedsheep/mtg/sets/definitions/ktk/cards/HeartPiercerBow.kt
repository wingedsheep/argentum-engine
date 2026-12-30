package com.wingedsheep.mtg.sets.definitions.ktk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Heart-Piercer Bow
 * {2}
 * Artifact — Equipment
 * Whenever equipped creature attacks, Heart-Piercer Bow deals 1 damage to
 * target creature defending player controls.
 * Equip {1}
 *
 * Note: The damage source is the Equipment itself, not the equipped creature.
 */
val HeartPiercerBow = card("Heart-Piercer Bow") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, Heart-Piercer Bow deals 1 damage to target creature defending player controls.\nEquip {1}"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        val creature = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.DealDamage(
            amount = 1,
            target = creature,
            damageSource = EffectTarget.Self
        )
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "221"
        artist = "Franz Vohwinkel"
        flavorText = "\"Designed by an ancient artificer, the finest Mardu bows are carved from dragon bone and strung with the wind itself.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48168005-65cc-43dc-9d45-17ea5dd4848f.jpg?1562786011"
    }
}
