package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule

val CabalInquisitor = card("Cabal Inquisitor") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Minion"
    power = 1
    toughness = 1
    oracleText = "Threshold — {1}{B}, {T}, Exile two cards from your graveyard: Target player discards a card. " +
        "Activate only as a sorcery and only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap, Costs.ExileFromGraveyard(2))
        val t = target(Targets.Player)
        effect = Effects.Discard(1, t)
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0530e09-5206-460e-abd2-e928eca294a5.jpg?1783945252"
    }
}
