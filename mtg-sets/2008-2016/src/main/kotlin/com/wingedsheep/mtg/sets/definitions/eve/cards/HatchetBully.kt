package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Hatchet Bully
 * {3}{R}
 * Creature — Goblin Warrior
 * 3/3
 * {2}{R}, {T}, Put a -1/-1 counter on a creature you control: This creature deals 2 damage to any target.
 *
 * "Put a -1/-1 counter on a creature you control" is exactly the blight 1 keyword action, so the
 * cost is [Costs.Blight] — the counter may go on this creature itself.
 */
val HatchetBully = card("Hatchet Bully") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 3
    toughness = 3
    oracleText = "{2}{R}, {T}, Put a -1/-1 counter on a creature you control: " +
        "This creature deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap, Costs.Blight(1))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Paul Bonner"
        flavorText = "\"It's not much for eating, but I think we can find somethin' to do with it.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d99d1c2-3c24-47b6-97eb-ae1d8726948e.jpg?1783942683"
    }
}
