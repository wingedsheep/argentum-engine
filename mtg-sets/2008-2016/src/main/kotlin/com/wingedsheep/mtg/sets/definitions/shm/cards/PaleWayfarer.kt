package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Pale Wayfarer
 * {5}{W}{W}
 * Creature — Spirit Giant
 * 4/4
 *
 * {2}{W}{W}, {Q}: Target creature gains protection from the color of its controller's choice
 * until end of turn. ({Q} is the untap symbol.)
 *
 * "Its controller's choice" is [Chooser.ControllerOfTarget]: the targeted creature's controller
 * picks the color at resolution, even when that is an opponent of the Wayfarer's controller.
 */
val PaleWayfarer = card("Pale Wayfarer") {
    manaCost = "{5}{W}{W}"
    typeLine = "Creature — Spirit Giant"
    power = 4
    toughness = 4
    oracleText = "{2}{W}{W}, {Q}: Target creature gains protection from the color of its controller's choice " +
        "until end of turn. ({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}{W}"), Costs.Untap)
        val t = target(TargetFilter.Creature)
        effect = Effects.ChooseColorThen(
            Effects.GrantProtectionFromChosenColor(t),
            chooser = Chooser.ControllerOfTarget
        )
        description = "{2}{W}{W}, {Q}: Target creature gains protection from the color of its controller's choice until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Heather Hudson"
        flavorText = "As it wandered Shadowmoor, it did not remember its crime—only its shame."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f852508e-7087-42e1-ad9b-c84708e92de7.jpg?1783942766"
    }
}
