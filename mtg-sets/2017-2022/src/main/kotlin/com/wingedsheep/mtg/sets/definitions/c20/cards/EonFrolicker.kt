package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EonFrolicker = card("Eon Frolicker") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Otter"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, if you cast it, target opponent takes an extra turn after this one. " +
        "Until your next turn, you and planeswalkers you control gain protection from that player. (You " +
        "and planeswalkers you control can't be targeted, dealt damage, or enchanted by anything " +
        "controlled by that player.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        val t = target(Targets.Opponent)
        effect = Effects.TakeExtraTurn(t) then Effects.GrantProtectionFromPlayer(t) then
            Effects.ForEachInGroup(
                GroupFilter.PlaneswalkersYouControl,
                Effects.GrantProtectionFromPlayer(t, EffectTarget.IterationEntity),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acaec4bf-69c8-43c1-960f-cb5b5bff660a.jpg?1783931221"
        ruling("2020-04-17", "Protection from a player means that you and each planeswalker you control have protection from each object controlled by that player. If an object has no controller (such as a card in a graveyard), its owner is considered its controller for this purpose.")
        ruling("2020-04-17", "Creatures that player controls can still attack you or planeswalkers you control, but the damage they would deal will be prevented.")
    }
}
