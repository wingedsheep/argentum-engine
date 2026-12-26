package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NetherSpirit = card("Nether Spirit") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, if this card is the only creature card in your graveyard, you " +
        "may return this card to the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.creatureCardsInYourGraveyard(), ComparisonOperator.EQ, 1)
        effect = Effects.May(Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Alan Pollack"
        flavorText = "It roams in both the worlds of the living and the dead but belongs to neither."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/220217c5-408c-40df-8133-da16b13d4f21.jpg?1783945949"
        ruling("2019-06-14", "If Nether Spirit isn't the only creature card in your graveyard as your upkeep begins, its ability won't trigger. You can't take any actions during your turn before your upkeep begins.")
        ruling("2019-06-14", "If Nether Spirit isn't the only creature card in your graveyard as its ability resolves, it remains in your graveyard.")
        ruling("2019-06-14", "If you have two Nether Spirits in your graveyard, they stop each other from returning.")
    }
}
