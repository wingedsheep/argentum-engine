package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LunarAvenger = card("Lunar Avenger") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 2
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "Remove a +1/+1 counter from this creature: This creature gains your choice of flying, first " +
        "strike, or haste until end of turn."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        // The choice is made at resolution, after opponents can respond.
        effect = Effects.Pipeline {
            run(Effects.Modal(
                modes = listOf(Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.HASTE).map {
                    Mode.noTarget(Effects.GrantKeyword(it, EffectTarget.Self))
                },
                countsAsModalSpell = false
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f2348e5-6bf9-4a7e-91a4-ba93bb108897.jpg?1783944378"
        ruling("2004-12-01", "You choose whether Lunar Avenger gains flying, first strike, or haste when the activated ability resolves.")
    }
}
