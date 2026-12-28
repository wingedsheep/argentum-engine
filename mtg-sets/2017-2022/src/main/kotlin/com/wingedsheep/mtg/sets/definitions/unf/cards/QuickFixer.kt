package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val QuickFixer = card("Quick Fixer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Azra Employee"
    power = 2
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever this creature deals combat damage to a player, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Francis Tneh"
        flavorText = "Myra doesn't believe in stopping rides for minor inconveniences like \"they need to be repaired.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a78c8da1-7220-4fbf-b672-547af59d2490.jpg?1783920579"
    }
}
