package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Carrion Thrash
 * {2}{B}{R}{G}
 * Creature — Lizard Warrior
 * 4/4
 *
 * When this creature dies, you may pay {2}. If you do, return another target creature card from
 * your graveyard to your hand.
 *
 * The target is chosen as the dies trigger goes on the stack (Carrion Thrash is already in the
 * graveyard, so `.other()` keeps it from returning itself); the {2} is offered on resolution via
 * [Effects.MayPay], matching the 2008 ruling.
 */
val CarrionThrash = card("Carrion Thrash") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Creature — Lizard Warrior"
    power = 4
    toughness = 4
    oracleText = "When this creature dies, you may pay {2}. If you do, return another target creature card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val creature = target(TargetFilter.CreatureInYourGraveyard.other())
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.ReturnToHand(creature))
        description = "When this creature dies, you may pay {2}. If you do, return another target creature card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "162"
        artist = "Jaime Jones"
        flavorText = "Viashino hunt in gangs called thrashes. Not all thrashes hunt the freshest game."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f14c7b9e-eb80-4842-8aa3-1d0c46d9677e.jpg?1783942547"
        ruling("2008-10-01", "You choose a target when the ability triggers. You decide whether to pay {2} when the ability resolves.")
        ruling("2008-10-01", "If Carrion Thrash and another creature are put into a graveyard from the battlefield at the same time, you may target the other creature with Carrion Thrash's ability.")
    }
}
