package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sliver Legion — Future Sight #158
 * {W}{U}{B}{R}{G} · Legendary Creature — Sliver · 7/7
 *
 * All Sliver creatures get +1/+1 for each other Sliver on the battlefield.
 *
 * Coat of Arms' shape narrowed to Slivers: [GrantDynamicStats] evaluates its amount once per
 * affected Sliver, and `excludeSelf` drops that affected Sliver (not Sliver Legion) from its own
 * count. The count spans every player's battlefield and reads projected subtypes, so a Sliver that
 * stops being one leaves both the affected group and every other Sliver's count.
 */
val SliverLegion = card("Sliver Legion") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Sliver"
    power = 7
    toughness = 7
    oracleText = "All Sliver creatures get +1/+1 for each other Sliver on the battlefield."

    staticAbility {
        val otherSlivers = DynamicAmounts.battlefield(
            Player.Each,
            GameObjectFilter.Permanent.withSubtype("Sliver"),
            excludeSelf = true,
        ).count()
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver")),
            powerBonus = otherSlivers,
            toughnessBonus = otherSlivers,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Ron Spears"
        flavorText = "Hidden within the clicking, chittering swarm is a unique mind, still young, but growing " +
            "more aware as time passes."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bd37a04-87b1-42ad-b3e2-f17cd8998f9d.jpg?1783943092"
        ruling(
            "2021-03-19",
            "If Sliver Legion and two other Slivers are on the battlefield, for example, each of them gets +2/+2."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by " +
                "its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
