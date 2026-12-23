package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SibilantSpirit = card("Sibilant Spirit") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 5
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever this creature attacks, defending player may draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val defender = EffectTarget.PlayerRef(Player.DefendingPlayer)
        effect = Effects.May(Effects.DrawCards(1, defender), decisionMaker = defender)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Ron Spencer"
        flavorText = "\"Relax. I'm sure it's just a snake hissing.\"\n—Avram Garrisson, Leader of the Knights of Stromgald"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47364ad2-5ce9-4b19-a9d2-f6a33188b882.jpg?1783947509"
        ruling("2004-10-04", "Your opponent does not have to draw a card if they don’t want to.")
    }
}
