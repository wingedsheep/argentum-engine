package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Mask of Riddles
 * {U}{B}
 * Artifact — Equipment
 * Equipped creature has fear.
 * Whenever equipped creature deals combat damage to a player, you may draw a card.
 * Equip {2}
 */
val MaskOfRiddles = card("Mask of Riddles") {
    manaCost = "{U}{B}"
    colorIdentity = "BU"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has fear. (It can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Whenever equipped creature deals combat damage to a player, you may draw a card.\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantKeyword(Keyword.FEAR)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cc0c40f-1d6c-4940-9c0a-566458a8ab04.jpg"
    }
}
