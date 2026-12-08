package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Voracious Dragon
 * {3}{R}{R}
 * Creature — Dragon
 * 4/4
 * Flying
 * Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with
 * that many +1/+1 counters on it.)
 * When this creature enters, it deals damage to any target equal to twice the number of Goblins
 * it devoured.
 *
 * "Goblins it devoured" is [EntityNumericProperty.DevouredCount] filtered to Goblins, matched
 * against each sacrificed creature as it last existed on the battlefield (CR 608.2h).
 */
val VoraciousDragon = card("Voracious Dragon") {
    manaCost = "{3}{R}{R}"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that many +1/+1 counters on it.)\n" +
        "When this creature enters, it deals damage to any target equal to twice the number of Goblins it devoured."

    keywords(Keyword.FLYING, Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.propertyOf(
                EffectTarget.Self,
                EntityNumericProperty.DevouredCount(GameObjectFilter.Any.withSubtype("Goblin"))
            ) * 2,
            t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Dominick Domingo"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a2ab319-bad8-4695-b56c-3654ba3389c5.jpg?1783942476"
    }
}
