package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice

val VolrathSLaboratory = card("Volrath's Laboratory") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a color and a creature type.\n" +
        "{5}, {T}: Create a 2/2 creature token of the chosen color and type."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        effect = Effects.CreateTokenOfChosenColorAndType(DynamicAmounts.fixed(2), DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23e9e60a-5718-460d-b031-b47d6f6715d1.jpg?1783946535"
        ruling("2022-06-10", "The token has the same name as the creature type plus the word \"Token.\" For example, if the chosen creature type is Bird, the token's name is \"Bird Token.\"")
        ruling("2004-10-04", "The token does not have any built-in abilities. For example, choosing creature type Bird does not give the token Flying.")
    }
}
