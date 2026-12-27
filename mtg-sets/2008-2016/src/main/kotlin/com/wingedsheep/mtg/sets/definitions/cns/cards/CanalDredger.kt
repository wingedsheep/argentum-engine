package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CanalDredger = card("Canal Dredger") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 5
    oracleText = "Draft this card face up.\n" +
        "Each player passes the last card from each booster pack to a player who drafted a card named Canal Dredger.\n" +
        "{T}: Put target card from your graveyard on the bottom of your library."

    draftAbility = DraftAbility.CANAL_DREDGER

    activatedAbility {
        cost = Costs.Tap
        val card = target(TargetFilter.CardInGraveyard.ownedByYou())
        effect = Effects.PutOnBottomOfLibrary(card)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5365f0d-5e51-4e5d-9385-c4d08882c24f.jpg?1783939369"
        ruling("2014-05-29", "If multiple players have drafted a card named Canal Dredger, each player chooses which of those players to pass the last card to.")
        ruling("2014-05-29", "You draft all cards passed to you this way one at a time. If you also drafted a Cogwork Grinder, you may remove any of those cards from the draft.")
        ruling("2014-05-29", "If you draft a card named Canal Dredger, you pass the last card from each booster pack to yourself. In other words, when you are passed two cards, you draft both of them.")
    }
}
