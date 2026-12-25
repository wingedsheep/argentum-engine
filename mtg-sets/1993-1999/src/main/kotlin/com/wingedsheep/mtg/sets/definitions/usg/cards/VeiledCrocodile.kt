package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VeiledCrocodile = card("Veiled Crocodile") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When a player has no cards in hand, if this permanent is an enchantment, it becomes a 4/4 " +
        "Crocodile creature."

    stateTriggeredAbility {
        condition = Conditions.All(
            Conditions.SourceMatches(GameObjectFilter.Enchantment),
            Conditions.Any(
                Conditions.CardsInHandAtMost(0),
                Conditions.OpponentCardsInHandAtMost(0)
            )
        )
        effect = Effects.BecomeCreature(
            power = 4, toughness = 4,
            creatureTypes = setOf("Crocodile"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Paolo Parente"
        flavorText = "Some roads are paved with bad intentions."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9be15ae1-5262-40ba-937c-217a33d131da.jpg?1783946352"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "It can trigger even if a player's hand is empty momentarily during the middle of the resolution of a spell or ability.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
    }
}
