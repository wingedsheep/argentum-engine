package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParkBleater = card("Park Bleater") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Goat Employee"
    power = 2
    toughness = 2
    oracleText = "Whenever another creature you own enters, you get {TK}.\n" +
        "{W}, {T}: You may put a sticker on a creature you own that entered this turn."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.ownedByYou()).enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        effect = Effects.PutSticker(filter = GameObjectFilter.Creature.enteredThisTurn())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "April Prime"
        flavorText = "Once he stopped eating tickets, Bixby was a model employee."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/711784fe-e36b-44ac-bbcc-c29921e231f3.jpg?1783920610"
    }
}
