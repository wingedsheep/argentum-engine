package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Ragamuffyn = card("Ragamuffyn") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Cleric"
    power = 2
    toughness = 2
    oracleText = "Hellbent — {T}, Sacrifice a creature or land: Draw a card. " +
        "Activate only if you have no cards in hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.CreatureOrLand))
        effect = Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.EmptyHand))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "rk post"
        flavorText = "They cut the stitches and give her sips of her brew. Then they sew her up again, and " +
            "she's back to stirring."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2db5cccc-e9e4-4db8-affb-93d629d67b91.jpg?1783943426"
    }
}
