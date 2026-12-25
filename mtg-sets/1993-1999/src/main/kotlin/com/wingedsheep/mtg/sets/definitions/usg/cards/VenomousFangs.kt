package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VenomousFangs = card("Venomous Fangs") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature deals damage to a creature, destroy the other creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.AnyCreature)
        // "The other creature": a creature that deals damage to itself destroys nothing.
        effect = Effects.If(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Creature.otherThan(EffectTarget.DamageSource)),
            then = Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "280"
        artist = "Lawrence Snelly"
        flavorText = "All the pain of the shattered forest contained in a single drop."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5ae1348-c063-4ec8-9d8c-3d19a6421800.jpg?1783946309"
        ruling("2004-10-04", "If the damaged creature takes both lethal damage and is destroyed by this effect, you have to regenerate the creature twice to keep it alive.")
    }
}
