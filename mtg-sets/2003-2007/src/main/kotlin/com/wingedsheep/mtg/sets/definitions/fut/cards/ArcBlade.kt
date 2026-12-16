package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Arc Blade
 * {3}{R}{R}
 * Sorcery
 * Arc Blade deals 2 damage to any target. Exile Arc Blade with three time counters on it.
 * Suspend 3—{2}{R}
 *
 * The spell exiles itself suspended with three time counters as it resolves (Reality Strobe's
 * shape), so it recurs every few turns. If its target is illegal by resolution the spell doesn't
 * resolve and goes to the graveyard instead of being exiled (2021-03-19 ruling).
 */
val ArcBlade = card("Arc Blade") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Arc Blade deals 2 damage to any target. Exile Arc Blade with three time counters on it.\n" +
        "Suspend 3—{2}{R} (Rather than cast this card from your hand, you may pay {2}{R} and exile it with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{2}{R}", 3))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
        selfExile(timeCounters = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d1c04fb-213f-4be1-9bba-94c737826bf8.jpg?1783943108"
        ruling(
            "2021-03-19",
            "If the chosen target is an illegal target by the time Arc Blade tries to resolve, the spell " +
                "doesn't resolve. You don't exile it with time counters on it."
        )
    }
}
