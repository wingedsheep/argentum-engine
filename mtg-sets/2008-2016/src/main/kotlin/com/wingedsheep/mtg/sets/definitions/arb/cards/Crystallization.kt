package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Crystallization — Alara Reborn #144 (canonical printing)
 * {G/U}{W} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature can't attack or block.
 * When enchanted creature becomes the target of a spell or ability, exile that creature.
 *
 * Ice Cage's attack/block lock plus Fractured Loyalty's becomes-target trigger. The exile reads
 * `TriggeringEntity` (the targeted creature), so it still exiles that creature even if the Aura has
 * left the battlefield or moved by the time the trigger resolves (ruling).
 */
val Crystallization = card("Crystallization") {
    manaCost = "{G/U}{W}"
    colorIdentity = "GUW"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block.\n" +
        "When enchanted creature becomes the target of a spell or ability, exile that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attachedToBySource()).becomesTarget()
        effect = Effects.Exile(EffectTarget.TriggeringEntity)
        description = "When enchanted creature becomes the target of a spell or ability, exile that creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd0e9e1b-bd37-43a7-abd3-4582315a268d.jpg?1783942408"
        ruling(
            "2009-05-01",
            "When the enchanted creature becomes the target of a spell or ability, Crystallization's " +
                "last ability will trigger. When that ability resolves, that creature will be exiled, even " +
                "if Crystallization has left the battlefield or is enchanting a different creature by that " +
                "time. If Crystallization is still enchanting the same creature, Crystallization will then " +
                "be put into its owner's graveyard as a state-based action."
        )
    }
}
