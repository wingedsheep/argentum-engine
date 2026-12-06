package com.wingedsheep.mtg.sets.definitions.hop.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kor Sanctifiers
 * {2}{W}
 * Creature — Kor Cleric
 * 2/3
 *
 * Kicker {W} (You may pay an additional {W} as you cast this spell.)
 * When this creature enters, if it was kicked, destroy target artifact or enchantment.
 */
val KorSanctifiers = card("Kor Sanctifiers") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Cleric"
    power = 2
    toughness = 3
    oracleText = "Kicker {W} (You may pay an additional {W} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, destroy target artifact or enchantment."

    keywordAbility(KeywordAbility.kicker("{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Dan Murayama Scott"
        flavorText = "\"Why keep such trinkets? They only add weight to your travels.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c1544bf-d4f4-4e3a-9b93-8ea50bc86922.jpg?1783942336"
    }
}
