package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Oran-Rief Recluse
 * {2}{G}
 * Creature — Spider
 * 1/3
 *
 * Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)
 * Reach (This creature can block creatures with flying.)
 * When this creature enters, if it was kicked, destroy target creature with flying.
 */
val OranRiefRecluse = card("Oran-Rief Recluse") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 1
    toughness = 3
    oracleText = "Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)\n" +
        "Reach (This creature can block creatures with flying.)\n" +
        "When this creature enters, if it was kicked, destroy target creature with flying."

    keywordAbility(KeywordAbility.kicker("{2}{G}"))
    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "173"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37a69043-23f5-478e-bf9b-f170e326c0e0.jpg?1783942133"
    }
}
