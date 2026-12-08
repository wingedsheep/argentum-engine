package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grixis Illusionist
 * {U}
 * Creature — Human Wizard
 * 1/1
 * {T}: Target land you control becomes the basic land type of your choice until end of turn.
 *
 * Same ability as Pixie Illusionist: the basic land type is chosen on resolution (ruling), after
 * the target is locked in, and [Effects.SetLandType] *replaces* the land's existing land subtypes
 * (CR 305.7) — it loses its old mana abilities and gains the chosen type's.
 */
val GrixisIllusionist = card("Grixis Illusionist") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Target land you control becomes the basic land type of your choice until end of turn."

    activatedAbility {
        val land = target(TargetFilter.Land.youControl())
        cost = AbilityCost.Tap
        effect = Effects.Pipeline {
            val landType = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = land, fromChosen = landType, duration = Duration.EndOfTurn))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Mark Tedin"
        flavorText = "\"It's simple, really. If they can't find us, they can't kill us.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48352b88-857d-4386-83c6-0e047d11c15b.jpg?1783942487"
        ruling("2009-02-01", "You choose a basic land type as the ability resolves.")
        ruling("2009-02-01", "The affected land loses its existing land types and any abilities printed on it. It becomes the chosen basic land type and now has the ability to tap to add one mana of the appropriate color. Grixis Illusionist's ability doesn't change the affected land's name or whether it's legendary or basic.")
    }
}
