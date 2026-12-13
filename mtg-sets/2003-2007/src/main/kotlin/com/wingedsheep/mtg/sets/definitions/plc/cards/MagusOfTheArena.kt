package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Magus of the Arena
 * {4}{R}{R}
 * Creature — Human Wizard
 * 5/5
 * {3}, {T}: Tap target creature you control and target creature of an opponent's choice they control.
 * Those creatures fight each other. (Each deals damage equal to its power to the other.)
 */
val MagusOfTheArena = card("Magus of the Arena") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 5
    toughness = 5
    oracleText = "{3}, {T}: Tap target creature you control and target creature of an opponent's choice " +
        "they control. Those creatures fight each other. (Each deals damage equal to its power to the other.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val mine = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
        effect = Effects.Tap(mine) then Effects.Tap(theirs) then Effects.Fight(mine, theirs)
        description = "{3}, {T}: Tap target creature you control and target creature of an opponent's choice " +
            "they control. Those creatures fight each other."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Thomas M. Baxa"
        flavorText = "The magus still hears the roar of the crowds. They're gone, but the will to compete remains."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d28af8d4-98e8-48aa-9697-49c94dfabedb.jpg?1783943146"
        ruling("2007-02-01", "Magus of the Arena's controller always chooses their creature first.")
        ruling(
            "2007-02-01",
            "If either target leaves the battlefield before the ability resolves, the ability taps the remaining " +
                "target, but no damage is dealt. If both targets leave the battlefield, the ability doesn't resolve."
        )
        ruling(
            "2007-02-01",
            "Tapped creatures can be targeted. Tapping them again will do nothing, but they'll still deal damage."
        )
        ruling(
            "2007-02-01",
            "If an effect changes the targets of this ability, the second target can be changed to any creature " +
                "the chosen opponent controls. The choice of opponent can't be changed."
        )
    }
}
