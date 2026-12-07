package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Soul Bleed
 * {2}{B}
 * Enchantment — Aura
 * Enchant creature
 * At the beginning of the upkeep of enchanted creature's controller, that player loses 1 life.
 */
val SoulBleed = card("Soul Bleed") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player loses 1 life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Whether the end comes swift or slow, it always comes too soon."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54800a5a-33fe-4291-a7b4-a1eb256dfa8f.jpg"
    }
}
