package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Crumbling Colossus (Magic 2012 #204)
 * {5}
 * Artifact Creature — Golem
 * 7 / 4
 *
 * Trample
 * When this creature attacks, sacrifice it at end of combat.
 *
 * The attack trigger sets up a delayed end-of-combat trigger whose [SacrificeSelfEffect] sacrifices
 * the source — the same shape as Runaway Carriage, minus the blocks half.
 */
val CrumblingColossus = card("Crumbling Colossus") {
    manaCost = "{5}"
    typeLine = "Artifact Creature — Golem"
    power = 7
    toughness = 4
    oracleText = "Trample\n" +
        "When this creature attacks, sacrifice it at end of combat."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "204"
        artist = "Michael C. Hayes"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b09afa3b-c172-4cd7-b605-bacbfbd07c24.jpg?1783941053"
        ruling(
            "2011-09-22",
            "If another player controls Crumbling Colossus when its ability tries to resolve, you'll be unable to sacrifice it. It will simply remain on the battlefield."
        )
    }
}
