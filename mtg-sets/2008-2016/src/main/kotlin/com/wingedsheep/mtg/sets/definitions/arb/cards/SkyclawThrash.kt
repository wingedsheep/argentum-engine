package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Skyclaw Thrash
 * {3}{U}{R}
 * Artifact Creature — Lizard Warrior
 * 4/4
 * Whenever this creature attacks, flip a coin. If you win the flip, this creature gets +1/+1 and
 * gains flying until end of turn.
 */
val SkyclawThrash = card("Skyclaw Thrash") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Artifact Creature — Lizard Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, flip a coin. If you win the flip, this creature " +
        "gets +1/+1 and gains flying until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.FlipCoin(
            wonEffect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
                Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Jaime Jones"
        flavorText = "Their newfound wings shined elegantly and functioned partially."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fafde9c4-57c0-4ae5-a4db-38aae434ddcd.jpg?1783942423"
        ruling("2009-05-01", "If you lose the flip, nothing happens. Skyclaw Thrash continues to attack as normal.")
    }
}
