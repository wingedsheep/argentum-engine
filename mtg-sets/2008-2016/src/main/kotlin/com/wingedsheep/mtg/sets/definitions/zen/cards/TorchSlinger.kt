package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Torch Slinger
 * {2}{R}
 * Creature — Goblin Shaman
 * 2/2
 *
 * Kicker {1}{R} (You may pay an additional {1}{R} as you cast this spell.)
 * When this creature enters, if it was kicked, it deals 2 damage to target creature.
 */
val TorchSlinger = card("Torch Slinger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{R} (You may pay an additional {1}{R} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, it deals 2 damage to target creature."

    keywordAbility(KeywordAbility.kicker("{1}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Andrew Robinson"
        flavorText = "Once thrown, twice burned."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4648820-9e87-4c67-8d97-cd7603f2e484.jpg?1783942139"
    }
}
