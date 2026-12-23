package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AsmiraHolyAvenger = card("Asmira, Holy Avenger") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "At the beginning of each end step, put a +1/+1 counter on Asmira for each creature put into your " +
        "graveyard from the battlefield this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        // The destination is your graveyard even for a creature an opponent controlled.
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Any.ownedByYou()),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "256"
        artist = "Rebecca Guay"
        flavorText = "\"Omens lie in this early harvest's fruit.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7d64600-84fc-42a5-a6a6-b26f98fac0a4.jpg?1783947055"
        ruling("2004-10-04", "The ability counts creatures that went to the graveyard before this card entered the battlefield.")
    }
}
