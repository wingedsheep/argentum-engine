package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val SurvivorOfTheUnseen = card("Survivor of the Unseen") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{T}: Draw two cards, then put a card from your hand on top of your library."
    power = 2
    toughness = 1

    cumulativeUpkeep(ManaCost.parse("{2}"))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            run(Effects.DrawCards(2))
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Any))
            val toTop = chooseExactly(1, from = hand, selectedLabel = "Put on top of your library")
            toLibraryTop(toTop, order = CardOrder.Preserve)
        }
        description = "{T}: Draw two cards, then put a card from your hand on top of your library."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a28c9cb-ae41-4f9c-b3f6-151ef95c81b3.jpg?1783943354"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2006-07-15", "If you don’t draw a card because all the draws were replaced (with dredge, for example), you still have to put a card from your hand on top of your library.")
    }
}
