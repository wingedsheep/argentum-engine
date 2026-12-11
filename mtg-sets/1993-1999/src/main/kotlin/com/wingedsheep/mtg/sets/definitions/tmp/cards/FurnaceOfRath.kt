package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Furnace of Rath
 * {1}{R}{R}{R}
 * Enchantment
 * If a source would deal damage to a permanent or player, it deals double that damage to that
 * permanent or player instead.
 *
 * [DoubleDamage] over every damage event — any source, any controller, any recipient (the same
 * replacement as Dictate of the Twin Gods, without flash). Multiple copies stack multiplicatively.
 */
val FurnaceOfRath = card("Furnace of Rath") {
    manaCost = "{1}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "If a source would deal damage to a permanent or player, it deals double that damage to that permanent or player instead."

    replacementEffect(
        DoubleDamage(
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Any,
                recipient = Recipient.Any,
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "177"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/606abea6-109a-4dd5-99cf-0d5ce492d7f0.jpg?1783946630"
        ruling("2005-08-01", "If multiple effects modify how damage will be dealt, the player who would be dealt damage or the controller of the creature that would be dealt damage chooses the order to apply the effects. For example, Mending Hands says, \"Prevent the next 4 damage that would be dealt to any target this turn.\" Suppose a spell would deal 5 damage to a player who has cast Mending Hands targeting themselves. That player can either (a) prevent 4 damage first and then let Furnace of Rath double the remaining 1 damage, taking 2 damage, or (b) double the damage to 10 and then prevent 4 damage, taking 6 damage.")
        ruling("2004-10-04", "If a spell or ability damages multiple things, divide up the damage before applying this effect. This means you can't normally end up with an odd amount of damage on something.")
        ruling("2004-10-04", "The trample rules cause damage to be divided before it is doubled.")
        ruling("2004-10-04", "If you have two of these on the battlefield, the damage is multiplied by 4.")
        ruling("2004-10-04", "The multiplied damage counts in all ways as if it came from the original source. Furnace of Rath is not the source.")
    }
}
