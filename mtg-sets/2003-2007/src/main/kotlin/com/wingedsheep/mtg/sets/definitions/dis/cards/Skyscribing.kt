package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.references.Player

val Skyscribing = card("Skyscribing") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player draws X cards.\n" +
        "Forecast — {2}{U}, Reveal this card from your hand: Each player draws a card. (Activate only " +
        "during your upkeep and only once each turn.)"

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(DynamicAmounts.xValue()))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.RevealSelf)
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1))
        activateFromZone = Zone.HAND
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP),
                ActivationRestriction.OncePerTurn
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fa63967-5422-4db5-9dba-8ab6f9b18d60.jpg?1783943437"
    }
}
