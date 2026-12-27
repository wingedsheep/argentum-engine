package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GruulGuildmage = card("Gruul Guildmage") {
    manaCost = "{R/G}{R/G}"
    colorIdentity = "RG"
    typeLine = "Creature — Human Shaman"
    power = 2
    toughness = 2
    oracleText = "({R/G} can be paid with either {R} or {G}.)\n" +
        "{3}{R}, Sacrifice a land: This creature deals 2 damage to target player or planeswalker.\n" +
        "{3}{G}: Target creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{R}"), Costs.Sacrifice(GameObjectFilter.Land))
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, victim)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{G}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb5a61f8-aab1-48d7-aebb-cf500ac5cb0e.jpg"
    }
}
