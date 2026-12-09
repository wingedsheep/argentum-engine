package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Groundling Pouncer
 * {1}{G/U}
 * Creature — Faerie
 * 2/1
 * {G/U}: This creature gets +1/+3 and gains flying until end of turn. Activate only once each
 * turn and only if an opponent controls a creature with flying.
 *
 * The flier check is an activation restriction, so it is asked only as the ability is
 * activated — the pump still resolves if the opposing fliers leave in response (2008-08-01 ruling).
 */
val GroundlingPouncer = card("Groundling Pouncer") {
    manaCost = "{1}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Faerie"
    power = 2
    toughness = 1
    oracleText = "{G/U}: This creature gets +1/+3 and gains flying until end of turn. " +
        "Activate only once each turn and only if an opponent controls a creature with flying."

    activatedAbility {
        cost = Costs.Mana("{G/U}")
        effect = Effects.ModifyStats(1, 3, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
        restrictions = listOf(
            ActivationRestriction.OncePerTurn,
            ActivationRestriction.OnlyIfCondition(
                Conditions.OpponentControls(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
            ),
        )
        description = "{G/U}: This creature gets +1/+3 and gains flying until end of turn. " +
            "Activate only once each turn and only if an opponent controls a creature with flying."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Richard Whitters"
        flavorText = "Endry was determined to teach his groundlings a few winged-faerie tricks."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57e7056e-42b9-436a-8302-fcbfa0abd84f.jpg?1783942660"
        ruling("2008-08-01", "It matters that an opponent controls a creature with flying only as you activate this ability. Once you've activated it, Groundling Pouncer will still get +1/+3 and gain flying, even if all of your opponents' creatures with flying leave the battlefield in response to the ability or after the ability resolves.")
    }
}
