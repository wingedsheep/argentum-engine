package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Karrthus, Tyrant of Jund — Alara Reborn #117 (canonical printing)
 * {4}{B}{R}{G} · Legendary Creature — Dragon 7/7
 *
 * Flying, haste
 * When Karrthus enters, gain control of all Dragons, then untap all Dragons.
 * Other Dragon creatures you control have haste.
 *
 * "All Dragons" is the bare creature-type noun — every Dragon permanent, not only creatures. The
 * control change is permanent; the untap hits every Dragon, including ones you already controlled.
 */
val KarrthusTyrantOfJund = card("Karrthus, Tyrant of Jund") {
    manaCost = "{4}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Dragon"
    power = 7
    toughness = 7
    oracleText = "Flying, haste\n" +
        "When Karrthus enters, gain control of all Dragons, then untap all Dragons.\n" +
        "Other Dragon creatures you control have haste."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter.allPermanentsWithSubtype(Subtype.DRAGON.value),
            Effects.GainControl(EffectTarget.IterationEntity, Duration.Permanent)
        ) then Effects.ForEachInGroup(
            GroupFilter.allPermanentsWithSubtype(Subtype.DRAGON.value),
            Effects.Untap(EffectTarget.IterationEntity)
        )
        description = "When Karrthus enters, gain control of all Dragons, then untap all Dragons."
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.HASTE,
            GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.DRAGON).youControl(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "117"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7956a90f-e27b-4d5a-bc23-70e878b2dfeb.jpg?1783942417"
        ruling(
            "2020-08-07",
            "When the triggered ability resolves, you'll untap all Dragons, including the ones you already control."
        )
        ruling(
            "2020-08-07",
            "The control-change effect of Karrthus's triggered ability lasts indefinitely. It doesn't wear off " +
                "during the cleanup step, and it doesn't expire if Karrthus leaves the battlefield. In a " +
                "multiplayer game, it does expire if you leave the game."
        )
    }
}
