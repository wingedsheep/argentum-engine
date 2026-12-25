package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter

val PurgingScythe = card("Purging Scythe") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, this artifact deals 2 damage to the creature with the least " +
        "toughness. If two or more creatures are tied for least toughness, you choose one of them."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val least = filter(creatures, CollectionFilter.LeastToughness)
            val chosen = chooseExactly(1, least, prompt = "Choose a creature with the least toughness")
            run(Effects.DealDamage(2, chosen.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "308"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0ef8128a-e0f5-43d6-b7bd-3f2003d83eab.jpg?1783946303"
        ruling("2004-10-04", "Does not target the creature it damages.")
    }
}
