package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Shoreline Salvager
 * {3}{B}
 * Creature — Surrakar
 * 3/3
 * Whenever this creature deals combat damage to a player, if you control an Island, you may draw a card.
 *
 * The Island check is an intervening "if" (it follows the trigger event directly), so it is checked
 * both when the ability would trigger and again on resolution.
 */
val ShorelineSalvager = card("Shoreline Salvager") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Surrakar"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to a player, if you control an Island, you may draw a card."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.YouControl(Filters.IslandCard)
        effect = Effects.May(Effects.DrawCards(1))
        description = "Whenever this creature deals combat damage to a player, if you control an Island, you may draw a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Igor Kieryluk"
        flavorText = "\"They search for treasures that wash up from the depths. Tracking one could lead you to riches. Or in circles.\"\n—Javad Nasrin, Ondu relic hunter"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17d87345-9f89-4b65-ae9c-a0f46b1e9f31.jpg?1783942054"
    }
}
