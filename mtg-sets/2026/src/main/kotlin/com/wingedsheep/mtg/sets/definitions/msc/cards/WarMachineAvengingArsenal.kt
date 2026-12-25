package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val WarMachineAvengingArsenal = card("War Machine, Avenging Arsenal") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever War Machine attacks, attacking modified creatures you control gain double strike until " +
        "end of turn. (Equipment, Auras you control, and counters are modifications.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.grantKeywordToAll(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Creature.youControl().attacking().withStatePredicate(StatePredicate.IsModified)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "David Seeley"
        flavorText = "There's always room for a little more firepower."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c62621f-20b2-4950-a74a-7c2e4fc02e54.jpg?1783903278"
    }
}
