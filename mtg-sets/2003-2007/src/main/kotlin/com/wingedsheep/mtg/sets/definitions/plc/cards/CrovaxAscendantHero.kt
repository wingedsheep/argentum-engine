package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Crovax, Ascendant Hero — Planar Chaos #3
 * {4}{W}{W} · Legendary Creature — Human Noble · 4/4
 *
 * Other white creatures get +1/+1.
 * Nonwhite creatures get -1/-1.
 * Pay 2 life: Return Crovax to its owner's hand.
 *
 * The mirror of Ascendant Evincar. Only the +1/+1 says "other": a Crovax that stops being white
 * gives itself -1/-1.
 */
val CrovaxAscendantHero = card("Crovax, Ascendant Hero") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Noble"
    power = 4
    toughness = 4
    oracleText = "Other white creatures get +1/+1.\n" +
        "Nonwhite creatures get -1/-1.\n" +
        "Pay 2 life: Return Crovax to its owner's hand."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE), excludeSelf = true)
        )
    }

    staticAbility {
        ability = ModifyStats(
            powerBonus = -1,
            toughnessBonus = -1,
            filter = GroupFilter(GameObjectFilter.Creature.notColor(Color.WHITE))
        )
    }

    activatedAbility {
        cost = Costs.PayLife(2)
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
        description = "Pay 2 life: Return Crovax to its owner's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Pete Venters"
        flavorText = "Crovax was destined for an angel's curse, but one warped timeline saw the noble redeemed."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63049fe4-de25-4606-a271-4ccb1b8298f1.jpg?1783943171"
        ruling(
            "2021-03-19",
            "If Crovax, Ascendant Hero stops being white, it gives itself -1/-1."
        )
        ruling(
            "2021-03-19",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, " +
                "nonlethal damage dealt to white creatures may become lethal if Crovax leaves the battlefield " +
                "during that turn, and nonlethal damage dealt to nonwhite creatures may become lethal if " +
                "Crovax enters the battlefield during that turn."
        )
        ruling(
            "2021-03-19",
            "Crovax's last ability can be activated only while it's on the battlefield."
        )
    }
}
