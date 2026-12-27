package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PrimevalLight = card("Primeval Light") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy all enchantments target player controls."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DestroyAll(GameObjectFilter.Enchantment.targetPlayerControls(player))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Jim Nelson"
        flavorText = "\"Look to the old tomes, those bound in hides and written in yarberry ink. They hold the spells that can free us of the clutter of modern magecraft.\"\n—Dravash, dowsing shaman"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/293ce819-c228-4ff1-827c-3d0cbed703ea.jpg"
    }
}
