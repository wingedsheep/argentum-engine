package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BarbarianGuides = card("Barbarian Guides") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 1
    toughness = 2
    oracleText = "{2}{R}, {T}: Choose a land type. Target creature you control gains snow landwalk of the chosen " +
        "type until end of turn. Return that creature to its owner's hand at the beginning of the next end " +
        "step. (It can't be blocked as long as defending player controls a snow land of that type.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.LAND_TYPE)
            run(Effects.GrantStaticAbility(
                CantBeBlockedIfDefenderControls(
                    GameObjectFilter.Land.snow().withSubtypeFromVariable(type),
                    landwalk = true
                ),
                creature
            ))
        } then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.ReturnToHand(creature)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "174"
        artist = "Richard Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe65a045-dacb-4392-bcb6-843394ef98c9.jpg?1783947492"
        ruling("2014-02-01", "You choose a land subtype, and if the defending player controls any snow lands with that subtype, the targeted creature can’t be blocked.")
    }
}
