package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ExileIntoDarkness = card("Exile into Darkness") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player sacrifices a creature of their choice with mana value 3 or less.\n" +
        "At the beginning of your upkeep, if you have more cards in hand than each opponent, you may return this card from your graveyard to your hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature.manaValueAtMost(3), 1, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
        )
        optional = true
        effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d6ac32c-9555-4408-8b18-c3098802b7ad.jpg?1783944156"
    }
}
