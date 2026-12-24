package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmeraldCollector = card("Emerald Collector") {
    manaCost = "{1}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Human Pirate"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a player, draw a card.\n" +
        "When you draw your third card in a turn, conjure a card named Mox Emerald into your hand. This " +
        "ability triggers only once.\n" +
        "{2}{G}: This creature has base power and toughness 4/4 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(3)
        triggersOnce = true
        effect = Effects.Conjure("Mox Emerald")
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.SetBasePowerAndToughness(4, 4, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Andreas Zafiratos"
        flavorText = "\"Innovation tames the primeval.\"\n—Amulet inscription"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c7026a6-7f00-42f1-89b5-1005c0a34528.jpg?1793878040"
    }
}
