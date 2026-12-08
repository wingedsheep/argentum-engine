package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Sludge Strider — Conflux #126
 * {1}{W}{U}{B} · Artifact Creature — Insect · 3 / 3
 *
 * Whenever another artifact you control enters or leaves the battlefield, you may pay {1}. If you
 * do, target player loses 1 life and you gain 1 life.
 *
 * - "Enters or leaves" is one ability with two trigger events, so it is a single [Triggers.or]
 *   over `another(...).enters()` and `another(...).leaves()` (Slagstone Refinery's shape).
 * - "Target player" is unrestricted and chosen when the ability goes on the stack; the optional
 *   {1} is the [Effects.MayPay] gate, so declining does nothing (Smolder Initiate).
 */
val SludgeStrider = card("Sludge Strider") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Insect"
    power = 3
    toughness = 3
    oracleText = "Whenever another artifact you control enters or leaves the battlefield, you may pay {1}. If you do, target player loses 1 life and you gain 1 life."

    triggeredAbility {
        val otherArtifact = Triggers.another(GameObjectFilter.Artifact.youControl())
        trigger = Triggers.or(otherArtifact.enters(), otherArtifact.leaves())
        val player = target(Targets.Player)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Effects.LoseLife(1, player) then Effects.GainLife(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Franz Vohwinkel"
        flavorText = "Underneath the cities of Esper are cycles of life unseen by those who feed them."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b8339ca-2971-4c5a-83ed-2682e5b3838d.jpg?1783942464"

        ruling("2009-02-01", "If Sludge Strider and another artifact enter under your control at the same time, Sludge Strider's triggered ability will trigger. Similarly, if Sludge Strider and another artifact you control leave the battlefield at the same time, Sludge Strider's triggered ability will trigger.")
        ruling("2009-02-01", "If an artifact creature with 0 toughness enters under your control, Sludge Strider's ability will trigger a total of twice: Once when that creature enters, and once when it's put into a graveyard. Both abilities will be put on the stack after the state-based action check that puts the 0-toughness creature into the graveyard is finished.")
    }
}
