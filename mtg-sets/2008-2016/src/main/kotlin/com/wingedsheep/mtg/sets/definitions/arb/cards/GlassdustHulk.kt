package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Glassdust Hulk — Alara Reborn #7 (canonical printing)
 * {3}{W}{U} · Artifact Creature — Golem · 3/4
 *
 * Whenever another artifact you control enters, this creature gets +1/+1 until end of turn and
 * can't be blocked this turn.
 * Cycling {W/U}
 *
 * Glaze Fiend's "another artifact you control enters" trigger (the Hulk is itself an artifact, so
 * `Triggers.another` excludes its own entry) driving Kappa Cannoneer's end-of-turn
 * CANT_BE_BLOCKED grant. Each trigger stacks its own floating +1/+1. Granting unblockability after
 * blockers are declared doesn't remove an existing blocker (2020-08-07 ruling).
 */
val GlassdustHulk = card("Glassdust Hulk") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 4
    oracleText = "Whenever another artifact you control enters, this creature gets +1/+1 until end of turn " +
        "and can't be blocked this turn.\n" +
        "Cycling {W/U} ({W/U}, Discard this card: Draw a card.)"

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact.youControl()).enters()
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.cycling("{W/U}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/397e6ff5-f5ee-4963-9942-4aa25f5eb64a.jpg?1783942442"
        ruling(
            "2020-08-07",
            "Once a creature has blocked Glassdust Hulk, resolving its triggered ability won't cause it to become unblocked."
        )
    }
}
