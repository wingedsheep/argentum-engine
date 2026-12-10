package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Whimwader
 * {4}{U}
 * Creature — Elemental
 * 6/4
 * This creature can't attack unless defending player controls a blue permanent.
 *
 * The Godhunter Octopus restriction with a colour filter: [Player.DefendingPlayer] is bound to the
 * player each attacker is declared against, and the colour check reads projected state.
 */
val Whimwader = card("Whimwader") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 4
    oracleText = "This creature can't attack unless defending player controls a blue permanent."

    staticAbility {
        ability = CantAttackUnless(
            Exists(
                Player.DefendingPlayer,
                Zone.BATTLEFIELD,
                GameObjectFilter.Permanent.withColor(Color.BLUE)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Jeff Easley"
        flavorText = "\"Thought? Deceit? Progress? Now you're just making it hungry.\"\n—Abral, kithkin alchemist"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b10e1d8b-edae-4b5e-b897-2c0a307e650c.jpg?1783942757"
    }
}
