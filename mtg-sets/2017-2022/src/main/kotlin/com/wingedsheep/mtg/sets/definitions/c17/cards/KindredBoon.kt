package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KindredBoon = card("Kindred Boon") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "{1}{W}: Put a divinity counter on target creature you control of the chosen type.\n" +
        "Each creature you control with a divinity counter on it has indestructible."

    replacementEffect(EntersWithChoice(choiceType = ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().withChosenSubtype()))
        effect = Effects.AddCounters(CounterType.DIVINITY, 1, t)
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.INDESTRUCTIBLE,
            GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.DIVINITY)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "McLean Kendree"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b09c3dc-94ed-4d9d-8c5f-51169200de45.jpg?1783935951"
        ruling("2017-08-25", "You can't choose multiple creature types, such as \"Cat Warrior.\" A Cat Warrior is both a Cat and a Warrior. It's affected by anything that affects either type and unaffected by things that affect non-Cat or non-Warrior creatures.")
        ruling("2017-08-25", "If you somehow control a Kindred Boon with no chosen creature type, its activated ability can't be activated.")
        ruling("2017-08-25", "If a creature that isn't of the chosen type somehow gets a divinity counter on it, that creature will have indestructible.")
        ruling("2017-08-25", "If a creature has been dealt damage, that damage remains marked on it until the cleanup step. If a creature with a divinity counter on it has been dealt lethal damage, and later in the turn Kindred Boon leaves the battlefield or the counter is removed from that creature, that creature will be destroyed.")
        ruling("2017-08-25", "You must choose an existing creature type, such as Vampire or Cat. Card types such as \"artifact\" can't be chosen.")
    }
}
