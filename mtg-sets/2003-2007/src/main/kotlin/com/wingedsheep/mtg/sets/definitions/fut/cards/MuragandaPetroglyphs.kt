package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Muraganda Petroglyphs
 * {3}{G}
 * Enchantment
 * Creatures with no abilities get +2/+2.
 */
val MuragandaPetroglyphs = card("Muraganda Petroglyphs") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures with no abilities get +2/+2."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(Filters.CreatureWithNoAbilities))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Scott Altmann"
        flavorText = "Some mages forsake their scrolls and libraries to learn at the feet of ancient trees and sacred stones."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4091524c-569c-4668-b18a-7f869b1169f3.jpg?1783943095"
        ruling("2021-03-19", "Any text on a creature is an ability, even if that text isn't currently applicable (such as a cycling ability of a creature).")
        ruling("2021-03-19", "If a land with a basic land type becomes a creature, the intrinsic mana ability it has stops Muraganda Petroglyphs from applying to it.")
        ruling("2021-03-19", "If an effect says that an affected creature \"has\" or \"gains\" an ability, Muraganda Petroglyphs won't apply to that creature because it has gained an ability. If an effect simply says that something is true of an affected creature (such as \"target creature can't be blocked this turn\") then that effect isn't causing the creature to gain an ability.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature with no abilities may become lethal if that creature gains an ability or Muraganda Petroglyphs leaves the battlefield during that turn.")
    }
}
