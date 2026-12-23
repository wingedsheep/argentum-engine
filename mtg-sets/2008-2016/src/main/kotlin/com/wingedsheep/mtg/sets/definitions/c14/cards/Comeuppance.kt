package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Comeuppance = card("Comeuppance") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt to you and planeswalkers you control this turn by sources " +
        "you don't control. If damage from a creature source is prevented this way, Comeuppance deals that " +
        "much damage to that creature. If damage from a noncreature source is prevented this way, " +
        "Comeuppance deals that much damage to the source's controller."

    spell {
        // Separate, disjoint source filters decide who is hit from the source's damage-time characteristics.
        fun retaliate(sources: GameObjectFilter, recipient: EffectTarget) = Effects.PreventDamage(
            sources = PreventionSourceFilter.Matching(sources.youDontControl()),
            toGroup = GameObjectFilter.Planeswalker.youControl(),
            alsoToYou = true,
            onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), recipient),
        )
        effect = retaliate(GameObjectFilter.Creature, EffectTarget.DamageSource) then
            retaliate(GameObjectFilter.Any.notCreature(), EffectTarget.ControllerOfDamageSource)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Marco Nelor"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92d59c06-41f7-4009-9157-70ba90cc978b.jpg?1783938874"
        ruling("2014-11-07", "Comeuppance's effect is not a redirection effect. If it prevents damage, Comeuppance (not the original source) deals damage to the permanent or player as part of that prevention effect. Comeuppance is the source of the new damage, so the characteristics of the original source (such as its color, or whether it had lifelink or deathtouch) don't affect the new damage. The new damage is not combat damage, even if the prevented damage was.")
    }
}
