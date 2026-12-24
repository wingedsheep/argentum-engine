package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DarienKingOfKjeldor = card("Darien, King of Kjeldor") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever you're dealt damage, you may create that many 1/1 white Soldier creature tokens."

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage()
        optional = true
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.triggerDamageAmount(),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/a/5/a58c2fc3-c07f-4f06-a9d5-1d0fe3dbde1f.jpg?1789737284"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Michael Phillippi"
        flavorText = "\"With his dream of unification fulfilled, Darien became the last king of Kjeldor. Those who followed were known as the kings of New Argive.\"\n—*Kjeldor: Ice Civilization*"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ea571ae-b9bd-4bd2-9357-52915f0d2f15.jpg?1783943375"
        ruling("2018-03-16", "If you're dealt damage that causes your life total to become 0 or less, you lose the game before the tokens can be created.")
    }
}
