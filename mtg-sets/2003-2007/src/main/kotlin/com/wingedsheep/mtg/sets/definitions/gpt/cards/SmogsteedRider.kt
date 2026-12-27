package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SmogsteedRider = card("Smogsteed Rider") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, each other attacking creature gains fear until end of turn. (They can't be blocked except by artifact creatures and/or black creatures.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true)) {
            Effects.GrantKeyword(Keyword.FEAR, it)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"An entire order of mages who draw their power from Ravnica's smog? Yet another indicator of our world's decay.\"\n—Dravash, dowsing shaman"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04d2b2bf-92bc-4362-b232-8a403b9a7ade.jpg"
        ruling("2006-02-01", "Smogsteed Rider doesn't give itself fear, but if two are attacking, each will give the other one fear.")
        ruling("2006-02-01", "The creatures gain fear before blockers can be declared.")
    }
}
