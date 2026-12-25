package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val RedXIIIProudWarrior = card("Red XIII, Proud Warrior") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Beast Warrior"
    power = 3
    toughness = 3
    oracleText = "Vigilance, trample\n" +
        "Other modified creatures you control have vigilance and trample. (Equipment, Auras you control, " +
        "and counters are modifications.)\n" +
        "Cosmo Memory — When Red XIII enters, return target Aura or Equipment card from your graveyard to " +
        "your hand."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter((GameObjectFilter.Any.withSubtype("Aura") or GameObjectFilter.Any.withSubtype("Equipment")).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Anna Podedworna"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10407b26-be28-4628-9567-746681e5c834.jpg?1783906343"
        ruling("2025-06-06", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2025-06-06", "An Aura controlled by another player does not cause a creature you control to be modified.")
        ruling("2025-06-06", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
    }
}
