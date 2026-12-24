package com.wingedsheep.mtg.sets.definitions.tsb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Arena — Time Spiral Timeshifted #117
 * Land
 *
 * {3}, {T}: Tap target creature you control and target creature of an opponent's choice they control.
 * Those creatures fight each other. (Each deals damage equal to its power to the other.)
 *
 * The opponent's creature is still a target of this ability: the activating player names an opponent,
 * and that opponent picks among their own creatures ([TargetChooser.ControllingOpponent], as on Magus
 * of the Arena). If one of the two is illegal on resolution the other is still tapped, and nothing
 * fights.
 *
 * Canonical here because Time Spiral Timeshifted is the first non-promo printing (the 1994 HarperPrism
 * card was a book insert).
 */
val Arena = card("Arena") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{3}, {T}: Tap target creature you control and target creature of an opponent's choice they " +
        "control. Those creatures fight each other. (Each deals damage equal to its power to the other.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val mine = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
        effect = Effects.Tap(mine) then Effects.Tap(theirs) then Effects.Fight(mine, theirs)
        description = "{3}, {T}: Tap target creature you control and target creature of an opponent's choice " +
            "they control. Those creatures fight each other."
    }

    metadata {
        rarity = Rarity.SPECIAL
        collectorNumber = "117"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5b7afa9-e07a-4a84-a41f-7a8bc5c1d274.jpg?1783943260"
        ruling(
            "2006-09-25",
            "If either target is illegal at the time the ability resolves (whether because it has left the " +
                "battlefield, because it has gained Shroud or Protection, or for any other reason), the ability " +
                "taps the remaining target, but no damage is dealt. If both targets are illegal, the ability " +
                "doesn't resolve."
        )
        ruling(
            "2004-10-04",
            "The power of the creatures when the effect resolves is used to determine how much damage is " +
                "done."
        )
        ruling(
            "2004-10-04",
            "In multiplayer games, you can choose a different opposing player each time it the ability is " +
                "activated."
        )
        ruling(
            "2004-10-04",
            "Either or both creatures can be tapped prior to using the ability and it still works."
        )
    }
}
