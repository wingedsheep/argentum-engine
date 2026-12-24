package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NecroticHex = card("Necrotic Hex") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices six creatures of their choice. You create six tapped 2/2 black Zombie " +
        "creature tokens."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 6, EffectTarget.PlayerRef(Player.Each)) then
            Effects.CreateToken(
                power = 2, toughness = 2,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Zombie"),
                tapped = true, count = 6,
                imageUri = "https://cards.scryfall.io/normal/front/3/d/3d13fb9e-6906-47d3-b22d-c8817b2403b3.jpg?1783925228"
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Nils Hamm"
        flavorText = "\"You foolish knights pound your breastplates and vow to fight until your last breath. As if that's when it ends.\"\n—Tormod, the Desecrator"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/009d2fb8-6144-46d9-9085-26232c174109.jpg?1783928832"
        ruling("2020-11-10", "Let's say everyone controls lots of creatures. As Necrotc Hex resolves, first the player whose turn it is (likely you) chooses which six creatures they'll sacrifice, then each other player in turn order does the same, knowing the choices of players before them. Then all creatures are sacrificed simultaneously. Finally, you'll create the six tapped Zombies.")
        ruling("2020-11-10", "You'll create six tapped Zombies no matter how many creatures you sacrifice.")
    }
}
