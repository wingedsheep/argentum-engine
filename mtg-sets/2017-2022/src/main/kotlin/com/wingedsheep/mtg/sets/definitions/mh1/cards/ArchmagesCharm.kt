package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArchmagesCharm = card("Archmage's Charm") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Counter target spell.\n" +
        "• Target player draws two cards.\n" +
        "• Gain control of target nonland permanent with mana value 1 or less."

    spell {
        modal {
            mode("Counter target spell") {
                target(TargetFilter.SpellOnStack)
                effect = Effects.CounterSpell()
            }
            mode("Target player draws two cards") {
                val player = target(Targets.Player)
                effect = Effects.DrawCards(2, player)
            }
            mode("Gain control of target nonland permanent with mana value 1 or less") {
                val permanent = target(TargetFilter.NonlandPermanent.manaValueAtMost(1))
                effect = Effects.GainControl(permanent)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Alayna Danner"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57b852b6-4388-4a41-a5c0-bba37a5c1451.jpg?1783933150"
        ruling("2019-06-14", "If a creature on the battlefield has {X} in its mana cost, X is considered to be 0.")
        ruling("2024-04-12", "The mana value of a token that isn't a copy of another object is 0. A token that is a copy of another object has the same mana cost as that object.")
    }
}
