package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JoinTheCollective = card("Join the Collective") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures. Create X 1/1 colorless Borg artifact creature tokens, where X is the " +
        "number of nonartifact creatures destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val artifacts = gather(GameObjectFilter.ArtifactCreature)
            val destroyed = runStoringCollection { key -> Effects.DestroyAll(GameObjectFilter.Creature, storeDestroyedAs = key) }
            val count = exclude(destroyed, artifacts).count
            run(Effects.CreateToken(
                power = 1, toughness = 1, count = count,
                creatureTypes = setOf("Borg"),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Lordigan"
        flavorText = "\"They've left behind their trivial, selfish lives, and they've been reborn with a greater purpose.\"\n—The Borg Queen"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/382e4d2f-7cc9-4229-9147-2d3e4af9063f.jpg?1792507962"
        ruling("2026-10-07", "Creatures that aren't destroyed this way (if they have indestructible, for example) won't count toward the value of X.")
        ruling("2026-10-07", "Creatures destroyed this way count toward the value of X even if they're put into a zone other than a graveyard.")
    }
}
