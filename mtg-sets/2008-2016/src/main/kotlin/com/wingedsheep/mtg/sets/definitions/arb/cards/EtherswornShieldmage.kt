package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Ethersworn Shieldmage
 * {1}{W}{U}
 * Artifact Creature — Vedalken Wizard
 * 2/2
 * Flash
 * When this creature enters, prevent all damage that would be dealt to artifact creatures this turn.
 *
 * The shield's recipient group is re-evaluated whenever damage would be dealt, so it covers
 * every artifact creature — either player's, including ones that arrive later this turn.
 */
val EtherswornShieldmage = card("Ethersworn Shieldmage") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Artifact Creature — Vedalken Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, prevent all damage that would be dealt to artifact creatures this turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PreventDamage(toGroup = GameObjectFilter.ArtifactCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Daarken"
        flavorText = "\"See, children of metal? Already your bodies are rejecting harm. Continue on our path, and perfection will be yours.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5340e18-faed-4787-a42c-c12935bb0646.jpg"
    }
}
