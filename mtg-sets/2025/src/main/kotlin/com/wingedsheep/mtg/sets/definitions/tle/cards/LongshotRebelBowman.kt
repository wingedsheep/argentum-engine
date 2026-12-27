package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LongshotRebelBowman = card("Longshot, Rebel Bowman") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rebel Ally"
    power = 3
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Noncreature spells you cast cost {1} less to cast.\n" +
        "Whenever you cast a noncreature spell, Longshot deals 2 damage to each opponent."

    keywords(Keyword.REACH)

    staticAbility {
        ability = ModifySpellCost(SpellCostTarget.YouCast(GameObjectFilter.Noncreature), CostModification.ReduceGeneric(1))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "Morry Hollowell"
        flavorText = "He rarely used words, but then again, he rarely needed them."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b36efbe2-3798-43e5-8640-f003c77440a1.jpg?1783904820"
        ruling("2025-10-02", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
