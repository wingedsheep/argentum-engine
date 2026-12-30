package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AloySaviorOfMeridian = card("Aloy, Savior of Meridian") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 5
    oracleText = "Vigilance, reach\n" +
        "In You, All Things Are Possible — Whenever one or more artifact creatures you control attack, discover X, where X is the greatest power among them. (Exile cards from the top of your library until you exile a nonland card with that mana value or less. Cast it without paying its mana cost or put it into your hand. Put the rest on the bottom in a random order.)"

    keywords(Keyword.VIGILANCE, Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.ArtifactCreature)
        effect = Effects.Discover(DynamicAmounts.triggeringAttackersGreatestPower())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2221"
        artist = "Crystal Fae"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90dee895-037c-45f9-ac4f-b2277da85459.jpg?1783905125"
    }
}
