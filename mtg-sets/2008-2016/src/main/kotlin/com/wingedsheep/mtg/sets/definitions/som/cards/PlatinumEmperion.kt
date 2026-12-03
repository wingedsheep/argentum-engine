package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PlayersCantLoseLife
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Platinum Emperion
 * {8}
 * Artifact Creature — Golem
 * 8/8
 * Your life total can't change. (You can't gain or lose life. You can't pay any amount of life
 * except 0.)
 *
 * "Can't change" is both halves (CR 119.7–8): a `PreventLifeGain` prohibition on its controller's
 * gains and a [PlayersCantLoseLife] static on their losses — the latter also makes any life
 * payment above 0 unpayable. Both follow the Emperion's current controller.
 */
val PlatinumEmperion = card("Platinum Emperion") {
    manaCost = "{8}"
    typeLine = "Artifact Creature — Golem"
    power = 8
    toughness = 8
    oracleText = "Your life total can't change. (You can't gain or lose life. You can't pay any amount of life except 0.)"

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.You)))
    staticAbility { ability = PlayersCantLoseLife(affected = Player.You) }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "193"
        artist = "Chris Rahn"
        flavorText = "It ignores such insignificant forces as time, entropy, and death."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7919474-db2b-441a-b368-9e430ddf70ab.jpg?1783941699"
    }
}
