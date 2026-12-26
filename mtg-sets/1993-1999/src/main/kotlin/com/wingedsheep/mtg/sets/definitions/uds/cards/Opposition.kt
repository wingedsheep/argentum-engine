package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Opposition = card("Opposition") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Tap an untapped creature you control: Tap target artifact, creature, or land."

    activatedAbility {
        cost = Costs.TapPermanents(count = 1, filter = GameObjectFilter.Creature)
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact or GameObjectFilter.Land))
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Todd Lockwood"
        flavorText = "\"Urza says he's sane. Perhaps, but measures of sanity among planeswalkers are hard to come by.\"\n—Barrin"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95be2701-af7c-483e-8165-e8bd4b2774ed.jpg?1783946078"
        ruling("2022-12-08", "Once a player announces that they’re casting a spell or activating an ability, no player may take other actions until the spell or ability has been paid for. Notably, other players can’t try to tap that player’s permanents to stop them from paying {T} or to stop them from producing enough mana.")
        ruling("2022-12-08", "You can tap any untapped creature you control to activate Opposition’s ability, even one you haven’t controlled continuously since the beginning of your most recent turn.")
    }
}
