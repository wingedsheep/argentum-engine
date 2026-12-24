package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShattergangBrothers = card("Shattergang Brothers") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Goblin Artificer"
    power = 3
    toughness = 3
    oracleText = "{2}{B}, Sacrifice a creature: Each other player sacrifices a creature.\n" +
        "{2}{R}, Sacrifice an artifact: Each other player sacrifices an artifact.\n" +
        "{2}{G}, Sacrifice an enchantment: Each other player sacrifices an enchantment."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.EachOtherPlayer))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.Sacrifice(GameObjectFilter.Artifact, 1, EffectTarget.PlayerRef(Player.EachOtherPlayer))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Sacrifice(GameObjectFilter.Enchantment))
        effect = Effects.Sacrifice(GameObjectFilter.Enchantment, 1, EffectTarget.PlayerRef(Player.EachOtherPlayer))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "213"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1b922ce-c398-43d4-9f79-2d15f28eae2f.jpg?1783939645"
    }
}
