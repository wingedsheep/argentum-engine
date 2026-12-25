package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TromellSeymoursButler = card("Tromell, Seymour's Butler") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elf Advisor"
    power = 2
    toughness = 3
    oracleText = "Each other nontoken creature you control enters with an additional +1/+1 counter on it.\n" +
        "{1}, {T}: Proliferate X times, where X is the number of nontoken creatures you control that " +
        "entered this turn. (To proliferate, choose any number of permanents and/or players, then give " +
        "each another counter of each kind already there.)"

    replacementEffect(
        EntersWithCounters(
            count = 1, otherOnly = true,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.nontoken().youControl(),
                to = Zone.BATTLEFIELD
            )
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.Repeat(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.nontoken().enteredThisTurn()).count(),
            Effects.Proliferate())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Kotetsu Kinoshita"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f4f6de2-1c3d-4f3b-b999-70879f9cbb26.jpg?1783906349"
        ruling("2025-06-06", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2025-06-06", "You don't have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2025-06-06", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2025-06-06", "If you proliferate multiple times, you don't have to choose the same set of players and/or permanents to get additional counters each time.")
        ruling("2025-06-06", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2025-06-06", "While proliferating multiple times, players can't respond between proliferating the first time and proliferating the second time, and so on.")
        ruling("2025-06-06", "The value of X is determined only once, as Tromell's last ability resolves. To determine that value, look at the nontoken creatures you control and count each one that entered this turn. It doesn't matter if they were creatures when they entered or who controlled them when they entered.")
    }
}
