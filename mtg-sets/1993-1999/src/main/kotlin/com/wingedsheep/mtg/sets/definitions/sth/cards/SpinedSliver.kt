package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spined Sliver — Stronghold #130
 * {R}{G} · Creature — Sliver · 2/2
 *
 * Whenever a Sliver becomes blocked, that Sliver gets +1/+1 until end of turn for each creature
 * blocking it.
 *
 * "Whenever a Sliver becomes blocked" covers every player's Slivers, this one included. The bonus
 * counts the creatures blocking that Sliver as the ability resolves.
 */
val SpinedSliver = card("Spined Sliver") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Whenever a Sliver becomes blocked, that Sliver gets +1/+1 until end of turn for each creature " +
        "blocking it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Sliver")).becomesBlocked()
        effect = Effects.ModifyStats(
            DynamicAmounts.numberOfBlockers(),
            DynamicAmounts.numberOfBlockers(),
            EffectTarget.TriggeringEntity,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Ron Spencer"
        flavorText = "\"Slivers are evil and slivers are sly; And if you get eaten, then no one will cry.\"\n" +
            "—Mogg children's rhyme"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a8a9442-7b08-4cc8-94ec-bddb8feab1a8.jpg?1783946542"
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for " +
                "some abilities, like flying, having more than one instance of the ability doesn't provide any " +
                "additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be " +
                "affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
        ruling(
            "2004-10-04",
            "If two Spined Slivers are on the battlefield then each blocked sliver gets +2/+2 for each " +
                "creature blocking it."
        )
    }
}
