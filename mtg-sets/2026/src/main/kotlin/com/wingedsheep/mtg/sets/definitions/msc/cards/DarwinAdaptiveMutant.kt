package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.evolve
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DarwinAdaptiveMutant = card("Darwin, Adaptive Mutant") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 2
    toughness = 1
    oracleText = "Evolve (Whenever a creature you control enters, if that creature has greater power or toughness " +
        "than this creature, put a +1/+1 counter on this creature.)\n" +
        "Remove two +1/+1 counters from Darwin: He gains indestructible until end of turn. (Damage and " +
        "effects that say \"destroy\" don't destroy him.)"

    evolve()

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 2)
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "718"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95ccd8dd-9759-49d7-9380-3811912ce4d6.jpg?1783903040"
    }
}
