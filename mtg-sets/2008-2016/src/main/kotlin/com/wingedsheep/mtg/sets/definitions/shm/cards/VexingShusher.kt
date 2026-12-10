package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vexing Shusher
 * {R/G}{R/G}
 * Creature — Goblin Shaman
 * 2/2
 * This spell can't be countered.
 * {R/G}: Target spell can't be countered.
 *
 * The activated ability is [Effects.MakeSpellUncounterable] over a spell target: the protection
 * sits on that stack object, so it lasts until the spell leaves the stack — it can't be countered
 * even by a counterspell cast later in the same chain, and a spell bounced and recast is fresh.
 * Activating it in response to a counterspell protects the spell, since the ability resolves first.
 */
val VexingShusher = card("Vexing Shusher") {
    manaCost = "{R/G}{R/G}"
    colorIdentity = "RG"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 2
    oracleText = "This spell can't be countered.\n{R/G}: Target spell can't be countered."

    cantBeCountered = true

    activatedAbility {
        cost = Costs.Mana("{R/G}")
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.MakeSpellUncounterable(spell)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "222"
        artist = "Cyril Van Der Haegen"
        flavorText = "The stench of bloodcap mushrooms on the breath is enough to ward off even the most " +
            "potent magics, especially when combined with a special chant: \"Hushhh.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae04d776-c9e3-4ff7-998d-d264754d61db.jpg?1783942719"
    }
}
