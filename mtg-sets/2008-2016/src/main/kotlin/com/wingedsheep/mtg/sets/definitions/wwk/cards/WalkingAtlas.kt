package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Walking Atlas
 * {2}
 * Artifact Creature — Construct
 * 1/1
 * {T}: You may put a land card from your hand onto the battlefield.
 *
 * Skyshroud Ranger's ability without the sorcery-speed restriction: it can be activated any time
 * you have priority, and putting the land onto the battlefield doesn't count as a land play.
 */
val WalkingAtlas = card("Walking Atlas") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    oracleText = "{T}: You may put a land card from your hand onto the battlefield."
    power = 1
    toughness = 1
    activatedAbility {
        cost = Costs.Tap
        effect = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.Land))
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Rob Alexander"
        flavorText = "Crafted by lullmages and bound to the land, it alters itself to match the tumultuous terrain."
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53515042-e729-4a7c-ac3b-36ef70dbbe8d.jpg"
    }
}
