package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rekindled Flame
 * {2}{R}{R}
 * Sorcery
 *
 * Rekindled Flame deals 4 damage to any target.
 * At the beginning of your upkeep, if an opponent has no cards in hand, you may return this card
 * from your graveyard to your hand.
 *
 * The upkeep trigger functions only from the graveyard (`triggerZone = GRAVEYARD`, CR 113.6m).
 * "An opponent has no cards in hand" is existential — the fewest cards in any one opponent's hand
 * is zero (the Guul Draz Specter reading), so in multiplayer one hellbent opponent is enough. As
 * an intervening-if it is checked when the trigger would trigger and again on resolution.
 * `fromZone = GRAVEYARD` keeps a card that left the graveyard before resolution where it is.
 */
val RekindledFlame = card("Rekindled Flame") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Rekindled Flame deals 4 damage to any target.\n" +
        "At the beginning of your upkeep, if an opponent has no cards in hand, you may return this " +
        "card from your graveyard to your hand."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(4, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent),
            ComparisonOperator.LTE,
            0,
        )
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
        description = "At the beginning of your upkeep, if an opponent has no cards in hand, you may " +
            "return this card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/131c6377-4ed4-4a76-a9cb-be7ad17d76fd.jpg?1783942682"
    }
}
