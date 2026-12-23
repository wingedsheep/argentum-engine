package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VarchildsWarRiders = card("Varchild's War-Riders") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 4
    oracleText = "Cumulative upkeep—Have an opponent create a 1/1 red Survivor creature token. (At the beginning of " +
        "your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep " +
        "cost for each age counter on it.)\n" +
        "Trample; rampage 1 (Whenever this creature becomes blocked, it gets +1/+1 until end of turn for " +
        "each creature blocking it beyond the first.)"

    keywords(Keyword.TRAMPLE)
    rampage(1)

    cumulativeUpkeep(
        costText = "Have an opponent create a 1/1 red Survivor creature token",
        cost = Effects.Repeat(
            DynamicAmounts.countersOnSelf(CounterType.AGE),
            Effects.ChooseOpponent("Choose an opponent to create a Survivor") then
                Effects.CreateToken(
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.RED),
                    creatureTypes = setOf("Survivor"),
                    controller = EffectTarget.PlayerRef(Player.ChosenOpponent),
                )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Susan Van Camp"
        flavorText = "\"What tries to crush our spirit only strengthens our resolve.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee1d41da-aa72-434b-811f-95d4bae4ba5c.jpg?1783947174"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2007-09-16", "The rampage bonus is calculated only once per combat, when the triggered ability resolves. Adding or removing blockers later in combat won't change the bonus.")
        ruling("2004-10-04", "In a multiplayer game, you can put the Survivor tokens onto the battlefield under the control of different players.")
    }
}
