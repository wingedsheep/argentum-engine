package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Gatekeeper of Malakir
 * {B}{B}
 * Creature — Vampire Warrior
 * 2/2
 *
 * Kicker {B} (You may pay an additional {B} as you cast this spell.)
 * When this creature enters, if it was kicked, target player sacrifices a creature of their choice.
 */
val GatekeeperOfMalakir = card("Gatekeeper of Malakir") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warrior"
    power = 2
    toughness = 2
    oracleText = "Kicker {B} (You may pay an additional {B} as you cast this spell.)\nWhen this creature enters, if it was kicked, target player sacrifices a creature of their choice."

    keywordAbility(KeywordAbility.kicker("{B}"))

    // When this creature enters, if it was kicked, target player sacrifices a creature of their choice.
    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val player = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Karl Kopinski"
        flavorText = "\"You may enter the city—once the toll is paid.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71db3698-a45c-4eaf-87e6-30502c0c10f4.jpg?1783942155"
    }
}
