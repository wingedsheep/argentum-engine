package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Saffi Eriksdotter — {G}{W} Legendary Creature — Human Scout 2/2
 *
 * A card always goes to its owner's graveyard and its owner never changes, so "put into your
 * graveyard" is settled as the ability resolves: the watcher is only created for a creature you own.
 * (A watched-creature trigger matches the object alone and ignores its own filter.) For the same
 * reason the default return, under the owner's control, is a return under yours.
 */
val SaffiEriksdotter = card("Saffi Eriksdotter") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Legendary Creature — Human Scout"
    power = 2
    toughness = 2
    oracleText = "Sacrifice Saffi Eriksdotter: When target creature is put into your graveyard this turn, " +
        "return that card to the battlefield."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(GameObjectFilter.Any.ownedByYou(), creature),
            then = Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dies(),
                watchedTarget = creature,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.EndOfTurn,
                effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            ),
        )
        description = "Sacrifice Saffi Eriksdotter: When target creature is put into your graveyard this turn, " +
            "return that card to the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "245"
        artist = "Christopher Moeller"
        flavorText = "In the blink of an eye, she strode from deep snow to dusty waste. From the crease of " +
            "light behind her, a voice rang hollow: \"Saffi, wait for me . . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c34bb91e-138b-4491-bb2d-5df2cd272bf0.jpg?1783943201"
        ruling("2021-03-19", "Saffi can be the target of its own ability. In this case, the ability won't resolve because its target is illegal, so Saffi won't be returned to the battlefield, but any abilities that check when or if a creature dies will see that it died.")
        ruling("2021-03-19", "Saffi's effect works only once. If the target creature dies and is then returned to the battlefield, it's considered to be a new creature. If that new creature dies, it won't come back.")
    }
}
