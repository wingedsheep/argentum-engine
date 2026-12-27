package com.wingedsheep.mtg.sets.definitions.ktk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Suspension Field
 * {1}{W}
 * Enchantment
 * When this enchantment enters, you may exile target creature with toughness 3 or
 * greater until this enchantment leaves the battlefield.
 *
 * The exile lasts as long as this enchantment does ([Effects.MoveUntilSourceLeaves]).
 */
val SuspensionField = card("Suspension Field") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you may exile target creature with toughness 3 or greater until this enchantment leaves the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature.toughnessAtLeast(3))
        effect = Effects.MoveUntilSourceLeaves(creature, Zone.EXILE)
        optional = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba5c9628-1801-43d9-8bb4-4cca168510b2.jpg?1562792611"
    }
}
