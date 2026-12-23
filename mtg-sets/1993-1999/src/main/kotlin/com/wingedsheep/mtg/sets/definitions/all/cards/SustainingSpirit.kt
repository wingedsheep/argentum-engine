package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.LifeLossFloor
import com.wingedsheep.sdk.scripting.references.Player

val SustainingSpirit = card("Sustaining Spirit") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Spirit"
    power = 0
    toughness = 3
    oracleText = "Cumulative upkeep {1}{W} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Damage that would reduce your life total to less than 1 reduces it to 1 instead."

    cumulativeUpkeep(ManaCost.parse("{1}{W}"))

    replacementEffect(
        LifeLossFloor(
            floor = 1,
            appliesTo = EventPattern.LifeLossEvent(player = Player.You)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Rebecca Guay"
        flavorText = "\"Faith is our greatest protector.\"\n—Halvor Arensson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9ecf91a-9ce1-44a1-8859-7163d32cfba6.jpg?1783947198"
        ruling("2008-10-01", "Sustaining Spirit won’t prevent you from losing the game if your life total is 0 or less or some other effect causes you to lose the game.")
        ruling("2008-10-01", "The second ability is not a prevention effect. It stops unpreventable damage from reducing your life total below 1.")
        ruling("2008-10-01", "The ability doesn’t change how much damage is dealt; it just changes how much life that damage makes you lose. An effect such as Spirit Link will see the full amount of damage being dealt.")
        ruling("2008-10-01", "If an effect asks you to pay life, you can’t pay more life than you have.")
        ruling("2008-10-01", "The second ability applies only if your life total is being reduced by damage. Other effects or costs (such as “lose 1 life” or “pay 1 life”) can reduce your life total below 1 as normal.")
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2004-10-04", "Does not affect damage if you are already at zero or negative life. You still take it all.")
    }
}
