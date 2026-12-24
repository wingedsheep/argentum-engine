package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ImposingGrandeur = card("Imposing Grandeur") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player may discard their hand and draw cards equal to the greatest mana value of a commander " +
        "they own on the battlefield or in the command zone."

    spell {
        val commanders = GameObjectFilter.Any.commander().ownedByYou()
        val greatest = DynamicAmounts.max(
            DynamicAmounts.battlefield(Player.Each, commanders).maxManaValue(),
            DynamicAmounts.zone(Player.You, Zone.COMMAND, commanders).maxManaValue()
        )
        // Everyone decides in turn order before anyone discards (CR 101.4).
        effect = Effects.Pipeline {
            val participants = collectFrom(Player.ActivePlayerFirst) {
                runStoringCollection { key -> Effects.May(Effects.StorePlayerIn(key), prompt = "Discard your hand and draw cards?") }
            }
            run(Effects.ForEachPlayer(participants.asPlayers, Patterns.Hand.discardHand() then Effects.DrawCards(greatest)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Mila Pesic"
        flavorText = "The wedding's lavish decorations paled in comparison to the opulence of its elite guests."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d236055-d524-4312-9c6f-eddb34703e3e.jpg?1783925000"
    }
}
