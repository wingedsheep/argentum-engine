package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Skullmulcher
 * {4}{G}
 * Creature — Elemental
 * 3 / 3
 * Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that many +1/+1 counters on it.)
 * When this creature enters, draw a card for each creature it devoured.
 *
 * Devour is the usual pair — [KeywordAbility.devour] for the keyword and printed line, and the
 * [EntersWithDevour] replacement that offers the sacrifice. The enters trigger reads how many
 * creatures it devoured ([EntityNumericProperty.DevouredCount]), not its +1/+1 counters, so
 * counter doublers or removal in response don't change the draw count.
 */
val Skullmulcher = card("Skullmulcher") {
    manaCost = "{4}{G}"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that many +1/+1 counters on it.)\n" +
        "When this creature enters, draw a card for each creature it devoured."

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(
            DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.DevouredCount())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Michael Ryan"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5178576-573d-4da8-97ae-a684e1e95fa4.jpg?1783942550"
    }
}
