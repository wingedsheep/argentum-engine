package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Eternity Vessel
 * {6}
 * Artifact
 *
 * This artifact enters with X charge counters on it, where X is your life total.
 * Landfall — Whenever a land you control enters, you may have your life total become the number of
 * charge counters on this artifact.
 *
 * The counters are an [EntersWithDynamicCounters] replacement reading the controller's life total as
 * the artifact enters. The landfall trigger reads the charge counters on resolution (they may have
 * changed since it entered) and sets the life total, which gains or loses the difference.
 */
val EternityVessel = card("Eternity Vessel") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters with X charge counters on it, where X is your life total.\n" +
        "Landfall — Whenever a land you control enters, you may have your life total become the number " +
        "of charge counters on this artifact."

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.CHARGE,
            count = DynamicAmounts.lifeTotal(Player.You)
        )
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        effect = Effects.SetLifeTotal(DynamicAmounts.countersOnSelf(CounterType.CHARGE), EffectTarget.Controller)
        description = "Landfall — Whenever a land you control enters, you may have your life total become " +
            "the number of charge counters on this artifact."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "200"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9222e18-41b3-423f-8715-305a0d8fd410.jpg?1783942127"
        ruling(
            "2009-10-01",
            "Eternity Vessel's landfall ability cares only about how many charge counters are on it, not what " +
                "its controller's life total was as it entered. The number of charge counters may be changed " +
                "by other spells and abilities."
        )
        ruling(
            "2009-10-01",
            "For your life total to become the number of charge counters on Eternity Vessel, you actually gain " +
                "or lose the necessary amount of life. For example, if your life total is 4 when Eternity " +
                "Vessel's landfall ability resolves and Eternity Vessel has 12 charge counters on it, the " +
                "ability will cause you to gain 8 life. Other cards that interact with life gain or life loss " +
                "will interact with this effect accordingly."
        )
    }
}
