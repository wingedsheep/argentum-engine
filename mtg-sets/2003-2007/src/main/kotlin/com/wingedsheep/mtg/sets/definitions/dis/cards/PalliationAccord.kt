package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PalliationAccord = card("Palliation Accord") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature an opponent controls becomes tapped, put a palliation counter on this " +
        "enchantment.\n" +
        "Remove a palliation counter from this enchantment: Prevent the next 1 damage that would be dealt to " +
        "you this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).becomesTapped()
        effect = Effects.AddCounters(CounterType.PALLIATION, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PALLIATION)
        effect = Effects.PreventNextDamage(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "William Simpson"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cda10c3b-ee16-4de5-9e54-d0187cd5cc80.jpg?1783943398"
    }
}
