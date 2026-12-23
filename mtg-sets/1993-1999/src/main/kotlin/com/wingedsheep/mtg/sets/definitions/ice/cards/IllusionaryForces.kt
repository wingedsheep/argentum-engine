package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val IllusionaryForces = card("Illusionary Forces") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.FLYING)
    cumulativeUpkeep(ManaCost.parse("{U}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Justin Hampton"
        flavorText = "\"This school was founded in secret, operates in secret, and exists for the teaching of secrets. Those who would alter reality must first escape it.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab02268e-01cf-4729-95ca-5773afd40b56.jpg?1783947514"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
