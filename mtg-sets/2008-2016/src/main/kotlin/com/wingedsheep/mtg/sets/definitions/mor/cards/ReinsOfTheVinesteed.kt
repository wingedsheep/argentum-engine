package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Reins of the Vinesteed — Morningtide #134
 * {3}{G} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+2.
 * When enchanted creature dies, you may return this card from your graveyard to the battlefield
 * attached to a creature that shares a creature type with that creature.
 *
 * The host is chosen, not targeted (hexproof/shroud don't stop it), among creatures sharing a type
 * with the dead creature as it last existed on the battlefield and that the Aura can legally
 * enchant. With no such creature the card stays in the graveyard; if it already left the graveyard,
 * nothing happens.
 */
val ReinsOfTheVinesteed = card("Reins of the Vinesteed") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2.\n" +
        "When enchanted creature dies, you may return this card from your graveyard to the battlefield " +
        "attached to a creature that shares a creature type with that creature."
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.If(
            Conditions.SourceInZone(Zone.GRAVEYARD),
            Effects.May(
                Effects.PutOntoBattlefieldAttachedToChosen(
                    target = EffectTarget.Self,
                    hostFilter = GameObjectFilter.Creature.sharingCreatureTypeWith(EffectTarget.TriggeringEntity),
                ),
                prompt = "Return Reins of the Vinesteed attached to a creature that shares a creature type?",
            )
        )
        description = "When enchanted creature dies, you may return this card from your graveyard to the " +
            "battlefield attached to a creature that shares a creature type with that creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/407a0ef5-a63e-4013-b3d9-b42f2c42c7a4.jpg?1783942777"
    }
}
