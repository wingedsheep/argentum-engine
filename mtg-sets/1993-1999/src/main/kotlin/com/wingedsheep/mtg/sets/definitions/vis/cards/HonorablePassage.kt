package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HonorablePassage = card("Honorable Passage") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "The next time a source of your choice would deal damage to any target this turn, prevent that " +
        "damage. If damage from a red source is prevented this way, Honorable Passage deals that much " +
        "damage to the source's controller."

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.PreventDamage(
            target = recipient,
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true,
            onPrevented = Effects.If(
                Conditions.EntityMatches(EffectTarget.DamageSource, GameObjectFilter.Any.withColor(Color.RED)),
                Effects.DealDamage(DynamicAmounts.preventedDamage(), EffectTarget.ControllerOfDamageSource)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/6559d301-98bd-40a9-abf4-1079d7283214.jpg?1783947007"
    }
}
