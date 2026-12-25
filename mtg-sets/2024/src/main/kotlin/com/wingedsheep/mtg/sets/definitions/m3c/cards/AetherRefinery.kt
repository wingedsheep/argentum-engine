package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient

val AetherRefinery = card("Aether Refinery") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "If you would get one or more {E} (energy counters), you get twice that many {E} instead.\n" +
        "{T}: You get {E}, then you may pay one or more {E}. If you do, create an X/X black Aetherborn " +
        "creature token, where X is the amount of {E} paid this way."

    replacementEffect(
        ScaleCounterPlacement(
            appliesTo = EventPattern.CounterPlacementEvent(counterType = CounterType.ENERGY, recipient = Recipient.You)
        )
    )

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GetEnergy(1) then
            Effects.PayCounters(CounterType.ENERGY, storeAmountAs = "paid") then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("paid"), ComparisonOperator.GTE, 1),
                Effects.CreateDynamicToken(
                    dynamicPower = DynamicAmounts.storedNumber("paid"),
                    dynamicToughness = DynamicAmounts.storedNumber("paid"),
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Aetherborn")
                )
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Daniel Ljunggren"
        flavorText = "Avaati Vya's invention stabilized raw aether, but even she didn't know it would also create life."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94553de8-52e8-4209-919a-cdf9289af116.jpg?1783911422"
        ruling("2024-06-07", "If two or more effects attempt to modify how many {E} you get (or how many counters you would get), you choose the order to apply those effects, no matter who controls the sources of those effects.")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "If you control two Aether Refineries, the amount of {E} you get is four times the original number. Three Aether Refineries multiplies the original number by eight, and so on.")
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
    }
}
