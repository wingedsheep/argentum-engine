package com.wingedsheep.mtg.sets.definitions.iko.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Reconnaissance Mission
 * {2}{U}{U}
 * Enchantment
 * Whenever a creature you control deals combat damage to a player, you may draw a card.
 * Cycling {2} ({2}, Discard this card: Draw a card.)
 *
 * The enchantment's own trigger watches each creature you control, firing once per creature that
 * connects. The creatures themselves gain nothing.
 *
 * The printed "you may" is a [Effects.May] consent gate around the draw, not an `optional` flag.
 */
val ReconnaissanceMission = card("Reconnaissance Mission") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control deals combat damage to a player, you may draw a card.\nCycling {2} ({2}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}"))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Johannes Voss"
        flavorText = "\"The bonders work with creatures that fly, slink, and burrow. Assume they know everything.\"\n—Jirina Kudro"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae9f7efa-d125-4f83-825e-172ea099a62a.jpg"
    }
}
