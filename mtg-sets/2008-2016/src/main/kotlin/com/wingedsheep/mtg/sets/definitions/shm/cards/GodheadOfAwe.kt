package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Godhead of Awe
 * {W/U}{W/U}{W/U}{W/U}{W/U}
 * Creature — Spirit Avatar
 * 4/4
 * Flying
 * Other creatures have base power and toughness 1/1.
 *
 * Layer 7b set-base P/T over every other creature, ordered by timestamp against other 7b effects;
 * modifiers (layer 7c) and counters still apply on top. Two Godheads make each other 1/1.
 */
val GodheadOfAwe = card("Godhead of Awe") {
    manaCost = "{W/U}{W/U}{W/U}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit Avatar"
    power = 4
    toughness = 4
    oracleText = "Flying\nOther creatures have base power and toughness 1/1."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = SetBasePowerToughnessStatic(1, 1, GroupFilter.AllOtherCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Mark Zug"
        flavorText = "\"What she saw crawling upon this world repulsed her. Yet she could not tear her gaze away.\"\n—The Seer's Parables"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e34d294-c0ec-4e3c-a731-31b7a29c59b4.jpg?1783942737"
        ruling("2009-10-01", "Godhead of Awe's ability overwrites other effects that set a creature's power and toughness to specific values only if those effects existed before the Godhead entered. It will not overwrite effects that modify power or toughness (whether from a static ability, counters, or a resolved spell or ability), nor will it overwrite effects that set power and toughness which come into existence after the Godhead enters. Effects that switch the creature's power and toughness are always applied after any other power or toughness changing effects, including that of the Godhead.")
        ruling("2008-05-01", "This doesn't cause creatures to lose their abilities.")
        ruling("2008-05-01", "If two Godheads of Awe are on the battlefield, they'll each make the other one 1/1.")
    }
}
