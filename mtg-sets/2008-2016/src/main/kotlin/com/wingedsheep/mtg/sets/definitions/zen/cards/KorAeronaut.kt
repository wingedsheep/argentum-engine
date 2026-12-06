package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kor Aeronaut
 * {W}{W}
 * Creature — Kor Soldier
 * 2/2
 *
 * Kicker {1}{W} (You may pay an additional {1}{W} as you cast this spell.)
 * Flying
 * When this creature enters, if it was kicked, target creature gains flying until end of turn.
 */
val KorAeronaut = card("Kor Aeronaut") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{W} (You may pay an additional {1}{W} as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, if it was kicked, target creature gains flying until end of turn."

    keywordAbility(KeywordAbility.kicker("{1}{W}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87ae3eb8-b570-4129-9d4e-b7afa8fc4840.jpg?1783942172"
    }
}
