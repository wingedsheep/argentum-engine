package com.wingedsheep.mtg.sets.definitions.dgm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Sinister Possession — Dragon's Maze #29
 * {B} · Enchantment — Aura
 *
 * Enchant creature
 * Whenever enchanted creature attacks or blocks, its controller loses 2 life.
 *
 * The trigger stays on the Aura (the Luminous Wake shape): the creature gains no ability. The life
 * loss goes to the creature's controller ([EffectTarget.ControllerOfTriggeringEntity]), not the Aura's.
 * A creature that blocks several attackers at once still triggers it only once.
 */
val SinisterPossession = card("Sinister Possession") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature attacks or blocks, its controller loses 2 life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever enchanted creature attacks or blocks, its controller loses 2 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Anthony Palumbo"
        flavorText = "\"You caught something on a cold night's stroll? No, I'd say something caught you.\"\n" +
            "—Mezim Magrah, civic healer"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f54c15b-fec0-49a6-8a49-d1af4eeee40e.jpg?1783940039"
    }
}
