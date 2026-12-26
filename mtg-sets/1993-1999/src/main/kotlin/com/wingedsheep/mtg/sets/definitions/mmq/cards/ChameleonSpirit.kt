package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ChameleonSpirit = card("Chameleon Spirit") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Spirit"
    oracleText = "As this creature enters, choose a color.\n" +
        "Chameleon Spirit's power and toughness are each equal to the number of permanents of the chosen " +
        "color your opponents control."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    dynamicStats(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Permanent.sharingChosenColorWithSource()).count())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05972ea2-b0bc-40fd-bce4-07eebdb150d5.jpg?1783945969"
    }
}
