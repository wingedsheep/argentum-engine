package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Mercenaries = card("Mercenaries") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Mercenary"
    power = 3
    toughness = 3
    oracleText = "{3}: The next time this creature would deal damage to you this turn, prevent that damage. Any " +
        "player may activate this ability."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.PreventDamage(
            target = EffectTarget.Controller,
            sources = PreventionSourceFilter.Specific(EffectTarget.Self),
            nextInstanceOnly = true
        )
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Cornelius Brudi"
        flavorText = "\"Blasted amateurs! Doesn't the queen think we can fight well enough on our own?\"\n—Avram Garrisson, Leader of the Knights of Stromgald"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b28762d-1ab7-460e-b433-27f5fa858959.jpg?1783947522"
    }
}
