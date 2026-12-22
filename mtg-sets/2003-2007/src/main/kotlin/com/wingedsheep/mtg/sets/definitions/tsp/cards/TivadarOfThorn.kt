package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tivadar of Thorn — Time Spiral #44
 * {1}{W}{W} · Legendary Creature — Human Knight · 2/2 · Rare
 *
 * First strike, protection from red
 * When Tivadar enters, destroy target Goblin.
 *
 * "Target Goblin" names any permanent with the subtype, so the filter is
 * [GameObjectFilter.Permanent]: a Kindred Goblin enchantment is a legal target too. The trigger is
 * mandatory and unrestricted by controller, so it must take your own Goblin if that is the only one.
 */
val TivadarOfThorn = card("Tivadar of Thorn") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "First strike, protection from red\n" +
        "When Tivadar enters, destroy target Goblin."

    keywords(Keyword.FIRST_STRIKE)
    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val goblin = target(TargetFilter(GameObjectFilter.Permanent.withSubtype(Subtype.GOBLIN)))
        effect = Effects.Destroy(goblin)
        description = "When Tivadar enters, destroy target Goblin."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Carl Critchlow"
        flavorText = "His blade came down upon the neck of a goblin—but not the one he had charged. When Tivadar looked up, the world he had known was gone."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f34d3a74-496e-462d-afa6-370dc2b8347d.jpg?1783943248"
    }
}
