package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.references.Player

val Moderation = card("Moderation") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Enchantment"
    oracleText = "You can't cast more than one spell each turn.\n" +
        "Whenever you cast a spell, draw a card."

    staticAbility {
        ability = RestrictSpellsCastPerTurn(maxPerTurn = 1, affected = Player.You)
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "206"
        artist = "Randy Vargas"
        flavorText = "\"Good things come to those who are judicious in their appetites.\"\n—*The Book of Bruna*"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c41b3d7a-f8e1-46b8-a689-6125dcd9cb17.jpg?1783926813"
        ruling("2021-06-18", "Moderation's triggered ability works only while it's on the battlefield, so it doesn't let you draw a card when you cast it.")
        ruling("2021-06-18", "If an effect says you can't cast spells, and another effect instructs you to cast a spell, such as that of the ability that triggers when you remove the last time counter from a card with suspend, you won't be able to cast that spell.")
        ruling("2021-06-18", "If you cast Moderation, you've already cast at least one spell that turn (Moderation itself) so you won't be able to cast any more spells until the next turn. If Moderation comes under your control on a turn you haven't cast any spells, you'll be able to cast one spell that turn.")
    }
}
