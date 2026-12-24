package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DirtcowlWurm = card("Dirtcowl Wurm") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 3
    toughness = 4
    oracleText = "Whenever an opponent plays a land, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.anOpponent.playsLand()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "221"
        artist = "Dan Frazier"
        flavorText = "Few of Rath's rivers follow a steady course, so many new channels are carved for them."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9e2df7d-5d72-4a32-a453-6d8611f0d63c.jpg?1783946619"
        ruling("2004-10-04", "A spell or ability that tells a player to “put a land onto the battlefield” does not count as playing a land.")
    }
}
