package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Unstable Footing
 * {R}
 * Instant
 * Kicker {3}{R}
 * Damage can't be prevented this turn. If this spell was kicked, it deals 5 damage to target
 * player or planeswalker.
 *
 * The target exists only when kicked (CR 702.33g), so this is the kicker branch — `kickerTarget` /
 * `kickerEffect`, which replaces the unkicked effect wholesale (Probe's shape) and restates the
 * turn-scoped "can't be prevented" before the damage so it covers the 5 too (Skullcrack's ordering).
 * A kicked cast whose target is illegal on resolution doesn't resolve at all, so damage stays
 * preventable — exactly the ruling.
 */
val UnstableFooting = card("Unstable Footing") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Kicker {3}{R} (You may pay an additional {3}{R} as you cast this spell.)\n" +
        "Damage can't be prevented this turn. If this spell was kicked, it deals 5 damage to target player or planeswalker."

    keywordAbility(KeywordAbility.kicker("{3}{R}"))

    spell {
        effect = Effects.DamageCantBePreventedThisTurn()

        val t = kickerTarget(Targets.PlayerOrPlaneswalker)
        kickerEffect = Effects.DamageCantBePreventedThisTurn() then Effects.DealDamage(5, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Nic Klein"
        flavorText = "A long way down is shorter than you think."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d41c658e-68ec-4b55-bc5b-fd9fe8dbbdb3.jpg?1783942140"
        ruling(
            "2009-10-01",
            "Unstable Footing's effect causes damage from all sources to be unpreventable, not just damage from Unstable Footing itself.",
        )
        ruling(
            "2009-10-01",
            "If Unstable Footing is kicked and the targeted player is an illegal target by the time it resolves, the entire spell doesn't resolve. Damage can still be prevented.",
        )
    }
}
