package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BattlefieldScrounger = card("Battlefield Scrounger") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur"
    power = 3
    toughness = 3
    oracleText = "Threshold — Put three cards from your graveyard on the bottom of your library: This creature gets +3/+3 until end of turn. Activate only once each turn and only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.PutFromGraveyardOnBottomOfLibrary(3)
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
        restrictions = listOf(
            ActivationRestriction.OncePerTurn,
            ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5ac74bc-1198-4a9a-bcde-668cca08b274.jpg"
        ruling("2022-12-08", "Threshold is checked before paying the cost. The bonus still applies if payment leaves fewer than seven cards in your graveyard.")
    }
}
