package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Guul Draz Specter
 * {2}{B}{B}
 * Creature — Specter
 * 2/2
 * Flying
 * This creature gets +3/+3 as long as an opponent has no cards in hand.
 * Whenever this creature deals combat damage to a player, that player discards a card.
 *
 * "An opponent has no cards in hand" is existential: the fewest cards in any one opponent's hand
 * ([DynamicAmounts.leastAmongPlayers] over [Player.EachOpponent]) is zero. A summed opponent count
 * would wrongly need *every* opponent hellbent in multiplayer.
 */
val GuulDrazSpecter = card("Guul Draz Specter") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "This creature gets +3/+3 as long as an opponent has no cards in hand.\n" +
        "Whenever this creature deals combat damage to a player, that player discards a card."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 3, toughnessBonus = 3, filter = GroupFilter.source()),
            condition = Conditions.CompareAmounts(
                DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent),
                ComparisonOperator.LTE,
                0,
            ),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f6ee73e-fe6e-4698-b92e-606d5d10e5e0.jpg?1783942153"
    }
}
