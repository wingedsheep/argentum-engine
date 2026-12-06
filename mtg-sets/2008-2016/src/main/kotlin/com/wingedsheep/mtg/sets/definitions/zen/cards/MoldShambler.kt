package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mold Shambler
 * {3}{G}
 * Creature — Fungus Beast
 * 3/3
 *
 * Kicker {1}{G} (You may pay an additional {1}{G} as you cast this spell.)
 * When this creature enters, if it was kicked, destroy target noncreature permanent.
 */
val MoldShambler = card("Mold Shambler") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus Beast"
    power = 3
    toughness = 3
    oracleText = "Kicker {1}{G} (You may pay an additional {1}{G} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, destroy target noncreature permanent."

    keywordAbility(KeywordAbility.kicker("{1}{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.NoncreaturePermanent)
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "169"
        artist = "Karl Kopinski"
        flavorText = "When civilization encroaches on nature, Zendikar encroaches back."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/903cb570-d769-4d7f-afbe-90ebad96657c.jpg?1783942135"
    }
}
