package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val TriumphantReckoning = card("Triumphant Reckoning") {
    manaCost = "{6}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return all artifact, enchantment, and planeswalker cards from your graveyard to the battlefield."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Artifact or GameObjectFilter.Enchantment or GameObjectFilter.Planeswalker)
            move(cards, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "52"
        artist = "Svetlin Velinov"
        flavorText = "In a flash of light and a burst of aether, despair turned to hope and defeat turned to victory."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72db8e30-e3a4-4141-9ea3-7db4a060ec8e.jpg?1783928870"
        ruling("2020-11-10", "An Aura returning to the battlefield this way can't be attached to anything else entering the battlefield at the same time. If it enchants a permanent, you have to choose one already on the battlefield.")
        ruling("2020-11-10", "If you return an Aura card to the battlefield this way, the Aura isn't being cast, so you choose what it will enchant as is enters the battlefield. An Aura returned this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, it remains in the graveyard.")
    }
}
