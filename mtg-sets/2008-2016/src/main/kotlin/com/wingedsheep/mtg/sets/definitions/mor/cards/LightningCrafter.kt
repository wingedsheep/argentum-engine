package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.champion
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Lightning Crafter — Morningtide #93
 * {3}{R} · Creature — Goblin Shaman · 3/3
 *
 * Champion a Goblin or Shaman
 * {T}: This creature deals 3 damage to any target.
 *
 * The two-noun quality is the general [champion] overload over a permanent filter matching either
 * subtype (CR 109.2: a bare tribal noun reads as a permanent of that type).
 */
val LightningCrafter = card("Lightning Crafter") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 3
    toughness = 3
    oracleText = "Champion a Goblin or Shaman (When this enters, sacrifice it unless you exile another " +
        "Goblin or Shaman you control. When this leaves the battlefield, that card returns to the " +
        "battlefield.)\n{T}: This creature deals 3 damage to any target."

    champion(
        quality = GameObjectFilter.Permanent.withAnySubtype("Goblin", "Shaman"),
        qualityDescription = "a Goblin or Shaman"
    )

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f68f5ac9-0345-4052-9f93-d9f7afc66932.jpg?1783942786"
    }
}
