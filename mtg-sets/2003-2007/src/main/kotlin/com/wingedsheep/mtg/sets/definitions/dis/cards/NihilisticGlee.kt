package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val NihilisticGlee = card("Nihilistic Glee") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{2}{B}, Discard a card: Target opponent loses 1 life and you gain 1 life.\n" +
        "Hellbent — {1}, Pay 2 life: Draw a card. Activate only if you have no cards in hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.DiscardCard)
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(1, opponent) then Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.PayLife(2))
        effect = Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.EmptyHand))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Ron Spears & Wayne Reynolds"
        flavorText = "\"All ends in obliteration—love in hatred, life in death, and light in empty darkness.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f603486d-c8d7-4a02-bdb3-c25d2bc62ba6.jpg?1783943427"
    }
}
