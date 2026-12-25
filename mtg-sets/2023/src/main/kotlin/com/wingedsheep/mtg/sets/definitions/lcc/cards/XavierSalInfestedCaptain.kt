package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val XavierSalInfestedCaptain = card("Xavier Sal, Infested Captain") {
    manaCost = "{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Human Fungus Pirate"
    power = 3
    toughness = 3
    oracleText = "{T}, Remove a counter from another permanent you control: Populate. Activate only as a sorcery. " +
        "(Create a token that's a copy of a creature token you control.)\n" +
        "{T}, Sacrifice another creature: Proliferate. Activate only as a sorcery. (Choose any number of " +
        "permanents and/or players, then give each another counter of each kind already there.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounters(filter = GameObjectFilter.Permanent.notSourceItself()))
        effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token())
        timing = TimingRule.SorcerySpeed
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.Proliferate()
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Bryan Sola"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94a420c2-b1a8-4a98-a2a5-7f949d3081bc.jpg?1783913931"
        ruling("2023-11-10", "To proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2023-11-10", "An ability that triggers \"Whenever you proliferate\" triggers even if you chose no permanents or players while doing so.")
        ruling("2023-11-10", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2023-11-10", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2023-11-10", "You don't have to choose every permanent or player that has a counter, only the ones you want to add another counter to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
    }
}
