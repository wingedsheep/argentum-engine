package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Fabricate
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CaythFamedMechanist = card("Cayth, Famed Mechanist") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Dwarf Artificer"
    power = 3
    toughness = 3
    oracleText = "Fabricate 1 (When this creature enters, put a +1/+1 counter on it or create a 1/1 colorless Servo " +
        "artifact creature token.)\n" +
        "Other nontoken creatures you control have fabricate 1.\n" +
        "{2}, {T}: Choose one —\n" +
        "• Populate.\n" +
        "• Proliferate."

    keywordAbility(KeywordAbility.fabricate(1))

    staticAbility {
        ability = GrantTriggeredAbility(ability = Fabricate.etbChoice(1), filter = GroupFilter(GameObjectFilter.Creature.youControl().nontoken(), excludeSelf = true))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Modal(listOf(
            mode("Populate") {
                effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.youControl().token())
            },
            mode("Proliferate") { effect = Effects.Proliferate() },
        ), chooseCount = 1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Eric Wilkerson"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f8e6e5d-63d8-48c3-93a0-e7de1d75f5ca.jpg?1783911437"
        ruling("2024-06-07", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2024-06-07", "Fabricate doesn't cause the creature with the ability to enter the battlefield with +1/+1 counters already on it. For example, Cayth, Famed Machinist will enter the battlefield as a 3/3 creature, then its fabricate ability goes on the stack. Players may take actions (such as casting instants) while the ability is waiting to resolve.")
        ruling("2024-06-07", "You choose whether to put a +1/+1 counter on the creature or create a Servo token as the fabricate ability is resolving. No player may take actions between the time you choose and the time that the counter is added or the token is created.")
        ruling("2024-06-07", "Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the new token will work.")
        ruling("2024-06-07", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-06-07", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-06-07", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-06-07", "You don't have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2024-06-07", "If you can't put a +1/+1 counter on the creature for any reason as fabricate resolves (for instance, if it's no longer on the battlefield), you just create a Servo token.")
        ruling("2024-06-07", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2024-06-07", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
    }
}
