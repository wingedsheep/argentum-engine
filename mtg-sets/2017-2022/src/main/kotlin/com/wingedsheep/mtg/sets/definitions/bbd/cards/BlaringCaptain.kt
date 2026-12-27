package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlaringCaptain = card("Blaring Captain") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Azra Warrior"
    power = 2
    toughness = 2
    oracleText = "Partner with Blaring Recruiter (When this creature enters, target player may put Blaring Recruiter into their hand from their library, then shuffle.)\n" +
        "Whenever this creature attacks, attacking Warriors get +1/+1 until end of turn."

    partnerWith("Blaring Recruiter")

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking().withSubtype("Warrior")),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/529ff592-88bd-4bab-8f6a-637bb08d9198.jpg?1783934876"
        ruling("2018-06-08", "A nonlegendary creature can’t be your commander, even if it has a “partner with” ability.")
        ruling("2018-06-08", "“Partner with [name]” represents two abilities. The first is a triggered ability: “When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.”")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren’t included in the ability’s reminder text.")
    }
}
