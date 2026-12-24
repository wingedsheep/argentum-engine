package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CliffsideRescuer = card("Cliffside Rescuer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "{T}, Sacrifice this creature: Target permanent you control gains protection from each of your " +
        "opponents until end of turn. (It can't be blocked, targeted, dealt damage, enchanted, or equipped " +
        "by anything controlled by those players.)"

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.PermanentYouControl)
        effect = Effects.GrantKeyword(Keyword.PROTECTION_FROM_EACH_OPPONENT, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Caio Monteiro"
        flavorText = "\"Keep going! I'll buy you time!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c998d2ba-d2ca-4a85-b22a-ce8f42bb0d2f.jpg?1783932817"
        ruling("2019-08-23", "Protection from a player means that the permanent has protection from each object controlled by that player. If an object has no controller (such as a card in a graveyard), its owner is considered its controller for this purpose.")
        ruling("2019-08-23", "The players that the target permanent has protection from are determined as Cliffside Rescuer’s ability resolves. If an opponent somehow gains control of that permanent later in the turn, it still has protection from your opponents, including its new controller.")
    }
}
