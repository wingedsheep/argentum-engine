package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SilverWyvern = card("Silver Wyvern") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "{U}: Change the target of target spell or ability that targets only this creature. The new target " +
        "must be a creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        val t = target(TargetFilter.SpellOrAbilityOnStack.targetsOnly(GameObjectFilter.Permanent.sourceItself()))
        effect = Effects.ChangeTarget(
            spell = t, changes = ChangedTargets.ALL, newTargetFilter = GameObjectFilter.Creature
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02a20067-4ac2-4688-b8e8-3463185c4a41.jpg?1783946566"
        ruling("2004-10-04", "You must pick a legal target when redirecting the spell or ability.")
    }
}
