package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SyphonFlesh = card("Syphon Flesh") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each other player sacrifices a creature of their choice. You create a 2/2 black Zombie creature " +
        "token for each creature sacrificed this way."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.EachOtherPlayer)) then
            Effects.CreateToken(
                power = 2,
                toughness = 2,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Zombie"),
                count = DynamicAmounts.permanentsSacrificedThisWay(),
                imageUri = "https://cards.scryfall.io/normal/front/8/a/8a73e348-5bf1-4465-978b-3f31408bade9.jpg?1783943086"
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Ironbrush"
        flavorText = "Necromancers deal in commodities far more precious than gold and grain."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45b24d47-633b-405d-935e-57ecb5b4fd35.jpg?1783941216"
    }
}
