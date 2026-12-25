package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MidnightArsonist = card("Midnight Arsonist") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Vampire"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, destroy up to X target artifacts without mana abilities, where X is " +
        "the number of Vampires you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter(GameObjectFilter.Artifact.withStatePredicate(StatePredicate.Not(StatePredicate.HasManaAbility))),
            optional = true,
            dynamicMaxCount = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype(Subtype.VAMPIRE)).count()
        )
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Campbell White"
        flavorText = "Killing the slayers was self-preservation. The fire was just for fun."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d322638-9775-42f4-b75e-d2e1a08bd75d.jpg?1783924997"
        ruling("2021-11-19", "Midnight Arsonist's triggered ability can't target artifacts that have either activated or triggered mana abilities. An activated mana ability is one that could add mana as it resolves, doesn't have a target, and isn't a loyalty ability. A triggered mana ability is one that could add mana as it resolves and triggers based on an activated mana ability.")
    }
}
