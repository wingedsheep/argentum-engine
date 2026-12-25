package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Boreal Centaur
 * {1}{G}
 * Snow Creature — Centaur Warrior
 * 2/2
 *
 * {S}: This creature gets +1/+1 until end of turn. Activate only once each turn. ({S} can be paid with one mana from a snow source.)
 */
val BorealCentaur = card("Boreal Centaur") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Centaur Warrior"
    oracleText = "{S}: This creature gets +1/+1 until end of turn. Activate only once each turn. ({S} can be paid with one mana from a snow source.)"
    power = 2
    toughness = 2

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Marcelo Vignali"
        flavorText = "Those who used reindeer as beasts of burden knew to avoid the centaurs, who raged at the enslavement of their spirit-kin."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05231fa1-47b8-49aa-9393-ec4d8384c41b.jpg"
    }
}
