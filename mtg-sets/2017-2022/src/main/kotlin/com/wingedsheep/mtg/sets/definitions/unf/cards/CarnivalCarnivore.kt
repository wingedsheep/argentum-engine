package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CarnivalCarnivore = card("Carnival Carnivore") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Alien Crab Horror"
    power = 4
    toughness = 6
    oracleText = "Deathtouch\n" +
        "When Carnival Carnivore enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Carl Critchlow"
        flavorText = "Somehow only the third-most dangerous ride in the park."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59e6ce64-0907-4db2-a0b6-4f79ba76616b.jpg?1783920586"
    }
}
