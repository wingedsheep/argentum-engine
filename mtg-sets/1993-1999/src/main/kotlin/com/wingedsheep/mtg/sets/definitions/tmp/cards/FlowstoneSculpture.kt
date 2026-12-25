package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlowstoneSculpture = card("Flowstone Sculpture") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Shapeshifter"
    power = 4
    toughness = 4
    oracleText = "{2}, Discard a card: Put a +1/+1 counter on this creature or this creature gains flying, first " +
        "strike, or trample. (This effect lasts indefinitely.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Discard())
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self), "Add a +1/+1 counter"),
                Mode.noTarget(Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self, Duration.Permanent), "Gain flying"),
                Mode.noTarget(Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self, Duration.Permanent), "Gain first strike"),
                Mode.noTarget(Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self, Duration.Permanent), "Gain trample")
            ),
            countsAsModalSpell = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Hannibal King"
        flavorText = "The sculptor, weary of his work, created art that would finish itself."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f89f599-b063-4568-b7b9-08b96d04bde1.jpg?1783946605"
    }
}
