package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TributaryInstructor = card("Tributary Instructor") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Merfolk Shaman"
    power = 4
    toughness = 4
    oracleText = "Mentor (Whenever this creature attacks, put a +1/+1 counter on target attacking creature with " +
        "lesser power.)\n" +
        "Whenever a creature you control with a +1/+1 counter on it dies, draw a card."

    keywords(Keyword.MENTOR)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)).dies()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Christina Kraus"
        flavorText = "\"Like water between rivers, wisdom must flow freely from one generation to the next.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcedbfc9-dd0c-4298-976e-a66fd5d4d2a5.jpg?1783913916"
        ruling("2023-11-10", "If the creature with mentor leaves the battlefield with mentor on the stack, use its power as that creature last existed on the battlefield to determine whether the target creature has less power.")
        ruling("2023-11-10", "Mentor compares the power of the creature with mentor with that of the target creature at two different times: once as the triggered ability is put onto the stack, and once as the triggered ability resolves. If you wish to raise a creature's power so its mentor ability can target a bigger creature, the last chance you have to do so is during the beginning of combat step.")
        ruling("2023-11-10", "If the target creature's power is no longer less than the attacking creature's power as the ability resolves, mentor doesn't add a +1/+1 counter. For example, if two 3/3 creatures with mentor attack and both mentor triggers target the same 2/2 creature, the first to resolve puts a +1/+1 counter on it and the second does nothing.")
    }
}
