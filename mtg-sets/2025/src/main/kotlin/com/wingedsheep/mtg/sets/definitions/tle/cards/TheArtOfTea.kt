package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheArtOfTea = card("The Art of Tea") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Lesson"
    oracleText = "Put a +1/+1 counter on up to one target creature you control. Create a Food token. (It's an " +
        "artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")"

    spell {
        val t = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.CreateFood()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Eilene Cherie"
        flavorText = "\"The secret ingredient is love.\"\n—Iroh"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/1897db0c-db6d-4018-bf2a-9221bb0d6e61.jpg?1783904816"
        ruling("2025-10-02", "Some spells and abilities that create Food tokens may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Food tokens.")
        ruling("2025-10-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Bosco, Just a Bear's ability (an ability with \"Sacrifice a Food\" in its cost). You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Bosco, Just a Bear's ability.")
        ruling("2025-10-02", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2025-10-02", "Whatever you do, don't eat the delicious cards.")
    }
}
