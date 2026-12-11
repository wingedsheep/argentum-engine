package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Kinsbaile Borderguard — MOR #14
 * {1}{W}{W} Creature — Kithkin Soldier 1/1, Rare
 *
 * This creature enters with a +1/+1 counter on it for each other Kithkin you control.
 * When this creature dies, create a 1/1 white Kithkin Soldier creature token for each counter on it.
 *
 * The entry count is an `EntersWithDynamicCounters` replacement over every other Kithkin
 * *permanent* you control (Kithkin tribal permanents included), computed once as it enters. The
 * dies trigger resolves with the Borderguard already in the graveyard, so the token count is its
 * last-known counter total summed over every counter kind (per the 2008-04-01 ruling), not just
 * the +1/+1 ones.
 */
val KinsbaileBorderguard = card("Kinsbaile Borderguard") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 1
    toughness = 1
    oracleText = "This creature enters with a +1/+1 counter on it for each other Kithkin you control.\n" +
        "When this creature dies, create a 1/1 white Kithkin Soldier creature token for each counter on it."

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Permanent.withSubtype(Subtype.KITHKIN),
                excludeSelf = true,
            ).count(),
        ),
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            count = DynamicAmounts.lastKnownSourceCounters(null),
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kithkin", "Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/a/d/ad29eb21-7ee3-4a67-9601-a62ea0cbe4c0.jpg?1783942839",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82a2e219-9e84-4f54-88e2-3925e48c4827.jpg?1783942804"
        ruling(
            "2008-04-01",
            "The last ability puts a token creature onto the battlefield for each counter of any kind that was on " +
                "Kinsbaile Borderguard when it left the battlefield, not just for each +1/+1 counter that was on it.",
        )
    }
}
