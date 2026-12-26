package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Charisma = card("Charisma") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature deals damage to a creature, gain control of the other creature for as " +
        "long as this Aura remains on the battlefield."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.AnyCreature)
        effect = Effects.If(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Permanent.otherThan(EffectTarget.DamageSource)),
            then = Effects.GainControl(EffectTarget.TriggeringEntity, Duration.WhileSourceOnBattlefield("Charisma"))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Terese Nielsen"
        flavorText = "It was Gerrard's nature to lead and the Mercadians' to follow."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63565b03-28e9-4534-b085-d5803e2623bb.jpg?1783945969"
    }
}
