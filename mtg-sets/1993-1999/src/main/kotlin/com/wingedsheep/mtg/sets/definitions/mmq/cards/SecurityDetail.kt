package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SecurityDetail = card("Security Detail") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}{W}: Create a 1/1 white Soldier creature token. Activate only if you control no creatures and " +
        "only once each turn."

    activatedAbility {
        cost = Costs.Mana("{W}{W}")
        effect = Effects.CreateToken(
            count = 1, power = 1, toughness = 1,
            colors = setOf(Color.WHITE), creatureTypes = setOf("Soldier")
        )
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.Not(Conditions.YouControl(GameObjectFilter.Creature))),
            ActivationRestriction.OncePerTurn
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b89d34b-1a67-4f5c-a731-54b56c5233ff.jpg?1783945974"
    }
}
