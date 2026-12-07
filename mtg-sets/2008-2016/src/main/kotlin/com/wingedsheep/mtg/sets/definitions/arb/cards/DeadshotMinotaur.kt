package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deadshot Minotaur
 * {3}{R}{G}
 * Creature — Minotaur
 * 3/4
 * When this creature enters, it deals 3 damage to target creature with flying.
 * Cycling {R/G}
 */
val DeadshotMinotaur = card("Deadshot Minotaur") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Minotaur"
    power = 3
    toughness = 4
    oracleText = "When this creature enters, it deals 3 damage to target creature with flying.\n" +
        "Cycling {R/G} ({R/G}, Discard this card: Draw a card.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(3, flier)
        description = "When this creature enters, it deals 3 damage to target creature with flying."
    }

    keywordAbility(KeywordAbility.cycling("{R/G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Jason Chan"
        flavorText = "\"May the earth rise up to meet you.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aacb131b-74c9-4e6c-9466-27710bc9441f.jpg"
    }
}
