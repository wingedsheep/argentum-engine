package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AkutaBornOfAsh = card("Akuta, Born of Ash") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 2
    oracleText = "Haste\n" +
        "At the beginning of your upkeep, if you have more cards in hand than each opponent, you may sacrifice a Swamp. If you do, return Akuta from your graveyard to the battlefield."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
        )
        optional = true
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Land.withSubtype(Subtype.SWAMP)),
            then = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08730b49-e51e-4868-9cc8-4ddc4a1dce4c.jpg?1783944158"
        ruling("2005-06-01", "In multiplayer games, it checks for each opponent.")
        ruling("2005-06-01", "Akuta must already be in your graveyard as your upkeep begins in order for its ability to trigger.")
    }
}
