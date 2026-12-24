package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReverseThePolarity = card("Reverse the Polarity") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Counter all other spells.\n" +
        "• Switch each creature's power and toughness until end of turn.\n" +
        "• Creatures can't be blocked this turn."

    spell {
        modal(chooseCount = 1) {
            mode("Counter all other spells") {
                effect = Effects.CounterAllStackObjects(abilities = false)
            }
            mode("Switch power and toughness") {
                effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.SwitchPowerToughness(EffectTarget.IterationEntity))
            }
            mode("Creatures cannot be blocked") {
                effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.IterationEntity))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Randy Gallegos"
        flavorText = "\"You see, before you reactivated it, I reversed the polarity of the neutron flow.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76f3ea66-555c-490d-b34f-12c267bc4e9b.jpg?1783914663"
        ruling("2023-10-13", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you switch a 2/4 creature's power and toughness and then give it +2/+0 later in the turn, it's a 4/4 creature, not a 6/2 creature.")
        ruling("2023-10-13", "Because damage remains marked on a creature until the cleanup step or an effect removes that damage, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
    }
}
