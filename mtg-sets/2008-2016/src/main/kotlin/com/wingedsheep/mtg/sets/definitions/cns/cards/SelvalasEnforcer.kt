package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SelvalasEnforcer = card("Selvala's Enforcer") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 2
    toughness = 2
    oracleText = "Parley — When this creature enters, each player reveals the top card of their library. For each nonland card revealed this way, put a +1/+1 counter on this creature. Then each player draws a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.Each) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val nonlands = filter(cards, GameObjectFilter.Nonland)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, nonlands.count, EffectTarget.Self))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/000ba9c3-cd88-47c1-966a-00466569a9bf.jpg?1783939372"
        ruling("2014-05-29", "If Selvala’s Enforcer leaves the battlefield before its ability resolves, the top card of each library will still be revealed and drawn, although no +1/+1 counters will be placed.")
        ruling("2014-05-29", "Except in some very rare cases, the card each player draws will be the card revealed from the top of their library.")
    }
}
