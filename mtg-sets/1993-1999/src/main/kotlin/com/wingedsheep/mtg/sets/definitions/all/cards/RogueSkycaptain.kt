package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RogueSkycaptain = card("Rogue Skycaptain") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue Mercenary"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, put a wage counter on this creature. You may pay {2} for each " +
        "wage counter on it. If you don't, remove all wage counters from this creature and an opponent " +
        "gains control of it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.WAGE, 1, EffectTarget.Self) then
            Effects.MayPay(
                cost = Effects.PayDynamicMana(
                    DynamicAmounts.countersOnSelf(CounterType.WAGE),
                    costPerUnit = ManaCost.parse("{2}")
                ),
                then = Effects.Nothing,
                otherwise = Effects.RemoveAllCountersOfType(CounterType.WAGE, EffectTarget.Self) then
                    Effects.ChooseOpponent("Choose an opponent to gain control of Rogue Skycaptain") then
                    Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Randy Asplund-Faith"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97aebf3b-e77d-4d18-b58b-117ae91792e2.jpg?1783947176"
        ruling("2008-10-01", "No choices are made when this ability triggers. After the wage counter is put on Rogue Skycaptain, then you choose whether to pay mana and, if you don’t, which opponent gains control of it.")
        ruling("2008-10-01", "If you can’t pay the entire payment, none of it is paid.")
    }
}
