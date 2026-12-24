package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PerforatorCrocodile = card("Perforator Crocodile") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Crocodile"
    power = 6
    toughness = 5
    oracleText = "When this creature enters, for each creature your opponents control, conjure a card named Stab " +
        "Wound onto the battlefield attached to that creature.\n" +
        "Cycling {1}{B}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.opponentControls()), Effects.Conjure("Stab Wound", Zone.BATTLEFIELD, attachedTo = EffectTarget.IterationEntity))
    }

    keywordAbility(KeywordAbility.cycling("{1}{B}"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "11"
        artist = "Loïc Canavaggia"
        flavorText = "The tag on its toe read \"deceased.\" It vehemently disagreed."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/020857bc-f016-4d91-aa2d-2f84d7f2c905.jpg?1793873672"
    }
}
