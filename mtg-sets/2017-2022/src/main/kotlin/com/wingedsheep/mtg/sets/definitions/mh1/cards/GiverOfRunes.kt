package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GiverOfRunes = card("Giver of Runes") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Cleric"
    power = 1
    toughness = 2
    oracleText = "{T}: Another target creature you control gains protection from colorless or from the color of your choice until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.GrantProtectionFromColorlessOrChosenColor(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Seb McKinnon"
        flavorText = "She provides marks of protection to those she chooses as family."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e117771-5a8b-4812-b487-32ba34b7f724.jpg?1783933162"
        ruling("2019-06-14", "A permanent gaining protection may cause a spell or ability on the stack to have an illegal target. As a spell or ability tries to resolve, if all its targets are illegal, that spell or ability doesn't resolve. None of its effects happen, including effects unrelated to the target. If at least one target is still legal, the spell or ability does as much as it can to the remaining legal targets, and its other effects still happen.")
        ruling("2019-06-14", "Similarly, protection from colorless means that the target creature can't be blocked by colorless creatures, can't be the target of colorless spells or abilities of colorless sources, can't be enchanted or equipped by colorless Auras or Equipment, and all damage that colorless sources would deal to it is prevented.")
        ruling("2019-06-14", "Protection from a color means that the target creature can't be blocked by creatures of that color, can't be the target of spells of that color or abilities from sources of that color, can't be enchanted or equipped by Auras or Equipment of that color, and all damage that sources of that color would deal to it is prevented. Nothing other than these events is prevented or illegal.")
    }
}
