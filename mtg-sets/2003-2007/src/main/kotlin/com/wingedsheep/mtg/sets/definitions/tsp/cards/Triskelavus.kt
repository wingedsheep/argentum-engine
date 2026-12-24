package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters

/**
 * Triskelavus
 * {7}
 * Artifact Creature — Construct
 * 1/1
 */
val Triskelavus = card("Triskelavus") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "This creature enters with three +1/+1 counters on it.\n" +
        "{1}, Remove a +1/+1 counter from this creature: Create a 1/1 colorless Triskelavite artifact " +
        "creature token with flying. It has \"Sacrifice this token: This token deals 1 damage to any target.\""

    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = 3,
            selfOnly = true,
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE),
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Triskelavite"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.SacrificeSelf
                    val t = target(Targets.Any)
                    effect = Effects.DealDamage(1, t)
                    description = "Sacrifice this token: This token deals 1 damage to any target."
                },
            ),
            // Time Spiral printed no token cards; this is Commander Anthology Volume II's.
            imageUri = "https://cards.scryfall.io/normal/front/b/5/b5ddb67c-82fb-42d6-a4c2-11cd38eb128d.jpg?1783934658",
        )
        description = "{1}, Remove a +1/+1 counter from this creature: Create a 1/1 colorless Triskelavite " +
            "artifact creature token with flying. It has \"Sacrifice this token: This token deals 1 damage " +
            "to any target.\""
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "266"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/978d11e7-cfb7-41bf-bb98-deb79549a074.jpg?1783943196"
    }
}
