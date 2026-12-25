package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RasputinTheOneiromancer = card("Rasputin, the Oneiromancer") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Wizard"
    power = 4
    toughness = 1
    oracleText = "When Rasputin enters, put a dream counter on it for each opponent you have. Each opponent creates " +
        "a 1/1 red Goblin creature token.\n" +
        "{T}, Remove one or more dream counters from Rasputin: Add that much {C}.\n" +
        "{T}, Remove a dream counter from Rasputin: Create a 2/2 white Knight creature token with " +
        "protection from red."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddDynamicCounters(CounterType.DREAM, DynamicAmounts.playerCount(), EffectTarget.Self) then
            Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Goblin"),
            colors = setOf(Color.RED),
            controller = EffectTarget.PlayerRef(Player.EachOpponent),
                imageUri = "https://cards.scryfall.io/normal/front/1/2/128511d0-bc4c-48d9-9e8e-9c7c945cfaeb.jpg?1783921128"
            )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(CounterType.DREAM, self = true))
        effect = Effects.AddColorlessMana(DynamicAmounts.xValue())
        minimumXValue = 1
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.DREAM))
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Knight"),
            colors = setOf(Color.WHITE),
            staticAbilities = listOf(GrantProtection(Color.RED, GroupFilter.source())),
            imageUri = "https://cards.scryfall.io/normal/front/1/9/19e893e5-12a8-4ecb-adcd-9e7b26b01de2.jpg?1783921133"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f0f171a-2929-4d95-9829-d0e885622e04.jpg?1783921462"
    }
}
