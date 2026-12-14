package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Magus of the Tabernacle — Planar Chaos #8
 * {3}{W} · Creature — Human Wizard · 2/6
 *
 * All creatures have "At the beginning of your upkeep, sacrifice this creature unless you pay {1}."
 *
 * The Tabernacle at Pendrell Vale's shape, with a sacrifice instead of a destroy: every creature,
 * the Magus included, carries its own trigger, so it fires on its controller's upkeep and that
 * player pays or sacrifices.
 */
val MagusOfTheTabernacle = card("Magus of the Tabernacle") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 6
    oracleText = "All creatures have \"At the beginning of your upkeep, sacrifice this creature unless you pay {1}.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.PayOrSuffer(
                    cost = Costs.pay.Mana("{1}"),
                    suffer = Effects.SacrificeTarget(EffectTarget.Self),
                    consequenceDescription = "sacrifice this creature",
                ),
                descriptionOverride = "At the beginning of your upkeep, sacrifice this creature unless you pay {1}.",
            ),
            filter = GroupFilter.AllCreatures,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Randy Gallegos"
        flavorText = "The Tabernacle's disciples channel the emanations from Pendrell Vale, spreading its paradoxical demand to be both worshipped and left alone."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd520f8c-93fb-4cf3-8dd5-d05abbd86c74.jpg?1783943169"
    }
}
