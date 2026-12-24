package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheDestinedWarrior = card("The Destined Warrior") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "First strike, vigilance, menace\n" +
        "Cleric, Rogue, Warrior, and Wizard spells you cast cost {1} less to cast.\n" +
        "At the beginning of combat on your turn, creatures you control get +1/+0 until end of turn. If " +
        "you have a full party, creatures you control get +3/+0 until end of turn instead."

    keywords(Keyword.FIRST_STRIKE, Keyword.VIGILANCE, Keyword.MENACE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Cleric") or GameObjectFilter.Any.withSubtype("Rogue") or GameObjectFilter.Any.withSubtype("Warrior") or GameObjectFilter.Any.withSubtype("Wizard")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.If(Conditions.FullParty(),
            Patterns.Group.modifyStatsForAll(3, 0, GroupFilter.AllCreaturesYouControl),
            Patterns.Group.modifyStatsForAll(1, 0, GroupFilter.AllCreaturesYouControl)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "443"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/743ee254-07f1-4d13-9ec7-6cb6358b9303.jpg?1783904658"
        ruling("2025-10-02", "To determine \"the number of creatures in your party,\" check whether you control a Cleric, whether you control a Rogue, whether you control a Warrior, and whether you control a Wizard. The number is the total number of those checks to which you answered yes. Each creature you control can be counted for only one of those checks.")
        ruling("2025-10-02", "The cost reduction applies only once to any spell you cast that's a Cleric, Rogue, Warrior, or Wizard. A spell with more than one of these subtypes will still have its cost reduced by just {1}.")
        ruling("2025-10-02", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as a flashback cost), add any cost increases (such as kicker costs), then apply any cost reductions (such as that of The Destined Warrior's fourth ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2025-10-02", "The cost reduction applies only to generic mana in the total cost of Cleric, Rogue, Warrior, and Wizard spells you cast.")
        ruling("2025-10-02", "Some cards refer to you having a \"full party.\" This is true if the number of creatures in your party is four.")
        ruling("2025-10-02", "If a creature has more than one party creature type, and there are multiple ways to count that creature that could result in a different number of creatures in your party, the highest such number is used. For example, if you control a Cleric and a Cleric Wizard, the number of creatures in your party is two. You can't choose to have it be just one by counting the Cleric Wizard first as a Cleric.")
    }
}
