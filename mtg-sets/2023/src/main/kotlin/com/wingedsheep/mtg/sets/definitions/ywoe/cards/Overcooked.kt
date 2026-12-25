package com.wingedsheep.mtg.sets.definitions.ywoe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player

val Overcooked = card("Overcooked") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Players can't gain life.\n" +
        "Celebration — At the beginning of your end step, create a Food token. If two or more nonland " +
        "permanents entered the battlefield under your control this turn, instead conjure a card named " +
        "Food Fight onto the battlefield."

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.If(
            Conditions.NonlandPermanentsEnteredThisTurn(2),
            Effects.Conjure("Food Fight", Zone.BATTLEFIELD),
            Effects.CreateFood()
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "11"
        artist = "David Szabo"
        flavorText = "\"You'll eat it and you'll like it! Anyone care to argue?\""
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd9452a2-4c6c-4080-b9fe-a81b215caae4.jpg?1793866828"
    }
}
