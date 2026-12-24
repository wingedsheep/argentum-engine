package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TolabowLochRascal = card("Tolabow, Loch Rascal") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Otter"
    power = 3
    toughness = 2
    oracleText = "Rulebreaker — If Tolabow, Loch Rascal is your commander, the color identity of instant and " +
        "sorcery cards in your deck can include one color of your choice not in your commander's color " +
        "identity, and your deck can have any basic land cards.\n" +
        "Whenever you cast an instant or sorcery spell, create a 1/1 blue and red Otter creature token " +
        "with prowess. (Whenever you cast a noncreature spell, it gets +1/+1 until end of turn.)"

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.BasicLand, additionalInstantSorceryColors = 1)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Otter"),
            colors = setOf(Color.BLUE, Color.RED),
            keywords = setOf(Keyword.PROWESS),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f42c02c2-e3d8-4690-8a93-7c7a4c96bdd6.jpg?1792739799"
    }
}
