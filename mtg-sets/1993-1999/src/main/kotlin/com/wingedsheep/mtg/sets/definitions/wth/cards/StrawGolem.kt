package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val StrawGolem = card("Straw Golem") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 3
    oracleText = "When an opponent casts a creature spell, sacrifice this creature."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        effect = SacrificeSelfEffect
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Bryan Talbot"
        flavorText = "\"Don't look at me. *I* didn't build it.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43d62479-92ac-43e2-a3d3-b41dfe0fbb20.jpg?1783946711"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
    }
}
