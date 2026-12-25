package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Snow landwalk has no keyword of its own (only the typed snow landwalks do), so it is the defender-relative
 * evasion static flagged as landwalk.
 */
val ZombieMusher = card("Zombie Musher") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Snow Creature — Zombie"
    power = 2
    toughness = 3
    oracleText = "Snow landwalk (This creature can't be blocked as long as defending player controls a snow land.)\n" +
        "{S}: Regenerate this creature. ({S} can be paid with one mana from a snow source.)"

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(GameObjectFilter.Land.snow(), landwalk = true)
    }

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Kev Walker"
        flavorText = "The World Spell thawed their icy graves, promising rest in soft, quiet earth at last. But Heidar called them to duty for a twisted cause."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51cf9ade-1c3d-4104-98fa-3c6a8cccc088.jpg?1783943344"
    }
}
