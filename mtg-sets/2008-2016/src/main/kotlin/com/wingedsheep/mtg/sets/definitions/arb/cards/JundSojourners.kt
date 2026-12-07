package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Jund Sojourners
 * {B}{R}{G}
 * Creature — Lizard Shaman
 * 3/2
 * When you cycle this card and when this creature dies, you may have it deal 1 damage to any
 * target.
 * Cycling {2}{R}
 *
 * The oracle's "and when" is two triggers sharing one effect: [Triggers.self.isCycled] and
 * [Triggers.self.dies].
 */
val JundSojourners = card("Jund Sojourners") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Creature — Lizard Shaman"
    power = 3
    toughness = 2
    oracleText = "When you cycle this card and when this creature dies, you may have it deal 1 damage " +
        "to any target.\n" +
        "Cycling {2}{R} ({2}{R}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{R}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val t = target(Targets.Any)
        effect = Effects.May(Effects.DealDamage(1, t))
        description = "When you cycle this card, you may have it deal 1 damage to any target."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.Any)
        effect = Effects.May(Effects.DealDamage(1, t))
        description = "When this creature dies, you may have it deal 1 damage to any target."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/893c08b2-1391-4aaf-b79c-d1125b232f73.jpg?1783942416"
    }
}
