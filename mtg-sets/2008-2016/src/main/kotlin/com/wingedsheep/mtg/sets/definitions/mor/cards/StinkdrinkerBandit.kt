package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stinkdrinker Bandit
 * {3}{B}
 * Creature — Goblin Rogue
 * 2/1
 * Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)
 * Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1 until end of turn.
 *
 * The trigger fans out once per unblocked Rogue you control — the Bandit itself included — with
 * that Rogue as the triggering entity, so "it" is the unblocked attacker (CR 509.3g).
 */
val StinkdrinkerBandit = card("Stinkdrinker Bandit") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Rogue"
    power = 2
    toughness = 1
    oracleText = "Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)\n" +
        "Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1 until end of turn."

    keywordAbility(KeywordAbility.prowl("{1}{B}"))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Rogue").youControl()).attacksAndIsntBlocked()
        effect = Effects.ModifyStats(2, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Brandon Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d9818ad-db8d-41e2-945f-a8b487c2df76.jpg?1783942788"
    }
}
