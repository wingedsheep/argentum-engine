package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Knotvine Paladin
 * {G}{W}
 * Creature — Human Knight
 * 2/2
 * Whenever this creature attacks, it gets +1/+1 until end of turn for each untapped creature you control.
 *
 * The count is taken as the trigger resolves and locked in — by then the other attackers
 * (and the Paladin itself) are tapped unless they have vigilance.
 */
val KnotvinePaladin = card("Knotvine Paladin") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, it gets +1/+1 until end of turn for each untapped creature you control."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val untappedCreatures =
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.untapped()).count()
        effect = Effects.ModifyStats(untappedCreatures, untappedCreatures, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Matt Stewart"
        flavorText = "\"He is part of a new breed of guardian, one who embraces the best of both his world and ours.\"\n—Mayael the Anima"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a715673f-77f1-46d6-91ae-01fb3af54760.jpg?1783942427"
        ruling(
            "2009-05-01",
            "The number of untapped creatures you control is counted as the ability resolves, and the bonus is locked in at that time. By this point, other attacking creatures will already be tapped (unless they have vigilance)."
        )
    }
}
