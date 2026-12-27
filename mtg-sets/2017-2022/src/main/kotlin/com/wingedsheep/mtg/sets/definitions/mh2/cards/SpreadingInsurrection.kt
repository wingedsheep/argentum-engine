package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpreadingInsurrection = card("Spreading Insurrection") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of target creature you don't control until end of turn. Untap that creature. It gains haste until end of turn.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn. You may choose new targets for the copies.)"

    keywords(Keyword.STORM)

    spell {
        val x = target(TargetFilter(GameObjectFilter.Creature.youDontControl()))
        effect = Effects.GainControl(x, Duration.EndOfTurn) then
            Effects.Untap(x) then Effects.GrantKeyword(Keyword.HASTE, x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Johann Bodin"
        flavorText = "Everyone wants to be on the winning side."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1c1918b-2f7a-4cab-9547-029ebc589000.jpg?1783926838"
        ruling("2021-06-18", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2021-06-18", "Spells cast from zones other than a player's hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
        ruling("2021-06-18", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won't affect the copies.")
        ruling("2021-06-18", "The copies are put directly onto the stack. They aren't cast and won't be counted by other spells with storm cast later in the turn.")
        ruling("2021-06-18", "If a spell with storm has targets, you may choose new targets for any of the copies. You can make different choices for each copy.")
    }
}
