package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AetherMutation = card("Aether Mutation") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Sorcery"
    oracleText = "Return target creature to its owner's hand. Create X 1/1 green Saproling creature tokens, where X " +
        "is that creature's mana value."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.StoreNumber("manaValue", DynamicAmounts.manaValueOf(t)) then
            Effects.ReturnToHand(t) then
            Effects.CreateToken(
                count = DynamicAmounts.storedNumber("manaValue"), power = 1, toughness = 1,
                colors = setOf(Color.GREEN), creatureTypes = setOf("Saproling")
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9507116-ede8-40a1-8fa3-705e6f6f64c0.jpg?1783945338"
        ruling("2004-10-04", "You only put the tokens onto the battlefield if the target creature is still a legal target on resolution.")
    }
}
