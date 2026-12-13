package com.wingedsheep.mtg.sets.definitions.lgn.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Toxin Sliver
 * {3}{B}
 * Creature — Sliver
 * 3/3
 * Whenever a Sliver deals combat damage to a creature, destroy that creature. It can't be regenerated.
 */
val ToxinSliver = card("Toxin Sliver") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "Whenever a Sliver deals combat damage to a creature, destroy that creature. It can't be regenerated."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Sliver")).dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.CantBeRegenerated(EffectTarget.DamageRecipient) then
            Effects.Move(EffectTarget.DamageRecipient, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Lars Grant-West"
        flavorText = "It doesn't need to use its venom—it just needs you to know it can."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c04ab6b6-27ee-4c93-a87c-cbc3743f4faf.jpg?1562933654"
    }
}
