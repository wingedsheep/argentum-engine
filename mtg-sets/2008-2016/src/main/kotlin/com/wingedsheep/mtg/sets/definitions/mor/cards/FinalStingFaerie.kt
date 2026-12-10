package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Final-Sting Faerie — Morningtide #63
 * {3}{B} · Creature — Faerie Assassin · 2/2
 *
 * Flying
 * When this creature enters, destroy target creature that was dealt damage this turn.
 *
 * The target is any creature (either controller) that took damage this turn, via
 * `wasDealtDamageThisTurn()`. The trigger is mandatory: if your own creature is the only legal
 * choice, it must be targeted.
 */
val FinalStingFaerie = card("Final-Sting Faerie") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Assassin"
    power = 2
    toughness = 2
    oracleText = "Flying\nWhen this creature enters, destroy target creature that was dealt damage this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature.wasDealtDamageThisTurn())
        effect = Effects.Destroy(t)
        description = "When this creature enters, destroy target creature that was dealt damage this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Wayne Reynolds"
        flavorText = "Many heroes' last sight is a grin at the other end of a rapier."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb237de0-bf73-445f-a42b-c3da4cd35973.jpg"
        ruling(
            "2008-04-01",
            "The effect is mandatory. If you control the only creature that's been dealt damage this " +
                "turn, you must target that creature."
        )
        ruling(
            "2008-04-01",
            "The ability cares whether a creature has been dealt damage, not whether it still has " +
                "damage on it. You can target a creature that was damaged and regenerated."
        )
    }
}
