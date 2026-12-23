package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spectral Force
 * {3}{G}{G}
 * Creature — Elemental Spirit
 * 8/8
 * Trample
 * Whenever this creature attacks, if defending player controls no black permanents, it doesn't untap
 * during your next untap step.
 *
 * The hold is on the ability controller's next untap step, not the creature's controller's, so it is
 * a locked [Effects.SkipUntap] rather than a lasting "doesn't untap" on the creature.
 */
val SpectralForce = card("Spectral Force") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Spirit"
    power = 8
    toughness = 8
    oracleText = "Trample\n" +
        "Whenever this creature attacks, if defending player controls no black permanents, it doesn't untap " +
        "during your next untap step."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.count(
                Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Permanent.withColor(Color.BLACK)
            ),
            ComparisonOperator.EQ, 0
        )
        effect = Effects.SkipUntap(
            EffectTarget.Controller, GameObjectFilter.Any.sourceItself(), lockedAtResolution = true
        )
        description = "Whenever this creature attacks, if defending player controls no black permanents, it " +
            "doesn't untap during your next untap step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Dan Murayama Scott"
        flavorText = "\"The spirits of old have not left us unguarded.\"\n—Uros, Pendelhaven elder"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7dff1c4-6297-46f6-9c70-544c67319dd0.jpg?1783943208"
        ruling("2007-05-01", "\"Your next untap…\" refers to the player who controls Spectral Force when the triggered ability resolves. That means if it's temporarily stolen (such as with Word of Seizing) and attacked with, it will untap in its previous controller's untap step.")
    }
}
