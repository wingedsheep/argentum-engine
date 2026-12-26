package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Insubordination = card("Insubordination") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the end step of enchanted creature's controller, this Aura deals 2 damage to " +
        "that player unless that creature attacked this turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.END)
        effect = Effects.If(
            Conditions.Not(Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.attackedThisTurn())),
            then = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Andrew Goldhawk"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2544c9d-adc2-4d67-8850-9af38e73ea1e.jpg?1783945950"
    }
}
