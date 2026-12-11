package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Hail of Arrows — Saviors of Kamigawa #11 (canonical printing)
 * {X}{W} · Instant
 *
 * Hail of Arrows deals X damage divided as you choose among any number of target attacking creatures.
 *
 * X is announced first, then the targets, then the division, all as the spell is cast. Every target
 * must be assigned at least 1 damage, so X caps how many attackers can be chosen (X = 0 ⇒ none).
 */
val HailOfArrows = card("Hail of Arrows") {
    manaCost = "{X}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Hail of Arrows deals X damage divided as you choose among any number of target attacking creatures."

    spell {
        target = TargetObject(
            unlimited = true,
            minCount = 0,
            filter = TargetFilter.AttackingCreature,
            dynamicMaxCount = DynamicAmounts.xValue(),
        )
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "Anthony S. Waters"
        flavorText = "\"Do not let a single shaft loose until my word. And when I give that word, do not " +
            "leave a single shaft in Eiganjo.\"\n—General Takeno"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4a57083-e82c-41aa-94b9-2e6db97f7159.jpg?1783944172"

        ruling(
            "2005-06-01",
            "You choose how the damage will be divided among the target creatures at the time you cast " +
                "Hail of Arrows. Each target must be dealt at least 1 damage. If any of those creatures " +
                "becomes an illegal target before Hail of Arrows resolves, the division of damage among " +
                "the remaining creatures doesn't change."
        )
    }
}
