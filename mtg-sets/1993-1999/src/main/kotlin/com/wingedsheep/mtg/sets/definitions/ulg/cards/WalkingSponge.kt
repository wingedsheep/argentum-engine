package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WalkingSponge = card("Walking Sponge") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sponge"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature loses your choice of flying, first strike, or trample until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Flying", Effects.RemoveKeyword(Keyword.FLYING, t)),
            EffectChoice("First strike", Effects.RemoveKeyword(Keyword.FIRST_STRIKE, t)),
            EffectChoice("Trample", Effects.RemoveKeyword(Keyword.TRAMPLE, t))
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Ron Spencer"
        flavorText = "Not only does it catch fish, it cleans them too."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b125d1e7-5d9b-4997-88b0-71bdfc19c6f2.jpg?1783946243"
        ruling("2004-10-04", "The target loses just one of the listed abilities.")
    }
}
