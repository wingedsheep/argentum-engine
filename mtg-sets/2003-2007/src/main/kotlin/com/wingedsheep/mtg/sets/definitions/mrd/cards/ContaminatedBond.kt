package com.wingedsheep.mtg.sets.definitions.mrd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Contaminated Bond — Mirrodin #61
 * {1}{B} · Enchantment — Aura
 *
 * Enchant creature
 * Whenever enchanted creature attacks or blocks, its controller loses 3 life.
 *
 * A punisher Aura: it goes on a creature you *don't* control and taxes its owner for using it.
 * That makes the controller distinction load-bearing rather than incidental — the life loss must
 * hit the creature's controller, never the Aura's.
 *
 * The trigger stays on the Aura (the Luminous Wake shape): the creature gains no ability. The life
 * loss goes to the creature's controller ([EffectTarget.ControllerOfTriggeringEntity]), not the Aura's.
 * A creature that blocks several attackers at once still triggers it only once.
 */
val ContaminatedBond = card("Contaminated Bond") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature attacks or blocks, its controller loses 3 life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.LoseLife(3, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever enchanted creature attacks or blocks, its controller loses 3 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Thomas M. Baxa"
        flavorText = "This leash disciplines the master."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1a64356-3064-47a2-80be-5e2f56c85556.jpg?1783944549"
    }
}
