package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KorCauseOfVengeance = card("Kor, Cause of Vengeance") {
    manaCost = "{1}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 4
    toughness = 4
    oracleText = "Whenever you attack, you may sacrifice another creature. If you do, draw a card, then Klingons " +
        "and Warriors you control get +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.May(Effects.IfYouDo(
            Effects.SacrificeOwn(GameObjectFilter.Creature, excludeSource = true),
            Effects.DrawCards(1) then Patterns.Group.modifyStatsForAll(2, 2, GroupFilter((GameObjectFilter.Creature.youControl().withSubtype("Klingon") or GameObjectFilter.Creature.youControl().withSubtype("Warrior")))),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "96"
        artist = "Eric Wilkerson"
        flavorText = "\"Survival must be earned, Captain.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e4364a4-6dac-4eea-be75-9f8ce1b3e334.jpg?1794300053"
    }
}
