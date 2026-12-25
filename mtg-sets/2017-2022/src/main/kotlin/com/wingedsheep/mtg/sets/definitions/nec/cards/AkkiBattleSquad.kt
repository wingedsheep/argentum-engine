package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val AkkiBattleSquad = card("Akki Battle Squad") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Samurai"
    power = 6
    toughness = 6
    oracleText = "Whenever one or more modified creatures you control attack, untap all modified creatures you " +
        "control. After this phase, there is an additional combat phase. This ability triggers only once " +
        "each turn. (Equipment, Auras you control, and counters are modifications.)"

    val modified = GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified)

    triggeredAbility {
        trigger = Triggers.you.attacks(with = modified)
        oncePerTurn = true
        effect = Patterns.Group.untapGroup(GroupFilter(modified)) then Effects.AddCombatPhase
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca624ce6-5b99-41af-8e26-b952f5a30916.jpg?1783923994"
        ruling("2022-02-18", "An Aura controlled by an opponent does not cause a creature you control to be modified.")
        ruling("2022-02-18", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2022-02-18", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2022-02-18", "Notably, the triggered ability of Akki Battle Squad doesn't give you any additional main phases. This means that you will move directly from the end of combat step of one combat phase to the beginning of combat step of the next one.")
    }
}
