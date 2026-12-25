package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TerritorialAetherkite = card("Territorial Aetherkite") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cat Dragon"
    power = 6
    toughness = 5
    oracleText = "Flying, haste\n" +
        "When this creature enters, you get {E}{E} (two energy counters). Then you may pay one or more " +
        "{E}. When you do, this creature deals that much damage to each other creature."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val paid = DynamicAmounts.storedNumber("paid")
        effect = Effects.GetEnergy(2) then
            Effects.PayCounters(CounterType.ENERGY, storeAmountAs = "paid") then
            Effects.If(
                Conditions.CompareAmounts(paid, ComparisonOperator.GTE, 1),
                Effects.ReflexiveTrigger(
                    action = Effects.Nothing,
                    optional = false,
                    reflexiveEffect = Patterns.Group.dealDamageToAll(paid, GroupFilter.AllOtherCreatures),
                )
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1e2f2af-dbba-4e4c-9c60-ac4d245e1431.jpg?1783907750"
        ruling("2025-02-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing them down on paper or using dice, but any method that is clear and mutually agreeable is fine.")
        ruling("2025-02-07", "Energy counters aren’t mana. They don’t go away as steps, phases, and turns end, and effects that add mana “of any type” can’t give you energy counters.")
        ruling("2025-02-07", "Energy counters are a kind of counter that a player may have. They’re not associated with any specific permanents.")
        ruling("2025-02-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can’t pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2025-02-07", "Some spells and abilities say that you “may pay” a certain amount of {E}, then describes an effect that happens “if you do.” In that case, no player may take actions to try to stop the ability’s effect after you make your choice. If the payment is instead followed by the phrase “when you do” followed by an effect, then after you choose to pay {E}, a new triggered ability called a reflexive trigger is put on the stack, and you choose targets for the reflexive trigger (if the effect asks for targets). Players may respond as normal to this new triggered ability. Once that reflexive trigger resolves, the effect will finally occur.")
        ruling("2025-02-07", "Some spells and abilities say that you “may pay” a certain amount of {E}. You can’t pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2025-02-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2025-02-07", "Some spells and abilities which give you {E} or say you “may pay” some amount of {E} require one or more targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won’t resolve. None of its effects will happen, you won’t get any {E} from it, and you won’t get the chance to pay any {E} for its effects even if you want to.")
    }
}
