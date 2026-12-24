package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NaliaDeArnise = card("Nalia de'Arnise") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "You may look at the top card of your library any time.\n" +
        "You may cast Cleric, Rogue, Warrior, and Wizard spells from the top of your library.\n" +
        "At the beginning of combat on your turn, if you have a full party, put a +1/+1 counter on each " +
        "creature you control and those creatures gain deathtouch until end of turn."

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = CastSpellTypesFromTopOfLibrary(GameObjectFilter.Creature.withAnySubtype("Cleric", "Rogue", "Warrior", "Wizard"))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.FullParty()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)) then Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "643"
        artist = "John Stanko"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bee97908-314a-4704-a8bd-962fcb4db947.jpg?1783922523"
        ruling("2022-06-10", "Nalia doesn't change when you can cast spells. Normally, this means during your main phase when the stack is empty, although flash may change this.")
        ruling("2022-06-10", "You'll still pay all costs for the spell, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2022-06-10", "You can look at the top card of your library whenever you want (with one restriction; see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2022-06-10", "After the last ability has resolved, no longer having a full party won't cause any of the creatures that gained deathtouch to lose it.")
        ruling("2022-06-10", "Nalia's last ability will check whether you have a full party at the beginning of combat on your turn. If you don't, the ability won't trigger. If the ability does trigger, it will check again as it tries to resolve. If you don't have a full party at that time, the ability won't resolve and none of its effects will happen.")
        ruling("2022-06-10", "You have a \"full party\" if the number of creatures in your party is four (that is, you control a Cleric, a Rogue, a Warrior, and a Wizard, and they are four different creatures).")
        ruling("2022-06-10", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you can't look at the new top card until you finish doing so. This means that if you cast a spell from the top of your library, you can't look at the next one until you're done paying for that spell.")
        ruling("2022-06-10", "The top card of your library isn't in your hand, so you can't take other actions that would normally be allowed from your hand, such as discarding it due to an effect or activating a cycling ability.")
    }
}
