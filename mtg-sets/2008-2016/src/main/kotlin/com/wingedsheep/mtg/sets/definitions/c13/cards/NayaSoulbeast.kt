package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NayaSoulbeast = card("Naya Soulbeast") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 0
    toughness = 0
    oracleText = "When you cast this spell, each player reveals the top card of their library. This creature enters " +
        "with X +1/+1 counters on it, where X is the total mana value of all cards revealed this way.\n" +
        "Trample"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val revealed = collectFrom(Player.ActivePlayerFirst) { gather(CardSource.TopOfLibrary(1)) }
            reveal(revealed)
            run(
                Effects.If(
                    Conditions.SourceInZone(Zone.STACK),
                    Effects.AddDynamicCounters(
                        CounterType.PLUS_ONE_PLUS_ONE,
                        DynamicAmounts.manaValueSumOf(revealed),
                        EffectTarget.TriggeringEntity,
                    )
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0e4b468-096b-4f80-9e78-022fe24a7e45.jpg?1783939659"
        ruling("2013-10-17", "Naya Soulbeast's last ability triggers while Naya Soulbeast is on the stack. After that ability resolves, players will be able to cast spells and activate abilities knowing how many counters Naya Soulbeast will enter the battlefield with if it resolves.")
    }
}
