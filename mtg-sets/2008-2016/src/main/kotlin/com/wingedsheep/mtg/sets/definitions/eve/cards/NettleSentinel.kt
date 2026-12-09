package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nettle Sentinel
 * {G}
 * Creature — Elf Warrior
 * 2/2
 * This creature doesn't untap during your untap step.
 * Whenever you cast a green spell, you may untap this creature.
 *
 * The untap-step restriction is the narrow [AbilityFlag.DOESNT_UNTAP], so the cast trigger's untap
 * effect still works.
 */
val NettleSentinel = card("Nettle Sentinel") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 2
    toughness = 2
    oracleText = "This creature doesn't untap during your untap step.\n" +
        "Whenever you cast a green spell, you may untap this creature."

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Kev Walker"
        flavorText = "Though Shadowmoor's monster-haunted wilds beckon, she never leaves her post."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9f21681-fd36-4106-8395-3153599a08a6.jpg"
    }
}
