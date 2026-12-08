package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Hellkite Hatchling
 * {2}{R}{G}
 * Creature — Dragon
 * 2/2
 * Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with
 * that many +1/+1 counters on it.)
 * This creature has flying and trample if it devoured a creature.
 *
 * "If it devoured a creature" reads [EntityNumericProperty.DevouredCount] on the Hatchling itself
 * (CR 702.82b) — what it sacrificed to its devour, not its +1/+1 counters, so counters from
 * elsewhere don't turn the grant on.
 */
val HellkiteHatchling = card("Hellkite Hatchling") {
    manaCost = "{2}{R}{G}"
    typeLine = "Creature — Dragon"
    power = 2
    toughness = 2
    oracleText = "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that many +1/+1 counters on it.)\n" +
        "This creature has flying and trample if it devoured a creature."

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    val devouredACreature = Conditions.CompareAmounts(
        DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.DevouredCount()),
        ComparisonOperator.GTE,
        1
    )

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = devouredACreature
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.source())
        condition = devouredACreature
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Daarken"
        flavorText = "A killing machine from birth."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d09a3b69-1214-420d-984f-0b2a043a9dc2.jpg?1783942468"
    }
}
