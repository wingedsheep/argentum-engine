package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GeneralsRegalia = card("General's Regalia") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}: The next time a source of your choice would deal damage to you this turn, that damage is " +
        "dealt to target creature you control instead."

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectDamageFromChosenSource(protectedTarget = EffectTarget.Controller, redirectTo = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "295"
        artist = "David Monette"
        flavorText = "A uniform fit for a goblin."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb99d982-8ab1-4d6a-ba24-58ac23a9b9e7.jpg?1783945914"
    }
}
