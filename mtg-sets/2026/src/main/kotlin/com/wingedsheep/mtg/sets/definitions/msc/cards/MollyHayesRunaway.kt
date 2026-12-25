package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MollyHayesRunaway = card("Molly Hayes, Runaway") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 3
    toughness = 3
    oracleText = "Power-up — {5}{R}: Put two +1/+1 counters on Molly Hayes. Exile the top card of your library. " +
        "Until the end of your next turn, you may play that card. (Activate each power-up ability only " +
        "once. Reduce the cost by her mana cost if she entered this turn.)"

    activatedAbility {
        cost = Costs.Mana("{5}{R}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "698"
        artist = "Aleksi Briclot"
        flavorText = "\"I *can too* help! Don't leave me in the Leapfrog!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0251b8f-e848-47ad-a22c-9594e08f0f5c.jpg?1783903047"
    }
}
