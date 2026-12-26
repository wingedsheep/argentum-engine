package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Wishmonger = card("Wishmonger") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Unicorn Monger"
    power = 3
    toughness = 3
    oracleText = "{2}: Target creature gains protection from the color of its controller's choice until end of " +
        "turn. Any player may activate this ability."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature)
        effect = Effects.ChooseColorThen(
            then = Effects.GrantProtectionFromChosenColor(t),
            chooser = Chooser.ControllerOfTarget
        )
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Heather Hudson"
        flavorText = "\"It's not what you ask for, but how you ask for it.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a0d8834-109e-4235-a145-75edc43da0ec.jpg?1783945972"
    }
}
