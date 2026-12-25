package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val LaboratoryDrudge = card("Laboratory Drudge") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Zombie Horror"
    power = 3
    toughness = 4
    oracleText = "At the beginning of each end step, draw a card if you've cast a spell from a graveyard or " +
        "activated an ability of a card in a graveyard this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.If(
            condition = Conditions.Any(
                Conditions.YouActivatedGraveyardAbilityThisTurn,
                Conditions.CompareAmounts(DynamicAmounts.spellsCastThisTurn(fromZone = Zone.GRAVEYARD), ComparisonOperator.GT, 0),
            ),
            then = Effects.DrawCards(1),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Milivoj Ćeran"
        flavorText = "\"Many hands make light work.\"\n—Ludevic, necro-alchemist"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6a1d1e2-caea-4e64-8a3a-740f62b36853.jpg?1783928859"
        ruling("2020-11-10", "It doesn't matter where the card is during your end step, as long as it was in a graveyard when you cast it or activated one of its abilities.")
        ruling("2020-11-10", "Laboratory Drudge's ability will trigger at the beginning of each end step whether you've cast a spell from a graveyard or activated an ability of a card in a graveyard that turn or not. You can respond to that ability and do one (or both) of the things to draw a card.")
    }
}
