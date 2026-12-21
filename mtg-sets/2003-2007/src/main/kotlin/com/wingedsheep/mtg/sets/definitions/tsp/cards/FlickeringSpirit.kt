package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Flickering Spirit
 * {3}{W}
 * Creature — Spirit
 * 2/2
 * Flying
 * {3}{W}: Exile this creature, then return it to the battlefield under its owner's control.
 *
 * The self-blink shape shared with Aethergeode Miner and Celestial Gatekeeper: it returns as a new
 * object (counters, Auras and pending targets fall off). A token copy is exiled and doesn't return.
 */
val FlickeringSpirit = card("Flickering Spirit") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{3}{W}: Exile this creature, then return it to the battlefield under its owner's control."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{3}{W}")
        effect = Effects.Move(EffectTarget.Self, Zone.EXILE) then
            Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD)
        description = "{3}{W}: Exile this creature, then return it to the battlefield under its owner's control."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Alex Horley-Orlandelli"
        flavorText = "It disappears each time with the hope that it will not return to the same desolation it left behind."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64ef9188-737e-4cc6-b3a5-95aafddcf665.jpg?1783943255"
        ruling(
            "2006-09-25",
            "When the ability resolves, Flickering Spirit is exiled, then immediately returned to the battlefield. " +
                "It returns as a \"new\" creature. Any counters, Auras, and so on are removed. Any spells or " +
                "abilities targeting Flickering Spirit no longer target it."
        )
        ruling(
            "2007-02-01",
            "If a token copy of Flickering Spirit uses its activated ability, the token will not return to the " +
                "battlefield, because of the rule that says tokens that leave the battlefield can't return."
        )
    }
}
