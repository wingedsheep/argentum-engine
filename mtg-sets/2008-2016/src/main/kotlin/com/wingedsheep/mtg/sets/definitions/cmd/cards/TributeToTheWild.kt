package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TributeToTheWild = card("Tribute to the Wild") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Each opponent sacrifices an artifact or enchantment of their choice."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.ArtifactOrEnchantment, 1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Hideaki Takamura"
        flavorText = "\"You may enter, but leave those lifeless things of your world behind.\"\n—Modruni, maro-sorcerer"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/eca64cae-3aab-48bf-9d92-e42f05cf9017.jpg?1783941188"
    }
}
